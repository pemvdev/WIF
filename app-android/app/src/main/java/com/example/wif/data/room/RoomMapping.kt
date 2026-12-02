package com.example.wif.data.room

import com.example.wif.domain.turmas.ClassState
import com.example.wif.domain.DemoData
import com.example.wif.domain.usuarios.MembershipChange
import com.example.wif.domain.avisos.Notice
import com.example.wif.domain.avisos.NoticeCategory
import com.example.wif.domain.avisos.NoticeEvent
import com.example.wif.domain.auth.PasswordCredential
import com.example.wif.domain.Role
import com.example.wif.domain.turmas.SchoolClass
import com.example.wif.domain.User

internal suspend fun WifRoomDatabase.readData(): DemoData {
    val state = checkNotNull(storageDao().state()) { "Armazenamento local não inicializado." }
    val courses = userDao().readUserCourses().groupBy { it.userId }
    val classesByUser = userDao().readUserClasses().groupBy { it.userId }
    val targets = noticeDao().readNoticeTargets().groupBy { it.noticeId }
    val reads = noticeDao().readNoticeReads().groupBy { it.noticeId }
    return DemoData(
        users = userDao().readUsers().map {
            User(
                it.id,
                it.name,
                it.registration,
                Role.valueOf(it.role),
                it.courseId,
                classesByUser[it.id].orEmpty().map { link -> link.classId }.toSet(),
                it.active,
                courses[it.id].orEmpty().map { link -> link.courseId }.toSet()
            )
        },
        classes = turmaDao().readClasses().map {
            SchoolClass(
                it.id,
                it.name,
                it.courseId,
                it.semester,
                it.shift,
                it.entryYear,
                it.active,
                ClassState.valueOf(it.state)
            )
        },
        notices = noticeDao().readNotices().map { row ->
            val confirmations = reads[row.id].orEmpty()
            Notice(
                id = row.id,
                authorId = row.authorId,
                category = NoticeCategory.valueOf(row.category),
                targetClassId = row.targetClassId,
                title = row.title,
                message = row.message,
                attachment = row.attachment,
                notifyRecipients = row.notifyRecipients,
                publishedAt = row.publishedAt,
                readBy = confirmations.filter { it.read }.map { it.userId }.toSet(),
                subjectName = row.subjectName,
                eventDateLabel = row.eventDateLabel,
                eventTimeLabel = row.eventTimeLabel,
                targetClassIds = targets[row.id].orEmpty().map { it.classId }.toSet(),
                event = NoticeEvent.valueOf(row.event),
                replacesNoticeId = row.replacesNoticeId,
                recipients = row.recipients,
                authorName = row.authorName,
                authorRole = row.authorRole?.let { Role.valueOf(it) },
                version = row.version,
                updatedAt = row.updatedAt,
                cancelledAt = row.cancelledAt,
                cancellationReason = row.cancellationReason,
                revisions = row.revisions,
                readAt = confirmations.mapNotNull { receipt -> receipt.readAt?.let { receipt.userId to it } }
                    .toMap()
            )
        },
        histories = state.legacyHistories,
        credentials = userDao().readCredentials()
            .map { PasswordCredential(it.userId, it.salt, it.hash) },
        notifiedNotices = state.notifiedNotices,
        membershipChanges = auditDao().readMembershipChanges().map {
            MembershipChange(
                it.userId,
                it.before,
                it.after,
                it.changedAt,
                it.actorId,
                it.reason
            )
        },
        linkSchemaVersion = state.linkSchemaVersion
    )
}

// O contrato atual altera um agregado de dados; todas as tabelas são gravadas na mesma transação.
internal suspend fun WifRoomDatabase.writeData(data: DemoData, revision: Long) {
    fun requireUnique(values: List<String>) {
        check(values.all { it.isNotBlank() } && values.distinct().size == values.size) { "Os dados locais possuem identificadores inválidos ou duplicados." }
    }
    requireUnique(data.users.map { it.id }); requireUnique(data.classes.map { it.id }); requireUnique(
        data.notices.map { it.id }); requireUnique(data.credentials.map { it.userId })
    requireUnique(data.users.map { it.registration.uppercase(java.util.Locale.ROOT) })
    userDao().clearUserClasses(); userDao().clearUserCourses(); noticeDao().clearNoticeReads(); noticeDao().clearNoticeTargets(); userDao().clearCredentials(); auditDao().clearMembershipChanges(); noticeDao().removeMissingNotices(
        data.notices.map { it.id }); userDao().removeMissingUsers(data.users.map { it.id }); turmaDao().removeMissingClasses(
        data.classes.map { it.id })
    turmaDao().saveClasses(data.classes.mapIndexed { index, value ->
        ClassEntity(
            value.id,
            value.name,
            value.courseId,
            value.semester,
            value.shift,
            value.entryYear,
            value.active,
            value.state.name,
            index
        )
    })
    userDao().saveUsers(data.users.mapIndexed { index, value ->
        UserEntity(
            value.id,
            value.name,
            value.registration,
            value.role.name,
            value.courseId,
            value.active,
            index
        )
    })
    userDao().insertUserCourses(data.users.flatMap { user ->
        user.courseIds.mapIndexed { index, id ->
            UserCourseEntity(
                user.id,
                id,
                index
            )
        }
    })
    userDao().insertUserClasses(data.users.flatMap { user ->
        user.classIds.mapIndexed { index, id ->
            UserClassEntity(
                user.id,
                id,
                index
            )
        }
    })
    noticeDao().saveNotices(data.notices.mapIndexed { index, value ->
        NoticeEntity(
            value.id,
            value.authorId,
            value.category.name,
            value.targetClassId,
            value.title,
            value.message,
            value.attachment,
            value.notifyRecipients,
            value.publishedAt,
            value.subjectName,
            value.eventDateLabel,
            value.eventTimeLabel,
            value.event.name,
            value.replacesNoticeId,
            value.recipients,
            value.authorName,
            value.authorRole?.name,
            value.version,
            value.updatedAt,
            value.cancelledAt,
            value.cancellationReason,
            value.revisions,
            index
        )
    })
    noticeDao().insertNoticeTargets(data.notices.flatMap { notice ->
        notice.targetClassIds.mapIndexed { index, id ->
            NoticeTargetEntity(
                notice.id,
                id,
                index
            )
        }
    })
    noticeDao().insertNoticeReads(data.notices.flatMap { notice ->
        (notice.readBy + notice.readAt.keys).map { userId ->
            NoticeReadEntity(
                notice.id,
                userId,
                userId in notice.readBy,
                notice.readAt[userId]
            )
        }
    })
    userDao().insertCredentials(data.credentials.mapIndexed { index, value ->
        CredentialEntity(
            value.userId,
            value.salt,
            value.hash,
            index
        )
    })
    auditDao().insertMembershipChanges(data.membershipChanges.mapIndexed { index, change ->
        MembershipEntity(
            index,
            change.userId,
            change.before,
            change.after,
            change.changedAt,
            change.actorId,
            change.reason
        )
    })
    storageDao().saveState(
        StorageStateEntity(
            revision = revision,
            linkSchemaVersion = data.linkSchemaVersion,
            notifiedNotices = data.notifiedNotices,
            legacyHistories = data.histories
        )
    )
}
