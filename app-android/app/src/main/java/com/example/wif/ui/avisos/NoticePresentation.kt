package com.example.wif.ui.avisos


import com.example.wif.domain.model.Notice as PresentationNotice
import com.example.wif.domain.model.NoticeCategory as PresentationCategory
import com.example.wif.domain.model.NoticeStatus
import com.example.wif.domain.DemoData
import com.example.wif.domain.avisos.Notice
import com.example.wif.domain.avisos.NoticeCategory
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.avisos.targets
import com.example.wif.domain.avisos.snapshotRecipients

fun NoticeCategory.toPresentation(): PresentationCategory = when (this) {
    NoticeCategory.CLASS_CHANGE -> PresentationCategory.ALTERACAO_AULA; NoticeCategory.MAKEUP -> PresentationCategory.REPOSICAO; NoticeCategory.ACTIVITY -> PresentationCategory.ATIVIDADE; NoticeCategory.CAMPUS -> PresentationCategory.CAMPUS; NoticeCategory.ACADEMIC -> PresentationCategory.ACADEMICO
}

fun PresentationCategory.toDomain(): NoticeCategory = when (this) {
    PresentationCategory.ALTERACAO_AULA -> NoticeCategory.CLASS_CHANGE; PresentationCategory.REPOSICAO -> NoticeCategory.MAKEUP; PresentationCategory.ATIVIDADE -> NoticeCategory.ACTIVITY; PresentationCategory.CAMPUS -> NoticeCategory.CAMPUS; PresentationCategory.ACADEMICO -> NoticeCategory.ACADEMIC
}

fun Notice.toPresentation(data: DemoData, viewer: User): PresentationNotice {
    val author = data.users.firstOrNull { it.id == authorId }
    val scopedClasses = data.classes.filter {
        it.id in targets() && (viewer.role != Role.COORDINATOR || com.example.wif.domain.turmas.canViewClass(
            viewer,
            it
        ))
    }
    val recipients = (this.recipients ?: snapshotRecipients(
        data.users,
        targets()
    )).filter {
        viewer.role != Role.COORDINATOR || it.classIds.intersect(scopedClasses.map { c -> c.id }
            .toSet()).isNotEmpty()
    }
    return PresentationNotice(
        id = id,
        title = title,
        message = message,
        category = category.toPresentation(),
        authorId = authorId,
        authorName = authorName ?: author?.name ?: "Autor indisponível",
        authorRoleLabel = (authorRole ?: author?.role)?.label.orEmpty(),
        targetTurmaId = targetClassId,
        targetLabel = scopedClasses.joinToString(" • ") { it.name }.ifBlank { "Arquivo de avisos" },
        subjectName = subjectName,
        eventDateLabel = eventDateLabel,
        eventTimeLabel = eventTimeLabel,
        attachmentName = attachment?.name,
        attachmentUri = attachment?.id,
        attachmentSizeBytes = attachment?.size,
        notifyRecipients = notifyRecipients,
        status = if (publishedAt == null) NoticeStatus.RASCUNHO else NoticeStatus.PUBLICADO,
        publishedAtMillis = publishedAt ?: 0L,
        readCount = recipients.count { it.userId in readBy },
        totalRecipients = recipients.size,
        isReadByCurrentUser = viewer.id in readBy,
        targetTurmaIds = targets(),
        event = event.name,
        replacesNoticeId = replacesNoticeId,
        cancelled = cancelledAt != null,
        cancellationReason = cancellationReason,
        version = version
    )
}
