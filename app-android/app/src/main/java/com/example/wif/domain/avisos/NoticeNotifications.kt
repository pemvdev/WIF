package com.example.wif.domain.avisos

import com.example.wif.domain.DemoData
import com.example.wif.domain.DemoStore
import com.example.wif.domain.Role
import com.example.wif.domain.auth.AuthRepository

import kotlinx.coroutines.flow.StateFlow

interface NoticeNotifications {
    val availability: StateFlow<Boolean>
    fun post(userId: String, noticeId: String): Boolean
    fun cancelExcept(userId: String?, noticeIds: Set<String>)
}

class NoticeNotificationCoordinator(
    private val store: DemoStore,
    private val auth: AuthRepository,
    private val notifications: NoticeNotifications
) {
    suspend fun reconcile(data: DemoData, sessionId: String?) {
        val user =
            data.users.firstOrNull { it.id == sessionId && it.active && it.role == Role.STUDENT }
        val eligible = if (user == null) emptyList() else data.notices.filter {
            it.cancelledAt == null && it.notifyRecipients && user.id !in it.readBy && it.authorId != user.id && canReadNotice(
                user,
                it,
                data.classes
            )
        }
        notifications.cancelExcept(user?.id, eligible.map { it.id }.toSet())
        if (user == null || !notifications.availability.value) return
        val delivered = data.notifiedNotices[user.id].orEmpty()
        val posted = mutableSetOf<String>()
        for (notice in eligible) {
            val version = "${notice.id}:v${notice.version}"
            val alreadyDelivered =
                version in delivered || (notice.version == 1 && "${notice.id}:${notice.publishedAt}" in delivered)
            if (auth.session.value != user.id) return
            if (!alreadyDelivered && notifications.post(user.id, notice.id)) posted += version
        }
        if (posted.isNotEmpty()) store.update { current ->
            if (auth.session.value != user.id) current else current.copy(notifiedNotices = current.notifiedNotices + (user.id to (current.notifiedNotices[user.id].orEmpty() + posted)))
        }
    }
}
