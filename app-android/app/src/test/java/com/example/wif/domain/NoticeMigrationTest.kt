package com.example.wif.domain

import com.example.wif.domain.auth.LocalAuthRepository
import com.example.wif.domain.avisos.DemoNoticeRepository
import com.example.wif.domain.avisos.NoticeCategory
import com.example.wif.domain.avisos.NoticeInput

import com.example.wif.data.Pbkdf2PasswordHasher
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class NoticeMigrationTest {
    @Test
    fun optionalReferenceFieldsArePersistedAndBounded() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.TEACHER)
        val repository = DemoNoticeRepository(store, auth, MemoryPdfStorage())
        val input = NoticeInput(
            category = NoticeCategory.ACADEMIC,
            targetClassId = "ads2024",
            title = "Aviso acadêmico",
            message = "Encontro no laboratório.",
            publish = true,
            eventDateLabel = "2026-12-01",
            eventTimeLabel = "19:00"
        )
        repository.save(input)
        assertEquals("2026-12-01", repository.authored().last().eventDateLabel)
        assertEquals("19:00", repository.authored().last().eventTimeLabel)
        assertThrows(DomainException::class.java) {
            runBlocking {
                repository.save(
                    input.copy(
                        eventDateLabel = "x".repeat(81)
                    )
                )
            }
        }
    }

    @Test
    fun deletionRequiresTheAuthorAndAnActiveSession() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        val repository = DemoNoticeRepository(store, auth, MemoryPdfStorage())
        auth.loginAs(Role.CAE)
        assertThrows(DomainException::class.java) { runBlocking { repository.delete("class-change") } }
        auth.loginAs(Role.TEACHER)
        repository.delete("class-change")
        org.junit.Assert.assertNotNull(store.data.value.notices.first { it.id == "class-change" }.cancelledAt)
        auth.signOut()
        assertThrows(DomainException::class.java) { runBlocking { repository.delete("makeup") } }
    }
}
