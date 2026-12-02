package com.example.wif.domain

import com.example.wif.domain.avisos.MAX_PDF_BYTES

import com.example.wif.domain.auth.LocalAuthRepository
import com.example.wif.domain.avisos.DemoNoticeRepository
import com.example.wif.domain.avisos.NoticeCategory
import com.example.wif.domain.avisos.NoticeEvent
import com.example.wif.domain.avisos.NoticeInput
import com.example.wif.domain.avisos.PdfAttachment
import com.example.wif.domain.avisos.PdfStorage
import com.example.wif.domain.avisos.targets

import com.example.wif.data.Pbkdf2PasswordHasher
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class MemoryPdfStorage : PdfStorage {
    override suspend fun importPdf(contentUri: String): PdfAttachment =
        error("Não usado no domínio")

    override suspend fun isValid(attachment: PdfAttachment): Boolean = attachment.id == "valid"
    override fun open(attachment: PdfAttachment) = Unit
}

class NoticeRepositoryTest {
    private fun input(target: String? = "ads2024", publish: Boolean = true) = NoticeInput(
        category = NoticeCategory.CLASS_CHANGE,
        targetClassId = target,
        title = "Aviso de teste",
        message = "Mensagem acadêmica",
        publish = publish
    )

    @Test
    fun publisherScopeAndOwnershipAreEnforced() = runBlocking<Unit> {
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

    @Test
    fun contentAndAttachmentLimitsAreValidated() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.CAE)
        val repository = DemoNoticeRepository(store, auth, MemoryPdfStorage())
        listOf(
            input().copy(message = ""),
            input().copy(title = "a"),
            input().copy(message = "a".repeat(5001)),
            input().copy(attachment = PdfAttachment("valid", "a.pdf", MAX_PDF_BYTES + 1)),
            input().copy(attachment = PdfAttachment("invalid", "a.pdf", 10))
        ).forEach { invalid ->
            assertThrows(DomainException::class.java) { runBlocking { repository.save(invalid) } }
        }
        store.update { it.copy(classes = it.classes.map { schoolClass -> schoolClass.copy(active = false) }) }
        assertThrows(DomainException::class.java) { runBlocking { repository.save(input()) } }
    }

    @Test
    fun publicationFreezesAudienceAndKeepsVersionsAndCancellation() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.TEACHER)
        val repository = DemoNoticeRepository(store, auth, MemoryPdfStorage())
        repository.save(input().copy(targetClassIds = setOf("ads2024", "ads2025")))
        val notice = repository.authored().last()
        assertEquals(setOf("student", "ads-student"), notice.recipients!!.map { it.userId }.toSet())
        store.update { data ->
            data.copy(users = data.users.map {
                if (it.id == "student") it.copy(
                    active = false
                ) else it
            })
        }
        repository.save(
            input().copy(
                id = notice.id,
                targetClassIds = notice.targets(),
                message = "Mensagem atualizada"
            )
        )
        val updated = repository.authored().last()
        assertEquals(notice.recipients, updated.recipients)
        assertEquals(1, updated.revisions.size)
        assertThrows(DomainException::class.java) {
            runBlocking {
                repository.save(
                    input().copy(
                        id = notice.id,
                        targetClassIds = setOf("ads2025")
                    )
                )
            }
        }
        repository.delete(notice.id, "Comunicado substituído")
        assertEquals(2, repository.authored().last().revisions.size)
        org.junit.Assert.assertNotNull(repository.authored().last().cancelledAt)
    }

    @Test
    fun eventDatesAndMakeupReferencesAreValidated() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.TEACHER)
        val repository = DemoNoticeRepository(store, auth, MemoryPdfStorage())
        val absence = input().copy(
            event = NoticeEvent.ABSENCE,
            eventDateLabel = "2026-12-01",
            eventTimeLabel = "19:00"
        )
        assertThrows(DomainException::class.java) {
            runBlocking {
                repository.save(
                    absence.copy(
                        eventDateLabel = "2026-02-30"
                    )
                )
            }
        }
        assertThrows(DomainException::class.java) {
            runBlocking {
                repository.save(
                    absence.copy(
                        eventTimeLabel = "25:00"
                    )
                )
            }
        }
        repository.save(absence)
        val id = repository.authored().last().id
        repository.save(
            input().copy(
                event = NoticeEvent.MAKEUP,
                replacesNoticeId = id,
                eventDateLabel = "2026-12-02",
                eventTimeLabel = "19:00"
            )
        )
        assertThrows(DomainException::class.java) {
            runBlocking {
                repository.save(
                    input().copy(
                        event = NoticeEvent.MAKEUP,
                        replacesNoticeId = id,
                        eventDateLabel = "2026-12-03",
                        eventTimeLabel = "19:00"
                    )
                )
            }
        }
    }

}
