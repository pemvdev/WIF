package com.example.wif.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.wif.data.room.WifRoomDatabase
import com.example.wif.domain.DemoData
import com.example.wif.domain.usuarios.MembershipChange
import com.example.wif.domain.avisos.NoticeRevision
import com.example.wif.domain.usuarios.links
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomStoreTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private suspend fun <T> WifRoomDatabase.useDatabase(block: suspend (WifRoomDatabase) -> T): T =
        try {
            block(this)
        } finally {
            close()
        }

    private fun memoryDatabase() =
        Room.inMemoryDatabaseBuilder(context, WifRoomDatabase::class.java).build()

    @Test
    fun recordsCredentialsReceiptsAndAuditSurviveDatabaseReopening() = runBlocking<Unit> {
        val name = "room-test-${UUID.randomUUID()}.db"
        val original = DemoData(linkSchemaVersion = 1)
        val notice = original.notices.first()
            .copy(readBy = setOf("student"), readAt = mapOf("student" to 123L))
        val versioned = notice.copy(
            version = 2,
            revisions = listOf(NoticeRevision(1, 456L, "teacher", "Edição", notice))
        )
        val teacher = original.users.first { it.id == "teacher" }
        val changed = teacher.copy(
            name = "Teste'); DROP TABLE users;--",
            courseIds = setOf("ADS", "INFO"),
            classIds = setOf("ads2024", "info2026")
        )
        val expected = original.copy(
            users = original.users.map { if (it.id == teacher.id) changed else it },
            notices = listOf(versioned),
            membershipChanges = listOf(
                MembershipChange(
                    teacher.id,
                    teacher.links(),
                    changed.links(),
                    789L,
                    "cae",
                    "Alteração de vínculos"
                )
            ),
            notifiedNotices = mapOf("student" to setOf("class-change:v2"))
        )
        try {
            Room.databaseBuilder(context, WifRoomDatabase::class.java, name).build()
                .useDatabase { database -> RoomDemoStore(database).update { expected } }
            Room.databaseBuilder(context, WifRoomDatabase::class.java, name).build()
                .useDatabase { database ->
                    assertEquals(
                        expected,
                        RoomDemoStore(database).data.first()
                    )
                }
        } finally {
            context.deleteDatabase(name)
        }
    }

    @Test
    fun caePasswordResetSurvivesReopeningWithoutChangingUserLinks() = runBlocking<Unit> {
        val name = "room-password-${UUID.randomUUID()}.db"
        try {
            Room.databaseBuilder(context, WifRoomDatabase::class.java, name).build()
                .useDatabase { database ->
                    val store = RoomDemoStore(database)
                    val hasher = Pbkdf2PasswordHasher()
                    val auth = com.example.wif.domain.auth.LocalAuthRepository(store, hasher)
                    auth.login("SL1000100", "ifsp2026")
                    val before = store.data.first()
                    com.example.wif.domain.usuarios.DemoUserRepository(store, auth, hasher)
                        .resetPassword("teacher", "SenhaNova2026")
                    assertEquals(before.users, store.data.first().users)
                }
            Room.databaseBuilder(context, WifRoomDatabase::class.java, name).build()
                .useDatabase { database ->
                    val auth = com.example.wif.domain.auth.LocalAuthRepository(
                        RoomDemoStore(database),
                        Pbkdf2PasswordHasher()
                    )
                    assertTrue(runCatching { auth.login("SL1023871", "ifsp2026") }.isFailure)
                    auth.login("SL1023871", "SenhaNova2026")
                    assertEquals("teacher", auth.session.value)
                }
        } finally {
            context.deleteDatabase(name)
        }
    }

    @Test
    fun failedConstraintRollsBackAllTables() = runBlocking<Unit> {
        memoryDatabase().useDatabase { database ->
            val store = RoomDemoStore(database)
            val before = store.data.first()
            val student = before.users.first()
            val invalid = student.copy(classIds = setOf("missing-class"))
            val failed =
                runCatching { store.update { data -> data.copy(users = data.users.map { if (it.id == student.id) invalid else it }) } }
            assertTrue(failed.isFailure)
            assertEquals(before, store.data.first())
            assertEquals(before.users.size, database.userDao().readUsers().size)
        }
    }

    @Test
    fun duplicateIdentifiersAndRegistrationsAreRejected() = runBlocking<Unit> {
        memoryDatabase().useDatabase { database ->
            val store = RoomDemoStore(database)
            val before = store.data.first()
            val duplicate = before.users.first()
            assertTrue(runCatching { store.update { it.copy(users = it.users + duplicate) } }.isFailure)
            assertTrue(runCatching { store.update { it.copy(users = it.users + duplicate.copy(id = "other-id")) } }.isFailure)
            assertEquals(before, store.data.first())
        }
    }

    @Test
    fun concurrentWritesDoNotLoseUpdates() = runBlocking<Unit> {
        memoryDatabase().useDatabase { database ->
            val store = RoomDemoStore(database)
            val original = store.data.first().notices.first()
            coroutineScope {
                repeat(8) {
                    launch(Dispatchers.Default) {
                        store.update { data ->
                            data.copy(
                                notices = data.notices.map {
                                    if (it.id == original.id) it.copy(
                                        version = it.version + 1
                                    ) else it
                                })
                        }
                    }
                }
            }
            assertEquals(original.version + 8, store.data.first().notices.first().version)
        }
    }

    @Test
    fun databaseFlowEmitsTheCommittedChanges() = runBlocking<Unit> {
        memoryDatabase().useDatabase { database ->
            val store = RoomDemoStore(database)
            val ready = CompletableDeferred<Unit>()
            val observed = async(Dispatchers.Default) {
                withTimeout(10000) {
                    store.data.onEach {
                        ready.complete(Unit)
                    }.take(2).toList()
                }
            }
            ready.await()
            store.update { data ->
                data.copy(users = data.users.map {
                    if (it.id == "student") it.copy(
                        name = "Nome atualizado"
                    ) else it
                })
            }
            val values = observed.await()
            assertEquals("Nome atualizado", values.last().users.first { it.id == "student" }.name)
        }
    }

    @Test
    fun legacyJsonIsImportedOnceAndPreserved() = runBlocking<Unit> {
        val file = File.createTempFile("warnif-legacy-", ".json", context.cacheDir)
        val legacy = DemoData(linkSchemaVersion = 0).let { data ->
            data.copy(
                users = data.users.map {
                    if (it.id == "cae") it.copy(registration = "SL1000001") else it
                },
                notices = data.notices.map {
                    it.copy(
                        recipients = null,
                        authorName = null,
                        authorRole = null
                    )
                })
        }
        val bytes = Json.encodeToString(legacy)
        file.writeText(bytes)
        try {
            memoryDatabase().useDatabase { database ->
                val store = RoomDemoStore(database, LegacyDataImporter(file)::read)
                val imported = store.data.first()
                assertEquals("SL1000100", imported.users.first { it.id == "cae" }.registration)
                assertEquals(legacy.credentials, imported.credentials)
                assertEquals(1, imported.linkSchemaVersion)
                assertNotNull(imported.notices.first().recipients)
                store.update { it.copy(notices = emptyList()) }
                val reopened = RoomDemoStore(database) { error("Não deve importar novamente") }
                assertTrue(reopened.data.first().notices.isEmpty())
                assertEquals(bytes, file.readText())
            }
        } finally {
            file.delete()
        }
    }

    @Test
    fun invalidLegacyFileDoesNotSeedOverExistingData() = runBlocking<Unit> {
        val file = File.createTempFile("warnif-invalid-", ".json", context.cacheDir)
        file.writeText("{invalid-json")
        try {
            memoryDatabase().useDatabase { database ->
                val store = RoomDemoStore(database, LegacyDataImporter(file)::read)
                assertTrue(runCatching { store.data.first() }.isFailure)
                assertEquals(null, database.storageDao().state())
                assertEquals("{invalid-json", file.readText())
            }
        } finally {
            file.delete()
        }
    }

    @Test
    fun anInitializedEmptyDatabaseIsNotReseeded() = runBlocking<Unit> {
        memoryDatabase().useDatabase { database ->
            val empty = DemoData(
                users = emptyList(),
                classes = emptyList(),
                notices = emptyList(),
                credentials = emptyList(),
                linkSchemaVersion = 1
            )
            RoomDemoStore(database).update { empty }
            assertEquals(empty, RoomDemoStore(database).data.first())
            assertFalse(database.userDao().readUsers().isNotEmpty())
        }
    }
}
