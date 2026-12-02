package com.example.wif.ui.avisos

import com.example.wif.domain.model.Notice
import com.example.wif.domain.model.NoticeStatus
import com.example.wif.AppContainer
import com.example.wif.domain.avisos.NoticeEvent
import com.example.wif.domain.avisos.NoticeInput

suspend fun AppContainer.saveNoticeForm(value: Notice) {
    val previous = notices.authored().firstOrNull { it.id == value.id }
    val attachment = value.attachmentUri?.let { uri ->
        if (uri == previous?.attachment?.id) previous.attachment else pdfStorage.importPdf(uri)
    }
    notices.save(
        NoticeInput(
            id = value.id,
            category = value.category.toDomain(),
            targetClassId = value.targetTurmaId,
            title = value.title,
            message = value.message,
            attachment = attachment,
            notifyRecipients = value.notifyRecipients,
            publish = value.status == NoticeStatus.PUBLICADO,
            eventDateLabel = value.eventDateLabel,
            eventTimeLabel = value.eventTimeLabel,
            targetClassIds = value.targetTurmaIds,
            event = NoticeEvent.valueOf(value.event),
            replacesNoticeId = value.replacesNoticeId
        )
    )
}
