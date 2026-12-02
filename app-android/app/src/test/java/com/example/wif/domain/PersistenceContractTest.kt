package com.example.wif.domain

import com.example.wif.domain.avisos.NoticeFixtures
import com.example.wif.domain.avisos.NoticeRevision
import com.example.wif.domain.historico.HistoryFixtures
import com.example.wif.domain.turmas.ClassFixtures
import com.example.wif.domain.usuarios.MembershipChange
import com.example.wif.domain.usuarios.links

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class PersistenceContractTest {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test
    fun allUseCaseDataSurvivesJsonRoundTrip() {
        val original =
            DemoData(notices = NoticeFixtures.notices.map { it.copy(readBy = setOf("student")) })
        assertEquals(original, json.decodeFromString<DemoData>(json.encodeToString(original)))
    }

    @Test
    fun olderLoginOnlyDataReceivesNewCollectionsWithoutLosingUsers() {
        val original = DemoData()
        val oldData = "{\"users\":${json.encodeToString(original.users)}}"
        val restored = json.decodeFromString<DemoData>(oldData)
        assertEquals(original.users, restored.users)
        assertEquals(ClassFixtures.classes, restored.classes)
        assertEquals(HistoryFixtures.histories, restored.histories)
    }

    @Test
    fun existingCaeRegistrationIsMigratedWithoutDroppingUserData() {
        val before =
            DemoData(users = DemoFixtures.users.map { if (it.id == "cae") it.copy(registration = "SL1000001") else it })
        val migrated = com.example.wif.data.migrateLocalAccounts(before)
        assertEquals("SL1000100", migrated.users.first { it.id == "cae" }.registration)
        assertEquals(before.credentials, migrated.credentials)
        assertEquals(before.notices, migrated.notices)
        assertEquals(
            before.users.filter { it.id != "cae" },
            migrated.users.filter { it.id != "cae" })
    }

    @Test
    fun auditSnapshotsAndFrozenRecipientsSurvivePersistence() {
        val originalNotice = NoticeFixtures.notices.first()
            .copy(readBy = setOf("student"), readAt = mapOf("student" to 100L))
        val revised = originalNotice.copy(
            version = 2,
            readBy = emptySet(),
            readAt = emptyMap(),
            revisions = listOf(NoticeRevision(1, 200, "teacher", "Edição", originalNotice))
        )
        val before = DemoData(
            notices = listOf(revised),
            membershipChanges = listOf(
                MembershipChange(
                    "student",
                    DemoFixtures.users.first().links(),
                    DemoFixtures.users.first().copy(classIds = setOf("ads2025")).links(),
                    300,
                    "cae",
                    "Transferência"
                )
            )
        )
        val after = json.decodeFromString<DemoData>(json.encodeToString(before))
        assertEquals(before, after)
        assertEquals(setOf("student"), after.notices.first().revisions.first().snapshot.readBy)
        assertEquals(setOf("ads2024"), after.notices.first().recipients!!.first().classIds)
    }
}
