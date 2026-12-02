package com.example.wif.domain

import com.example.wif.domain.auth.LocalAuthRepository
import com.example.wif.domain.usuarios.DemoUserRepository

import com.example.wif.data.Pbkdf2PasswordHasher

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class UserRepositoryTest {
    @Test
    fun nonCaeCannotListOrSaveUsers() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        val repository = DemoUserRepository(store, auth, Pbkdf2PasswordHasher())
        listOf(Role.STUDENT, Role.TEACHER, Role.COORDINATOR).forEach { role ->
            auth.loginAs(role)
            assertThrows(DomainException::class.java) { runBlocking { repository.list() } }
            assertThrows(DomainException::class.java) { runBlocking { repository.save(DemoFixtures.users.first()) } }
        }
    }

    @Test
    fun caeValidatesDuplicateScopeAndSelfLockout() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.CAE)
        val repository = DemoUserRepository(store, auth, Pbkdf2PasswordHasher())
        val student = DemoFixtures.users.first()
        assertThrows(DomainException::class.java) { runBlocking { repository.save(student.copy(id = "")) } }
        assertThrows(DomainException::class.java) {
            runBlocking {
                repository.save(
                    student.copy(
                        classIds = setOf("info2026")
                    )
                )
            }
        }
        assertThrows(DomainException::class.java) {
            runBlocking {
                repository.save(
                    auth.requireUser().copy(active = false)
                )
            }
        }
        repository.save(
            student.copy(id = "", name = "Novo Aluno", registration = "sl9999999"),
            "NovaSenha2026"
        )
        assertEquals("SL9999999", repository.list().last().registration)
        repository.save(student.copy(active = false))
        assertEquals(false, repository.list().first { it.id == student.id }.active)
    }

    @Test
    fun studentsHaveOneClassAndTeachersCanSpanCourses() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.CAE)
        val repository = DemoUserRepository(store, auth, Pbkdf2PasswordHasher())
        assertThrows(DomainException::class.java) {
            runBlocking {
                repository.save(
                    DemoFixtures.users.first().copy(classIds = setOf("ads2024", "ads2025"))
                )
            }
        }
        repository.save(DemoFixtures.users.first { it.id == "teacher" }
            .copy(classIds = setOf("ads2024", "info2026"), courseIds = setOf("ADS", "INFO")))
        assertEquals(setOf("ADS", "INFO"), repository.list().first { it.id == "teacher" }.courseIds)
        assertEquals(1, store.data.value.membershipChanges.size)
    }

    @Test
    fun caeCreatesCredentialsAndResetsPasswordWithoutPlaintextPersistence() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val hasher = Pbkdf2PasswordHasher()
        val auth = LocalAuthRepository(store, hasher)
        val repository = DemoUserRepository(store, auth, hasher)
        auth.loginAs(Role.CAE)
        val student = DemoFixtures.users.first().copy(id = "", registration = "SL9999999")
        assertThrows(DomainException::class.java) { runBlocking { repository.save(student) } }
        repository.save(student, "SenhaInicial2026")
        val saved = repository.list().first { it.registration == "SL9999999" }
        auth.login(saved.registration, "SenhaInicial2026")
        assertEquals(saved.id, auth.session.value)
        auth.loginAs(Role.CAE)
        repository.save(saved, "SenhaAlterada2026")
        auth.signOut()
        assertThrows(DomainException::class.java) {
            runBlocking {
                auth.login(
                    saved.registration,
                    "SenhaInicial2026"
                )
            }
        }
        auth.login(saved.registration, "SenhaAlterada2026")
        val json =
            kotlinx.serialization.json.Json.encodeToString(DemoData.serializer(), store.data.value)
        org.junit.Assert.assertFalse(json.contains("SenhaInicial2026") || json.contains("SenhaAlterada2026"))
    }


    @Test
    fun dedicatedResetIgnoresUnrelatedLinksAndRejectsUnauthorizedChanges() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val hasher = Pbkdf2PasswordHasher()
        val auth = LocalAuthRepository(store, hasher)
        val repository = DemoUserRepository(store, auth, hasher)
        val student = store.data.value.users.first { it.id == "student" }
        store.update { data ->
            data.copy(users = data.users.map {
                if (it.id == student.id) it.copy(
                    classIds = emptySet()
                ) else it
            })
        }
        auth.loginAs(Role.CAE)
        val before = store.data.value
        assertThrows(DomainException::class.java) {
            runBlocking {
                repository.resetPassword(
                    student.id,
                    "curta"
                )
            }
        }
        assertThrows(DomainException::class.java) {
            runBlocking {
                repository.resetPassword(
                    "inexistente",
                    "SenhaNova2026"
                )
            }
        }
        assertEquals(before, store.data.value)
        repository.resetPassword(student.id, "SenhaNova2026")
        assertEquals(before.users, store.data.value.users)
        assertEquals(before.membershipChanges, store.data.value.membershipChanges)
        auth.signOut()
        assertThrows(DomainException::class.java) {
            runBlocking {
                auth.login(
                    student.registration,
                    "ifsp2026"
                )
            }
        }
        auth.login(student.registration, "SenhaNova2026")
        assertEquals(student.id, auth.session.value)
        listOf(Role.STUDENT, Role.TEACHER, Role.COORDINATOR).forEach { role ->
            if (role != Role.STUDENT) auth.loginAs(role)
            val credentials = store.data.value.credentials
            assertThrows(DomainException::class.java) {
                runBlocking {
                    repository.resetPassword(
                        student.id,
                        "OutraSenha2026"
                    )
                }
            }
            assertEquals(credentials, store.data.value.credentials)
        }
    }
}
