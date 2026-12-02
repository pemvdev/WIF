package com.example.wif.domain.historico

import com.example.wif.domain.DemoData
import com.example.wif.domain.DemoStore
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.auth.AuthRepository
import com.example.wif.domain.avisos.Notice
import com.example.wif.domain.avisos.NoticeEvent
import com.example.wif.domain.avisos.canReadNotice
import com.example.wif.domain.avisos.targets
import com.example.wif.domain.avisos.validNoticeDate
import com.example.wif.domain.avisos.validNoticeTime
import com.example.wif.domain.ensure
import com.example.wif.domain.turmas.canViewClass

import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable

// Retained solely to decode older local files; no student academic screen consumes these records.
@Serializable
enum class AcademicStatus(val label: String) {
    APPROVED("Aprovado"), FAILED("Reprovado"), IN_PROGRESS(
        "Em curso"
    )
}

@Serializable
data class SubjectResult(
    val subject: String,
    val period: String,
    val grade: Double?,
    val attendance: Int,
    val status: AcademicStatus
)

@Serializable
data class AcademicHistory(
    val studentId: String,
    val courseId: String,
    val classId: String,
    val entryYear: Int,
    val shift: String,
    val results: List<SubjectResult>,
    val updatedAt: Long
)


object HistoryFixtures {
    val histories = emptyList<AcademicHistory>()
}

data class NoticeAttendance(
    val absences: Int,
    val presences: Int,
    val compensated: Int,
    val pending: Int,
    val percentage: Double?
)

data class TeacherNoticeHistory(
    val teacher: User,
    val notices: List<Notice>,
    val attendance: NoticeAttendance
)

fun attendanceFromNotices(notices: List<Notice>): NoticeAttendance {
    val active = notices.filter {
        it.publishedAt != null && it.cancelledAt == null && validNoticeDate(it.eventDateLabel.orEmpty()) && validNoticeTime(
            it.eventTimeLabel.orEmpty()
        )
    }.distinctBy { it.id }
    val absences = active.filter { it.event == NoticeEvent.ABSENCE }.map { it.id }.toSet()
    val presences = active.count { it.event == NoticeEvent.PRESENCE }
    val compensated =
        active.filter { it.event == NoticeEvent.MAKEUP && it.replacesNoticeId in absences }
            .mapNotNull { it.replacesNoticeId }.distinct().size
    val base = absences.size + presences
    return NoticeAttendance(
        absences.size,
        presences,
        compensated,
        absences.size - compensated,
        if (base == 0) null else kotlin.math.round(1000.0 * (presences + compensated) / base) / 10
    )
}

fun scopedTeacherNotices(actor: User, data: DemoData, classId: String? = null): List<Notice> =
    data.notices.filter {
        it.authorRole == Role.TEACHER && canReadNotice(
            actor,
            it,
            data.classes
        ) && (classId == null || classId in it.targets())
    }.sortedByDescending { it.updatedAt ?: it.publishedAt }

fun noticeDate(notice: Notice): String =
    notice.eventDateLabel?.takeIf(::validNoticeDate) ?: java.text.SimpleDateFormat(
        "yyyy-MM-dd",
        java.util.Locale.ROOT
    ).format(java.util.Date(notice.publishedAt ?: 0))

interface HistoryRepository {
    suspend fun teachers(classId: String? = null): List<User>
    suspend fun find(
        teacherId: String,
        classId: String? = null,
        from: String = "",
        to: String = ""
    ): TeacherNoticeHistory
}

class DemoHistoryRepository(private val store: DemoStore, private val auth: AuthRepository) :
    HistoryRepository {
    override suspend fun teachers(classId: String?): List<User> {
        val actor = auth.requireUser()
        ensure(actor.role != Role.STUDENT, "Alunos consultam apenas seus avisos recebidos.")
        val data = store.data.first()
        if (classId != null) ensure(data.classes.any {
            it.id == classId && (canViewClass(
                actor,
                it
            ) || (actor.role == Role.TEACHER && data.notices.any { n -> n.authorId == actor.id && classId in n.targets() }))
        }, "Turma não encontrada ou acesso não permitido.")
        val records = scopedTeacherNotices(actor, data, classId)
        val authorIds = records.map { it.authorId }.toSet()
        return data.users.filter { teacher ->
            if (actor.role == Role.TEACHER) teacher.id == actor.id else teacher.id in authorIds || (teacher.role == Role.TEACHER && data.classes.any {
                it.id in teacher.classIds && canViewClass(
                    actor,
                    it
                ) && (classId == null || classId == it.id)
            })
        }.sortedBy { it.name }
    }

    override suspend fun find(
        teacherId: String,
        classId: String?,
        from: String,
        to: String
    ): TeacherNoticeHistory {
        val actor = auth.requireUser()
        ensure(
            from.isBlank() || validNoticeDate(from),
            "Informe uma data inicial válida no formato AAAA-MM-DD."
        )
        ensure(
            to.isBlank() || validNoticeDate(to),
            "Informe uma data final válida no formato AAAA-MM-DD."
        )
        ensure(
            from.isBlank() || to.isBlank() || from <= to,
            "A data inicial deve ser anterior à data final."
        )
        val teacher = teachers(classId).firstOrNull { it.id == teacherId }
        ensure(teacher != null, "Professor não encontrado ou acesso não permitido.")
        val data = store.data.first()
        val notices = scopedTeacherNotices(
            actor,
            data,
            classId
        ).filter {
            it.authorId == teacherId && (from.isBlank() || noticeDate(it) >= from) && (to.isBlank() || noticeDate(
                it
            ) <= to)
        }
        return TeacherNoticeHistory(teacher!!, notices, attendanceFromNotices(notices))
    }
}
