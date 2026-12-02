package com.example.wif.domain.avisos

import com.example.wif.domain.DemoFixtures
import com.example.wif.domain.DemoStore
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.auth.AuthRepository
import com.example.wif.domain.ensure
import com.example.wif.domain.turmas.ClassState
import com.example.wif.domain.turmas.SchoolClass
import com.example.wif.domain.turmas.canViewClass

import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable

const val MAX_PDF_BYTES = 10L * 1024 * 1024

@Serializable
enum class NoticeCategory(val label: String) {
    CLASS_CHANGE("Alteração de aula"), MAKEUP("Reposição"), ACTIVITY(
        "Atividade"
    ),
    CAMPUS("Campus"), ACADEMIC("Acadêmico")
}

@Serializable
data class PdfAttachment(val id: String, val name: String, val size: Long)

@Serializable
enum class NoticeEvent(val label: String) {
    NONE("Comunicado"), ABSENCE("Falta informada"), PRESENCE(
        "Aula realizada"
    ),
    MAKEUP("Reposição realizada")
}

@Serializable
data class NoticeRecipient(
    val userId: String,
    val name: String,
    val registration: String,
    val classIds: Set<String>
)

@Serializable
data class NoticeRevision(
    val version: Int,
    val changedAt: Long,
    val actorId: String,
    val action: String,
    val snapshot: Notice
)

@Serializable
data class Notice(
    val id: String,
    val authorId: String,
    val category: NoticeCategory,
    val targetClassId: String?,
    val title: String,
    val message: String,
    val attachment: PdfAttachment? = null,
    val notifyRecipients: Boolean = true,
    val publishedAt: Long? = null,
    val readBy: Set<String> = emptySet(),
    val subjectName: String? = null,
    val eventDateLabel: String? = null,
    val eventTimeLabel: String? = null,
    val targetClassIds: Set<String> = setOfNotNull(targetClassId),
    val event: NoticeEvent = NoticeEvent.NONE,
    val replacesNoticeId: String? = null,
    val recipients: List<NoticeRecipient>? = null,
    val authorName: String? = null,
    val authorRole: Role? = null,
    val version: Int = 1,
    val updatedAt: Long? = null,
    val cancelledAt: Long? = null,
    val cancellationReason: String? = null,
    val revisions: List<NoticeRevision> = emptyList(),
    val readAt: Map<String, Long> = emptyMap()
)

data class NoticeInput(
    val id: String = "",
    val category: NoticeCategory,
    val targetClassId: String?,
    val title: String,
    val message: String,
    val attachment: PdfAttachment? = null,
    val notifyRecipients: Boolean = true,
    val publish: Boolean,
    val subjectName: String? = null,
    val eventDateLabel: String? = null,
    val eventTimeLabel: String? = null,
    val targetClassIds: Set<String> = setOfNotNull(targetClassId),
    val event: NoticeEvent = NoticeEvent.NONE,
    val replacesNoticeId: String? = null
)

fun validNoticeDate(value: String): Boolean {
    if (!value.matches(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}"))) return false
    val position = java.text.ParsePosition(0)
    return java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT)
        .apply { isLenient = false }
        .parse(value, position) != null && position.index == value.length
}

fun validNoticeTime(value: String): Boolean =
    value.matches(Regex("(?:[01][0-9]|2[0-3]):[0-5][0-9]"))

fun Notice.targets(): Set<String> = targetClassIds.ifEmpty { setOfNotNull(targetClassId) }
fun snapshotRecipients(users: List<User>, targetIds: Set<String>): List<NoticeRecipient> =
    users.filter { it.active && it.role == Role.STUDENT && it.classIds.any { id -> id in targetIds } }
        .map { NoticeRecipient(it.id, it.name, it.registration, it.classIds.intersect(targetIds)) }

fun canInspectNotice(user: User, notice: Notice, classes: List<SchoolClass>): Boolean =
    notice.authorId == user.id || (notice.publishedAt != null && (user.role == Role.CAE || (user.role == Role.COORDINATOR && classes.any {
        it.id in notice.targets() && canViewClass(
            user,
            it
        )
    })))

interface PdfStorage {
    suspend fun importPdf(contentUri: String): PdfAttachment
    suspend fun isValid(attachment: PdfAttachment): Boolean
    fun open(attachment: PdfAttachment)
}

fun canPublishTo(user: User, targetClassId: String?, classes: List<SchoolClass>): Boolean =
    user.role == Role.TEACHER && classes.any { it.id == targetClassId && it.active && it.state == ClassState.ACTIVE && it.id in user.classIds && it.courseId in user.courseIds }

interface NoticeRepository {
    suspend fun save(input: NoticeInput)
    suspend fun delete(id: String, reason: String = "Cancelado pelo autor")
    suspend fun authored(): List<Notice>
}

class DemoNoticeRepository(
    private val store: DemoStore,
    private val auth: AuthRepository,
    private val pdfStorage: PdfStorage,
    private val now: () -> Long = System::currentTimeMillis
) : NoticeRepository {
    override suspend fun delete(id: String, reason: String) {
        val session = auth.requireUser()
        ensure(
            reason.trim().length in 3..500,
            "Informe um motivo de cancelamento entre 3 e 500 caracteres."
        )
        store.update { data ->
            val actor = data.users.firstOrNull { it.id == session.id && it.active }
            val notice = data.notices.firstOrNull { it.id == id }
            ensure(
                auth.session.value == session.id && actor?.role == Role.TEACHER && notice != null && notice.authorId == actor.id && notice.cancelledAt == null,
                "Você só pode cancelar seus próprios avisos ativos."
            )
            val timestamp = now()
            val cancelled = notice!!.copy(
                cancelledAt = timestamp,
                cancellationReason = reason.trim(),
                updatedAt = timestamp,
                version = notice.version + 1,
                readBy = emptySet(),
                readAt = emptyMap(),
                revisions = notice.revisions + NoticeRevision(
                    notice.version,
                    timestamp,
                    actor!!.id,
                    "Cancelamento",
                    notice.copy(revisions = emptyList())
                )
            )
            data.copy(notices = data.notices.map { if (it.id == id) cancelled else it })
        }
    }

    override suspend fun authored(): List<Notice> {
        val user = auth.requireUser(); ensure(
            user.role == Role.TEACHER,
            "A publicação é restrita ao professor."
        ); return store.data.first().notices.filter { it.authorId == user.id }
    }

    override suspend fun save(input: NoticeInput) {
        val session = auth.requireUser()
        val title = input.title.trim()
        val message = input.message.trim()
        val targets = input.targetClassIds.ifEmpty { setOfNotNull(input.targetClassId) }
        ensure(
            title.length in 3..120 && title.none { it.isISOControl() },
            "Informe um título entre 3 e 120 caracteres."
        )
        ensure(message.length <= 5000 && message.none { it.isISOControl() && it != '\n' && it != '\t' } && (!input.publish || message.isNotBlank()),
            "Informe uma mensagem válida de até 5000 caracteres.")
        ensure(
            input.subjectName.isNullOrBlank(),
            "O aplicativo não utiliza cadastro de disciplinas."
        )
        ensure(
            input.eventDateLabel.isNullOrBlank() || validNoticeDate(input.eventDateLabel),
            "Informe uma data válida no formato DD/MM/AAAA."
        )
        ensure(
            input.eventTimeLabel.isNullOrBlank() || validNoticeTime(input.eventTimeLabel),
            "Use um horário válido no formato HH:mm."
        )
        if (input.event != NoticeEvent.NONE) ensure(
            validNoticeDate(input.eventDateLabel.orEmpty()) && validNoticeTime(
                input.eventTimeLabel.orEmpty()
            ), "Registros de falta, presença ou reposição exigem data e horário válidos."
        )
        input.attachment?.let {
            ensure(
                it.size in 1..MAX_PDF_BYTES && pdfStorage.isValid(it),
                "Selecione um PDF válido de até 10 MB."
            )
        }
        store.update { data ->
            val actor = data.users.firstOrNull { it.id == session.id && it.active }
            ensure(auth.session.value == session.id && actor?.role == Role.TEACHER && targets.isNotEmpty() && targets.size <= 50 && targets.all {
                canPublishTo(
                    actor,
                    it,
                    data.classes
                )
            }, "Selecione apenas suas turmas ativas.")
            val previous = data.notices.firstOrNull { it.id == input.id }
            ensure(input.id.isBlank() || previous != null, "Aviso não encontrado.")
            ensure(
                previous == null || (previous.authorId == actor!!.id && previous.cancelledAt == null),
                "Você só pode editar seus próprios avisos ativos."
            )
            ensure(
                previous?.publishedAt == null || (input.publish && previous.targets() == targets),
                "Após a publicação, os destinatários são preservados. Crie outro aviso para outras turmas."
            )
            val replacement = data.notices.firstOrNull { it.id == input.replacesNoticeId }
            if (input.event == NoticeEvent.MAKEUP) {
                ensure(
                    replacement != null && replacement.authorId == actor!!.id && replacement.event == NoticeEvent.ABSENCE && replacement.publishedAt != null && replacement.cancelledAt == null && replacement.targets() == targets,
                    "Vincule a reposição a uma falta sua, publicada e com as mesmas turmas."
                )
                ensure(
                    input.eventDateLabel.orEmpty() + input.eventTimeLabel.orEmpty() > replacement!!.eventDateLabel.orEmpty() + replacement.eventTimeLabel.orEmpty(),
                    "A reposição deve ocorrer depois da falta informada."
                )
                ensure(
                    data.notices.none { it.id != input.id && it.replacesNoticeId == replacement.id && it.cancelledAt == null && it.publishedAt != null },
                    "Essa falta já possui uma reposição registrada."
                )
            } else ensure(
                input.replacesNoticeId == null,
                "Apenas reposições podem referenciar uma falta."
            )
            if (input.publish && input.event != NoticeEvent.NONE) ensure(
                data.notices.none {
                    it.id != input.id && it.authorId == actor!!.id && it.publishedAt != null && it.cancelledAt == null && it.event != NoticeEvent.NONE && it.eventDateLabel == input.eventDateLabel && it.eventTimeLabel == input.eventTimeLabel && it.targets()
                        .intersect(targets).isNotEmpty()
                },
                "Já existe um registro de ocorrência para esse horário e turma. Edite ou cancele o anterior."
            )
            val timestamp = now()
            val publishedAt = if (input.publish) previous?.publishedAt ?: timestamp else null
            val saved = Notice(
                id = previous?.id ?: UUID.randomUUID().toString(),
                authorId = actor!!.id,
                category = input.category,
                targetClassId = targets.first(),
                title = title,
                message = message,
                attachment = input.attachment,
                notifyRecipients = input.notifyRecipients,
                publishedAt = publishedAt,
                eventDateLabel = input.eventDateLabel?.ifBlank { null },
                eventTimeLabel = input.eventTimeLabel?.ifBlank { null },
                targetClassIds = targets,
                event = input.event,
                replacesNoticeId = input.replacesNoticeId,
                recipients = previous?.recipients
                    ?: if (input.publish) snapshotRecipients(data.users, targets) else null,
                authorName = previous?.authorName ?: actor.name,
                authorRole = previous?.authorRole ?: actor.role,
                version = (previous?.version ?: 0) + 1,
                updatedAt = timestamp,
                revisions = previous?.revisions.orEmpty() + listOfNotNull(previous?.let {
                    NoticeRevision(
                        it.version,
                        timestamp,
                        actor.id,
                        "Edição",
                        it.copy(revisions = emptyList())
                    )
                })
            )
            data.copy(notices = data.notices.filterNot { it.id == saved.id } + saved)
        }
    }
}

object NoticeFixtures {
    val notices = listOf(
        Notice(
            "class-change",
            "teacher",
            NoticeCategory.CLASS_CHANGE,
            "ads2024",
            "Aula de Banco de Dados transferida",
            "Olá, turma!\n\nA aula será realizada no Laboratório 3, no bloco B. O horário permanece às 19h. Tragam seus materiais.",
            publishedAt = 1796143800000
        ),
        Notice(
            "makeup",
            "teacher",
            NoticeCategory.MAKEUP,
            "ads2024",
            "Compensação de falta",
            "Confira a atividade de reposição e o prazo com seu professor.",
            publishedAt = 1796140200000
        ),
        Notice(
            "campus",
            "cae",
            NoticeCategory.CAMPUS,
            null,
            "Renovação de auxílio estudantil",
            "Consulte os prazos de renovação no portal institucional.",
            publishedAt = 1796136600000
        ),
        Notice(
            "other-course",
            "cae",
            NoticeCategory.ACTIVITY,
            "info2026",
            "Atividade de Informática",
            "Atividade exclusiva da turma de Informática.",
            publishedAt = 1796130000000
        )
    ).map { notice ->
        val author = DemoFixtures.users.first { it.id == notice.authorId }; notice.copy(
        authorName = author.name,
        authorRole = author.role,
        recipients = snapshotRecipients(DemoFixtures.users, notice.targets())
    )
    }
}
