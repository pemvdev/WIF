package com.example.wif.domain

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class UserRepositoryTest {
    @Test fun nonCaeCannotListOrSaveUsers() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = DemoAuthRepository(store, true)
        val repository = DemoUserRepository(store, auth)
        listOf(Role.STUDENT, Role.TEACHER, Role.COORDINATOR).forEach { role ->
            auth.enterDemo(role)
            assertThrows(DomainException::class.java) { runBlocking { repository.list() } }
            assertThrows(DomainException::class.java) { runBlocking { repository.save(DemoFixtures.users.first()) } }
        }
    }
    @Test fun caeValidatesDuplicateScopeAndSelfLockout() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = DemoAuthRepository(store, true)
        auth.enterDemo(Role.CAE)
        val repository = DemoUserRepository(store, auth)
        val student = DemoFixtures.users.first()
        assertThrows(DomainException::class.java) { runBlocking { repository.save(student.copy(id = "")) } }
        assertThrows(DomainException::class.java) { runBlocking { repository.save(student.copy(classIds = setOf("info2026"))) } }
        assertThrows(DomainException::class.java) { runBlocking { repository.save(auth.requireUser().copy(active = false)) } }
        repository.save(student.copy(id = "", name = "Novo Aluno", registration = "sl9999999"))
        assertEquals("SL9999999", repository.list().last().registration)
        repository.save(student.copy(active = false))
        assertEquals(false, repository.list().first { it.id == student.id }.active)
    }
    @Test fun studentsHaveOneClassAndTeachersCanSpanCourses() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = DemoAuthRepository(store, true)
        auth.enterDemo(Role.CAE)
        val repository = DemoUserRepository(store, auth)
        assertThrows(DomainException::class.java) { runBlocking { repository.save(DemoFixtures.users.first().copy(classIds = setOf("ads2024", "ads2025"))) } }
        repository.save(DemoFixtures.users.first { it.id == "teacher" }.copy(classIds = setOf("ads2024", "info2026"), courseIds = setOf("ADS", "INFO")))
        assertEquals(setOf("ADS", "INFO"), repository.list().first { it.id == "teacher" }.courseIds)
        assertEquals(1, store.data.value.membershipChanges.size)
    }

}
