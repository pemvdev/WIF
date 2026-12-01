package com.example.wif.domain

import com.example.wif.data.Pbkdf2PasswordHasher
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class MemoryPdfStorage : PdfStorage {
    override suspend fun importPdf(contentUri: String): PdfAttachment = error("Não usado no domínio")
    override suspend fun isValid(attachment: PdfAttachment): Boolean = attachment.id == "valid"
    override fun open(attachment: PdfAttachment) = Unit
}

class NoticeRepositoryTest {
    private fun input(target: String? = "ads2024", publish: Boolean = true) = NoticeInput(category = NoticeCategory.CLASS_CHANGE, targetClassId = target, title = "Aviso de teste", message = "Mensagem acadêmica", publish = publish)

    @Test fun publisherScopeAndOwnershipAreEnforced() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        val repository = DemoNoticeRepository(store, auth, MemoryPdfStorage()) { 1000L }
        auth.loginAs(Role.STUDENT)
        assertThrows(DomainException::class.java) { runBlocking { repository.save(input()) } }
        auth.loginAs(Role.TEACHER)
        assertThrows(DomainException::class.java) { runBlocking { repository.save(input("info2026")) } }
        assertThrows(DomainException::class.java) { runBlocking { repository.save(input(null)) } }
        repository.save(input(publish = false))
        val draft = repository.authored().last()
        assertNull(draft.publishedAt)
        repository.save(input().copy(id = draft.id))
        assertEquals(1000L, repository.authored().last().publishedAt)
        auth.loginAs(Role.COORDINATOR)
        assertThrows(DomainException::class.java) { runBlocking { repository.save(input().copy(id = draft.id)) } }
    }
    @Test fun contentAndAttachmentLimitsAreValidated() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.CAE)
        val repository = DemoNoticeRepository(store, auth, MemoryPdfStorage())
        listOf(input().copy(message = ""), input().copy(title = "a"), input().copy(message = "a".repeat(5001)), input().copy(attachment = PdfAttachment("valid", "a.pdf", MAX_PDF_BYTES + 1)), input().copy(attachment = PdfAttachment("invalid", "a.pdf", 10))).forEach { invalid ->
            assertThrows(DomainException::class.java) { runBlocking { repository.save(invalid) } }
        }
        store.update { it.copy(classes = it.classes.map { schoolClass -> schoolClass.copy(active = false) }) }
        assertThrows(DomainException::class.java) { runBlocking { repository.save(input()) } }
    }
}
