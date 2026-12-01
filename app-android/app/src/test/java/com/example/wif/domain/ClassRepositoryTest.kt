package com.example.wif.domain

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassRepositoryTest {
    @Test fun coordinatorCannotReadOrChangeAnotherCourse() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = DemoAuthRepository(store, true)
        auth.enterDemo(Role.COORDINATOR)
        val repository = DemoClassRepository(store, auth)
        assertTrue(repository.list().all { it.courseId == "ADS" })
        assertThrows(DomainException::class.java) { runBlocking { repository.save(ClassFixtures.classes.last().copy(name = "Outra")) } }
    }
    @Test fun studentAndTeacherCannotMaintainClasses() = runBlocking<Unit> {
        val auth = DemoAuthRepository(MemoryDemoStore(), true)
        val repository = DemoClassRepository(MemoryDemoStore(), auth)
        listOf(Role.STUDENT, Role.TEACHER).forEach { role ->
            auth.enterDemo(role)
            assertThrows(DomainException::class.java) { runBlocking { repository.save(ClassFixtures.classes.first().copy(name = "Inválida")) } }
        }
    }
    @Test fun caeCanCreateEditAndDeactivateWithoutLosingEnrollment() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = DemoAuthRepository(store, true)
        auth.enterDemo(Role.CAE)
        val repository = DemoClassRepository(store, auth)
        repository.save(ClassFixtures.classes.first().copy(id = "", name = "ADS Nova"))
        assertEquals(5, repository.list().size)
        repository.save(ClassFixtures.classes.first().copy(active = false))
        assertTrue("ads2024" in store.data.value.users.first().classIds)
        assertThrows(DomainException::class.java) { runBlocking { repository.save(ClassFixtures.classes.first().copy(id = "", semester = 99)) } }
        assertThrows(DomainException::class.java) { runBlocking { repository.save(ClassFixtures.classes.first().copy(id = "")) } }
    }
}
