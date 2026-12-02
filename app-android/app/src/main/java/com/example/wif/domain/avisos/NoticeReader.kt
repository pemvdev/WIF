package com.example.wif.domain.avisos

import com.example.wif.domain.DemoStore
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.auth.AuthRepository
import com.example.wif.domain.ensure
import com.example.wif.domain.turmas.SchoolClass
import com.example.wif.domain.turmas.canViewClass

import kotlinx.coroutines.flow.first

fun canReadNotice(user: User, notice: Notice, classes: List<SchoolClass>): Boolean {
    if (!user.active || notice.publishedAt == null) return false
    if (user.role == Role.TEACHER) return notice.authorId == user.id
    if (notice.authorRole != Role.TEACHER) return false
    return when (user.role) {
        Role.STUDENT -> notice.recipients.orEmpty().any { it.userId == user.id }
        Role.CAE -> true
        Role.COORDINATOR -> classes.any { it.id in notice.targets() && canViewClass(user, it) }
        else -> false
    }
}

interface NoticeReader {
    suspend fun visible(): List<Notice>
    suspend fun find(id: String): Notice
    suspend fun markRead(id: String)
    suspend fun openAttachment(id: String)
}

class DemoNoticeReader(
    private val store: DemoStore,
    private val auth: AuthRepository,
    private val pdfStorage: PdfStorage
) : NoticeReader {
    override suspend fun visible(): List<Notice> {
        val user = auth.requireUser()
        val data = store.data.first()
        return data.notices.filter { canReadNotice(user, it, data.classes) }
            .sortedByDescending { it.publishedAt }
    }

    override suspend fun find(id: String): Notice {
        val notice = visible().firstOrNull { it.id == id }
        ensure(notice != null, "Aviso não encontrado ou acesso não permitido.")
        return notice!!
    }

    override suspend fun markRead(id: String) {
        val session = auth.requireUser()
        store.update { data ->
            ensure(auth.session.value == session.id, "Sua sessão terminou. Entre novamente.")
            val user = data.users.firstOrNull { it.id == session.id && it.active }
            val notice = data.notices.firstOrNull { it.id == id }
            ensure(
                user != null && notice != null && canReadNotice(user, notice, data.classes),
                "Aviso não encontrado ou acesso não permitido."
            )
            data.copy(notices = data.notices.map {
                if (it.id == id) it.copy(
                    readBy = it.readBy + user!!.id,
                    readAt = if (user.id in it.readAt) it.readAt else it.readAt + (user.id to System.currentTimeMillis())
                ) else it
            })
        }
    }

    override suspend fun openAttachment(id: String) {
        val attachment = find(id).attachment
        ensure(
            attachment != null && pdfStorage.isValid(attachment),
            "Anexo indisponível neste dispositivo."
        )
        pdfStorage.open(attachment!!)
    }
}
