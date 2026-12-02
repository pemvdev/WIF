package com.example.wif.data.room

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.wif.domain.historico.AcademicHistory
import com.example.wif.domain.avisos.NoticeRecipient
import com.example.wif.domain.avisos.NoticeRevision
import com.example.wif.domain.avisos.PdfAttachment
import com.example.wif.domain.usuarios.UserLinks

@Entity(tableName = "users", indices = [Index(value = ["registration"], unique = true)])
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(collate = ColumnInfo.NOCASE) val registration: String,
    val role: String,
    val courseId: String,
    val active: Boolean,
    val position: Int
)

@Entity(tableName = "classes")
data class ClassEntity(
    @PrimaryKey val id: String,
    val name: String,
    val courseId: String,
    val semester: Int,
    val shift: String,
    val entryYear: Int,
    val active: Boolean,
    val state: String,
    val position: Int
)

@Entity(
    tableName = "user_courses",
    primaryKeys = ["userId", "courseId"],
    foreignKeys = [ForeignKey(
        entity = UserEntity::class,
        parentColumns = ["id"],
        childColumns = ["userId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class UserCourseEntity(val userId: String, val courseId: String, val position: Int)

@Entity(
    tableName = "user_classes",
    primaryKeys = ["userId", "classId"],
    indices = [Index("classId")],
    foreignKeys = [ForeignKey(
        entity = UserEntity::class,
        parentColumns = ["id"],
        childColumns = ["userId"],
        onDelete = ForeignKey.CASCADE
    ), ForeignKey(
        entity = ClassEntity::class,
        parentColumns = ["id"],
        childColumns = ["classId"],
        onDelete = ForeignKey.RESTRICT
    )]
)
data class UserClassEntity(val userId: String, val classId: String, val position: Int)

@Entity(tableName = "notices", indices = [Index("authorId"), Index("publishedAt")])
data class NoticeEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val category: String,
    val targetClassId: String?,
    val title: String,
    val message: String,
    @Embedded(prefix = "attachment_") val attachment: PdfAttachment?,
    val notifyRecipients: Boolean,
    val publishedAt: Long?,
    val subjectName: String?,
    val eventDateLabel: String?,
    val eventTimeLabel: String?,
    val event: String,
    val replacesNoticeId: String?,
    val recipients: List<NoticeRecipient>?,
    val authorName: String?,
    val authorRole: String?,
    val version: Int,
    val updatedAt: Long?,
    val cancelledAt: Long?,
    val cancellationReason: String?,
    val revisions: List<NoticeRevision>,
    val position: Int
)

@Entity(
    tableName = "notice_targets",
    primaryKeys = ["noticeId", "classId"],
    foreignKeys = [ForeignKey(
        entity = NoticeEntity::class,
        parentColumns = ["id"],
        childColumns = ["noticeId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class NoticeTargetEntity(val noticeId: String, val classId: String, val position: Int)

@Entity(
    tableName = "notice_reads",
    primaryKeys = ["noticeId", "userId"],
    foreignKeys = [ForeignKey(
        entity = NoticeEntity::class,
        parentColumns = ["id"],
        childColumns = ["noticeId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class NoticeReadEntity(
    val noticeId: String,
    val userId: String,
    val read: Boolean,
    val readAt: Long?
)

@Entity(
    tableName = "credentials",
    foreignKeys = [ForeignKey(
        entity = UserEntity::class,
        parentColumns = ["id"],
        childColumns = ["userId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class CredentialEntity(
    @PrimaryKey val userId: String,
    val salt: String,
    val hash: String,
    val position: Int
)

@Entity(tableName = "membership_changes", indices = [Index("userId")])
data class MembershipEntity(
    @PrimaryKey val position: Int,
    val userId: String,
    val before: UserLinks?,
    val after: UserLinks,
    val changedAt: Long,
    val actorId: String,
    val reason: String
)

@Entity(tableName = "storage_state")
data class StorageStateEntity(
    @PrimaryKey val id: Int = 1,
    val revision: Long,
    val linkSchemaVersion: Int,
    val notifiedNotices: Map<String, Set<String>>,
    val legacyHistories: List<AcademicHistory>
)
