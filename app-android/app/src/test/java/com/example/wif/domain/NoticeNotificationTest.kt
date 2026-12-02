package com.example.wif.domain

import com.example.wif.domain.auth.AuthRepository
import com.example.wif.domain.avisos.NoticeFixtures
import com.example.wif.domain.avisos.NoticeNotificationCoordinator
import com.example.wif.domain.avisos.NoticeNotifications

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoticeNotificationTest {
    private class Gateway(enabled: Boolean = true) : NoticeNotifications {
        override val availability = MutableStateFlow(enabled)
        val posted = mutableListOf<String>()
        var allowed = emptySet<String>()
        override fun post(userId: String, noticeId: String): Boolean {
            posted += noticeId; return true
        }

        override fun cancelExcept(userId: String?, noticeIds: Set<String>) {
            allowed = noticeIds
        }
    }

    private fun auth(id: String?): AuthRepository = object : AuthRepository {
        override val session = MutableStateFlow(id)
        override suspend fun login(registration: String, password: String) {
            error("Não utilizado neste teste")
        }

        override suspend fun requireUser(): User =
            DemoFixtures.users.first { it.id == session.value }

        override fun signOut() {
            session.value = null
        }
    }

    @Test
    fun onlyAuthorizedPublishedUnreadAndOptedInNoticesAreDeliveredOnce() = runBlocking<Unit> {
        val store = MemoryDemoStore(DemoData(notices = NoticeFixtures.notices.map {
            when (it.id) {
                "makeup" -> it.copy(notifyRecipients = false); "campus" -> it.copy(readBy = setOf("student")); else -> it
            }
        } + NoticeFixtures.notices.first().copy(id = "draft", publishedAt = null)))
        val gateway = Gateway()
        val coordinator = NoticeNotificationCoordinator(store, auth("student"), gateway)
        coordinator.reconcile(store.data.value, "student")
        coordinator.reconcile(store.data.value, "student")
        assertEquals(listOf("class-change"), gateway.posted)
        assertEquals(setOf("class-change"), gateway.allowed)
    }

    @Test
    fun deniedPermissionDoesNotLosePendingDelivery() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val gateway = Gateway(false)
        val coordinator = NoticeNotificationCoordinator(store, auth("student"), gateway)
        coordinator.reconcile(store.data.value, "student")
        assertTrue(gateway.posted.isEmpty())
        assertTrue(store.data.value.notifiedNotices.isEmpty())
        gateway.availability.value = true
        coordinator.reconcile(store.data.value, "student")
        assertEquals(setOf("class-change", "makeup"), gateway.posted.toSet())
    }

    @Test
    fun logoutInactiveStudentAndReadStatusRemoveVisibleNotifications() = runBlocking<Unit> {
        val store = MemoryDemoStore()
        val currentAuth = auth("student")
        val gateway = Gateway()
        val coordinator = NoticeNotificationCoordinator(store, currentAuth, gateway)
        coordinator.reconcile(store.data.value, "student")
        store.update { data -> data.copy(notices = data.notices.map { it.copy(readBy = setOf("student")) }) }
        coordinator.reconcile(store.data.value, "student")
        assertTrue(gateway.allowed.isEmpty())
        currentAuth.signOut()
        coordinator.reconcile(store.data.value, null)
        assertTrue(gateway.allowed.isEmpty())
        coordinator.reconcile(
            DemoData(users = DemoFixtures.users.map { it.copy(active = false) }),
            "student"
        )
        assertTrue(gateway.allowed.isEmpty())
    }

    @Test
    fun editsNotifyAgainAndLegacyLedgerDoesNotReplayTheOriginalVersion() = runBlocking<Unit> {
        val notice = NoticeFixtures.notices.first()
        val store = MemoryDemoStore(
            DemoData(
                notices = listOf(notice),
                notifiedNotices = mapOf("student" to setOf("${notice.id}:${notice.publishedAt}"))
            )
        )
        val gateway = Gateway()
        val coordinator = NoticeNotificationCoordinator(store, auth("student"), gateway)
        coordinator.reconcile(store.data.value, "student")
        assertTrue(gateway.posted.isEmpty())
        store.update { it.copy(notices = listOf(notice.copy(version = 2))) }
        coordinator.reconcile(store.data.value, "student")
        coordinator.reconcile(store.data.value, "student")
        assertEquals(listOf(notice.id), gateway.posted)
        store.update { it.copy(notices = listOf(notice.copy(version = 3, cancelledAt = 1))) }
        coordinator.reconcile(store.data.value, "student")
        assertTrue(gateway.allowed.isEmpty())
    }
}
