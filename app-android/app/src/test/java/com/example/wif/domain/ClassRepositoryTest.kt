package com.example.wif.domain

import com.example.wif.domain.auth.LocalAuthRepository
import com.example.wif.domain.turmas.ClassFixtures
import com.example.wif.domain.turmas.ClassState
import com.example.wif.domain.turmas.DemoClassRepository

import com.example.wif.data.Pbkdf2PasswordHasher

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassRepositoryTest {
    @Test
    fun coordinatorReadsOnlyAssignedClassesAndCannotWrite() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.COORDINATOR)
        val repository = DemoClassRepository(store, auth)
        assertTrue(repository.list().all { it.courseId == "ADS" })
        assertThrows(DomainException::class.java) { runBlocking { repository.members("info2026") } }
        assertThrows(DomainException::class.java) { runBlocking { repository.save(ClassFixtures.classes.first()) } }
        assertEquals(
            setOf("student", "teacher"),
            repository.members("ads2024").map { it.id }.toSet()
        )
    }

    @Test
    fun onlyCaeMaintainsClasses() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        val repository = DemoClassRepository(store, auth)
        listOf(Role.STUDENT, Role.TEACHER, Role.COORDINATOR).forEach { role ->
            auth.loginAs(role)
            assertThrows(DomainException::class.java) { runBlocking { repository.save(ClassFixtures.classes.first()) } }
        }
    }

    @Test
    fun closureRequiresStudentsResolvedAndArchivesTeacherLinks() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.CAE)
        val repository = DemoClassRepository(store, auth)
        repository.save(ClassFixtures.classes.first().copy(id = "", name = "ADS Nova"))
        assertEquals(5, repository.list().size)
        assertThrows(DomainException::class.java) {
            runBlocking {
                repository.save(
                    ClassFixtures.classes.first().copy(active = false)
                )
            }
        }
        store.update { data ->
            data.copy(users = data.users.map {
                if (it.id == "student") it.copy(
                    active = false
                ) else it
            })
        }
        repository.save(
            ClassFixtures.classes.first().copy(active = false, state = ClassState.COMPLETED)
        )
        assertTrue("ads2024" in store.data.value.users.first { it.id == "student" }.classIds)
        assertTrue("ads2024" !in store.data.value.users.first { it.id == "teacher" }.classIds)
        assertTrue(store.data.value.membershipChanges.any { it.userId == "teacher" })
        assertThrows(DomainException::class.java) { runBlocking { repository.save(ClassFixtures.classes.first()) } }
    }
}
