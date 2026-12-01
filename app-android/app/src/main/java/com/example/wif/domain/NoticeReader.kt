package com.example.wif.domain

import kotlinx.coroutines.flow.first

fun canReadNotice(user: User, notice: Notice, classes: List<SchoolClass>): Boolean {
    if (notice.publishedAt == null) return false
    if (notice.targetClassId == null || user.role == Role.CAE || notice.authorId == user.id) return true
    val schoolClass = classes.firstOrNull { it.id == notice.targetClassId } ?: return false
    return canViewClass(user, schoolClass)
}

interface NoticeReader {
    suspend fun visible(): List<Notice>
    suspend fun find(id: String): Notice
    suspend fun markRead(id: String)
    suspend fun openAttachment(id: String)
}

class DemoNoticeReader(private val store: DemoStore, private val auth: AuthRepository, private val pdfStorage: PdfStorage) : NoticeReader {
    override suspend fun visible(): List<Notice> {
        val user = auth.requireUser()
        val data = store.data.first()
        return data.notices.filter { canReadNotice(user, it, data.classes) }.sortedByDescending { it.publishedAt }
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
            ensure(user != null && notice != null && canReadNotice(user, notice, data.classes), "Aviso não encontrado ou acesso não permitido.")
            data.copy(notices = data.notices.map { if (it.id == id) it.copy(readBy = it.readBy + user!!.id) else it })
        }
    }

    override suspend fun openAttachment(id: String) {
        val attachment = find(id).attachment
        ensure(attachment != null && pdfStorage.isValid(attachment), "Anexo indisponível neste dispositivo.")
        pdfStorage.open(attachment!!)
    }
}
