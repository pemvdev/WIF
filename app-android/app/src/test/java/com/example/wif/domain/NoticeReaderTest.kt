package com.example.wif.domain

import com.example.wif.data.Pbkdf2PasswordHasher
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class NoticeReaderTest {
    @Test fun studentSeesCampusAndOwnClassAndReadingIsIdempotent() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.STUDENT)
        val reader = DemoNoticeReader(store, auth, MemoryPdfStorage())
        assertEquals(setOf("class-change", "makeup", "campus"), reader.visible().map { it.id }.toSet())
        assertThrows(DomainException::class.java) { runBlocking { reader.find("other-course") } }
        assertThrows(DomainException::class.java) { runBlocking { reader.markRead("other-course") } }
        reader.markRead("class-change")
        reader.markRead("class-change")
        assertEquals(setOf("student"), reader.find("class-change").readBy)
        auth.loginAs(Role.TEACHER)
        assertFalse(auth.requireUser().id in reader.find("class-change").readBy)
    }
    @Test fun draftIsNeverVisibleAndInactiveSessionCannotRead() = runBlocking<Unit> {
        val draft = NoticeFixtures.notices.first().copy(id = "draft", publishedAt = null)
        val store = MemoryDemoStore(DemoData(notices = NoticeFixtures.notices + draft))
        val auth = LocalAuthRepository(store, Pbkdf2PasswordHasher())
        auth.loginAs(Role.CAE)
        val reader = DemoNoticeReader(store, auth, MemoryPdfStorage())
        assertThrows(DomainException::class.java) { runBlocking { reader.find("draft") } }
        store.update { it.copy(users = it.users.map { user -> user.copy(active = false) }) }
        assertThrows(DomainException::class.java) { runBlocking { reader.visible() } }
    }
}
