package com.example.wif.domain

import com.example.wif.data.Pbkdf2PasswordHasher
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassRepositoryTest {
    @Test fun coordinatorCannotReadOrChangeAnotherCourse() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.COORDINATOR)
        val repository = DemoClassRepository(store, auth)
        assertTrue(repository.list().all { it.courseId == "ADS" })
        assertThrows(DomainException::class.java) { runBlocking { repository.save(ClassFixtures.classes.last().copy(name = "Outra")) } }
    }
    @Test fun studentAndTeacherCannotMaintainClasses() = runBlocking<Unit> {
        val auth = LocalAuthRepository(MemoryDemoStore(), Pbkdf2PasswordHasher())
        val repository = DemoClassRepository(MemoryDemoStore(), auth)
        listOf(Role.STUDENT, Role.TEACHER).forEach { role ->
            auth.loginAs(role)
            assertThrows(DomainException::class.java) { runBlocking { repository.save(ClassFixtures.classes.first().copy(name = "Inválida")) } }
        }
    }
    @Test fun caeCanCreateEditAndDeactivateWithoutLosingEnrollment() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.CAE)
        val repository = DemoClassRepository(store, auth)
        repository.save(ClassFixtures.classes.first().copy(id = "", name = "ADS Nova"))
        assertEquals(5, repository.list().size)
        repository.save(ClassFixtures.classes.first().copy(active = false))
        assertTrue("ads2024" in store.data.value.users.first().classIds)
        assertThrows(DomainException::class.java) { runBlocking { repository.save(ClassFixtures.classes.first().copy(id = "", semester = 99)) } }
        assertThrows(DomainException::class.java) { runBlocking { repository.save(ClassFixtures.classes.first().copy(id = "")) } }
    }
}
