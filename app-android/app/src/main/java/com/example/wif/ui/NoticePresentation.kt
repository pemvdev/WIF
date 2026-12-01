package com.example.wif.ui

import br.edu.ifsp.salto.wif.domain.model.Notice as PresentationNotice
import br.edu.ifsp.salto.wif.domain.model.NoticeCategory as PresentationCategory
import br.edu.ifsp.salto.wif.domain.model.NoticeStatus
import com.example.wif.domain.DemoData
import com.example.wif.domain.Notice
import com.example.wif.domain.NoticeCategory
import com.example.wif.domain.Role
import com.example.wif.domain.User

fun NoticeCategory.toPresentation(): PresentationCategory = when (this) { NoticeCategory.CLASS_CHANGE -> PresentationCategory.ALTERACAO_AULA; NoticeCategory.MAKEUP -> PresentationCategory.REPOSICAO; NoticeCategory.ACTIVITY -> PresentationCategory.ATIVIDADE; NoticeCategory.CAMPUS -> PresentationCategory.CAMPUS; NoticeCategory.ACADEMIC -> PresentationCategory.ACADEMICO }
fun PresentationCategory.toDomain(): NoticeCategory = when (this) { PresentationCategory.ALTERACAO_AULA -> NoticeCategory.CLASS_CHANGE; PresentationCategory.REPOSICAO -> NoticeCategory.MAKEUP; PresentationCategory.ATIVIDADE -> NoticeCategory.ACTIVITY; PresentationCategory.CAMPUS -> NoticeCategory.CAMPUS; PresentationCategory.ACADEMICO -> NoticeCategory.ACADEMIC }

fun Notice.toPresentation(data: DemoData, viewer: User): PresentationNotice {
    val author = data.users.firstOrNull { it.id == authorId }
    val schoolClass = data.classes.firstOrNull { it.id == targetClassId }
    val recipients = data.users.filter { it.active && it.role == Role.STUDENT && (targetClassId == null || targetClassId in it.classIds) }
    return PresentationNotice(id = id, title = title, message = message, category = category.toPresentation(), authorId = authorId, authorName = author?.name ?: "Autor indisponível", authorRoleLabel = author?.role?.label.orEmpty(), targetTurmaId = targetClassId, targetLabel = schoolClass?.let { "${it.name} • ${it.semester}º semestre" } ?: "Campus Salto", subjectName = subjectName, eventDateLabel = eventDateLabel, eventTimeLabel = eventTimeLabel, attachmentName = attachment?.name, attachmentUri = attachment?.id, attachmentSizeBytes = attachment?.size, notifyRecipients = notifyRecipients, status = if (publishedAt == null) NoticeStatus.RASCUNHO else NoticeStatus.PUBLICADO, publishedAtMillis = publishedAt ?: 0L, readCount = recipients.count { it.id in readBy }, totalRecipients = recipients.size, isReadByCurrentUser = viewer.id in readBy)
}
