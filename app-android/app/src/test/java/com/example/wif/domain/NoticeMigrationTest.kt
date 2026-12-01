package com.example.wif.domain

import com.example.wif.data.Pbkdf2PasswordHasher
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class NoticeMigrationTest {
    @Test fun optionalReferenceFieldsArePersistedAndBounded() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.TEACHER)
        val repository = DemoNoticeRepository(store, auth, MemoryPdfStorage())
        val input = NoticeInput(category = NoticeCategory.ACADEMIC, targetClassId = "ads2024", title = "Aviso acadêmico", message = "Encontro no laboratório.", publish = true, subjectName = "Banco de Dados II", eventDateLabel = "01/12/2026", eventTimeLabel = "19h")
        repository.save(input)
        assertEquals("Banco de Dados II", repository.authored().last().subjectName)
        assertEquals("19h", repository.authored().last().eventTimeLabel)
        assertThrows(DomainException::class.java) { runBlocking { repository.save(input.copy(eventDateLabel = "x".repeat(81))) } }
    }

    @Test fun deletionRequiresTheAuthorAndAnActiveSession() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        val repository = DemoNoticeRepository(store, auth, MemoryPdfStorage())
        auth.loginAs(Role.CAE)
        assertThrows(DomainException::class.java) { runBlocking { repository.delete("class-change") } }
        auth.loginAs(Role.TEACHER)
        repository.delete("class-change")
        assertFalse(store.data.value.notices.any { it.id == "class-change" })
        auth.signOut()
        assertThrows(DomainException::class.java) { runBlocking { repository.delete("makeup") } }
    }
}
