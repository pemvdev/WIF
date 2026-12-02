package com.example.wif.data

import com.example.wif.domain.DemoData
import com.example.wif.domain.avisos.snapshotRecipients
import com.example.wif.domain.avisos.targets

internal fun migrateNoticeAudiences(data: DemoData): DemoData =
    data.copy(notices = data.notices.map { notice ->
        val author = data.users.firstOrNull { it.id == notice.authorId }
        notice.copy(
            recipients = notice.recipients
                ?: if (notice.publishedAt == null) null else snapshotRecipients(
                    data.users,
                    notice.targets()
                ),
            authorName = notice.authorName ?: author?.name,
            authorRole = notice.authorRole ?: author?.role
        )
    })
