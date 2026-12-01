package com.example.wif.domain

import com.example.wif.data.Pbkdf2PasswordHasher
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class HistoryRepositoryTest {
    @Test fun studentReadsOnlyOwnHistory() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.STUDENT)
        val repository = DemoHistoryRepository(store, auth)
        assertEquals(listOf("student"), repository.students().map { it.id })
        assertEquals("student", repository.find("student")?.studentId)
        assertThrows(DomainException::class.java) { runBlocking { repository.find("ads-student") } }
    }
    @Test fun facultyScopesAndCaeCampusAccessAreEnforced() = runBlocking<Unit> {
        val auth = LocalAuthRepository(MemoryDemoStore(), Pbkdf2PasswordHasher())
        val repository = DemoHistoryRepository(MemoryDemoStore(), auth)
        listOf(Role.TEACHER, Role.COORDINATOR).forEach { role ->
            auth.loginAs(role)
            assertEquals(setOf("student", "ads-student"), repository.students().map { it.id }.toSet())
            assertThrows(DomainException::class.java) { runBlocking { repository.find("other-student") } }
        }
        auth.loginAs(Role.CAE)
        assertEquals(3, repository.students().size)
        assertEquals("INFO", repository.find("other-student")?.courseId)
    }
    @Test fun missingHistoryReturnsEmptyAndLogoutDeniesAccess() = runBlocking<Unit> {
        val store = MemoryDemoStore(DemoData(histories = emptyList()))
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.STUDENT)
        val repository = DemoHistoryRepository(store, auth)
        assertNull(repository.find("student"))
        auth.signOut()
        assertThrows(DomainException::class.java) { runBlocking { repository.find("student") } }
    }
}
