package com.example.wif.domain

import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable

const val MAX_PDF_BYTES = 10L * 1024 * 1024

@Serializable
enum class NoticeCategory(val label: String) { CLASS_CHANGE("Alteração de aula"), MAKEUP("Reposição"), ACTIVITY("Atividade"), CAMPUS("Campus"), ACADEMIC("Acadêmico") }

@Serializable
data class PdfAttachment(val id: String, val name: String, val size: Long)

@Serializable
data class Notice(val id: String, val authorId: String, val category: NoticeCategory, val targetClassId: String?, val title: String, val message: String, val attachment: PdfAttachment? = null, val notifyRecipients: Boolean = true, val publishedAt: Long? = null, val readBy: Set<String> = emptySet(), val subjectName: String? = null, val eventDateLabel: String? = null, val eventTimeLabel: String? = null)

data class NoticeInput(val id: String = "", val category: NoticeCategory, val targetClassId: String?, val title: String, val message: String, val attachment: PdfAttachment? = null, val notifyRecipients: Boolean = true, val publish: Boolean, val subjectName: String? = null, val eventDateLabel: String? = null, val eventTimeLabel: String? = null)

interface PdfStorage {
    suspend fun importPdf(contentUri: String): PdfAttachment
    suspend fun isValid(attachment: PdfAttachment): Boolean
    fun open(attachment: PdfAttachment)
}

fun canPublishTo(user: User, targetClassId: String?, classes: List<SchoolClass>): Boolean {
    if (user.role == Role.STUDENT) return false
    if (targetClassId == null) return user.role == Role.CAE
    val schoolClass = classes.firstOrNull { it.id == targetClassId && it.active } ?: return false
    return canViewClass(user, schoolClass)
}

interface NoticeRepository {
    suspend fun save(input: NoticeInput)
    suspend fun delete(id: String)
    suspend fun authored(): List<Notice>
}

class DemoNoticeRepository(private val store: DemoStore, private val auth: AuthRepository, private val pdfStorage: PdfStorage, private val now: () -> Long = System::currentTimeMillis) : NoticeRepository {
    override suspend fun delete(id: String) {
        val session = auth.requireUser()
        store.update { data ->
            val actor = data.users.firstOrNull { it.id == session.id && it.active }
            val notice = data.notices.firstOrNull { it.id == id }
            ensure(auth.session.value == session.id && actor != null && actor.role != Role.STUDENT && notice != null && notice.authorId == actor.id, "Você só pode excluir seus próprios avisos com uma sessão ativa.")
            data.copy(notices = data.notices.filterNot { it.id == id })
        }
    }

    override suspend fun authored(): List<Notice> {
        val user = auth.requireUser()
        ensure(user.role != Role.STUDENT, "Alunos não podem publicar avisos.")
        return store.data.first().notices.filter { it.authorId == user.id }
    }

    override suspend fun save(input: NoticeInput) {
        val session = auth.requireUser()
        val title = input.title.trim()
        val message = input.message.trim()
        ensure(title.length in 3..120 && title.none { it.isISOControl() }, "O título deve ter entre 3 e 120 caracteres.")
        ensure(message.length <= 5000 && message.none { it.isISOControl() && it != '\n' && it != '\t' }, "A mensagem deve ter até 5.000 caracteres válidos.")
        ensure(!input.publish || message.isNotBlank(), "Escreva a mensagem antes de publicar.")
        listOf(input.subjectName to 120, input.eventDateLabel to 80, input.eventTimeLabel to 80).forEach { (value, limit) -> ensure(value == null || (value.length <= limit && value.none { it.isISOControl() }), "Verifique o tamanho e o formato dos dados complementares do aviso.") }
        input.attachment?.let { ensure(it.size in 1..MAX_PDF_BYTES && pdfStorage.isValid(it), "Selecione um PDF válido de até 10 MB.") }
        store.update { data ->
            ensure(auth.session.value == session.id, "Sua sessão terminou. Entre novamente.")
            val user = data.users.firstOrNull { it.id == session.id && it.active }
            ensure(user != null && canPublishTo(user, input.targetClassId, data.classes), "Você não pode publicar para estes destinatários.")
            val existing = data.notices.firstOrNull { it.id == input.id }
            if (input.id.isNotBlank()) ensure(existing != null, "Aviso não encontrado.")
            if (existing != null) {
                ensure(existing.authorId == user!!.id, "Você só pode editar seus próprios avisos.")
                ensure(existing.publishedAt == null || input.publish, "Um aviso publicado não pode voltar a ser rascunho.")
            }
            val saved = Notice(existing?.id ?: UUID.randomUUID().toString(), user!!.id, input.category, input.targetClassId, title, message, input.attachment, input.notifyRecipients, if (input.publish) now() else null, subjectName = input.subjectName?.trim()?.ifBlank { null }, eventDateLabel = input.eventDateLabel?.trim()?.ifBlank { null }, eventTimeLabel = input.eventTimeLabel?.trim()?.ifBlank { null })
            data.copy(notices = data.notices.filterNot { it.id == saved.id } + saved)
        }
    }
}

object NoticeFixtures {
    val notices = listOf( Notice("class-change", "teacher", NoticeCategory.CLASS_CHANGE, "ads2024", "Aula de Banco de Dados transferida", "Olá, turma!\n\nA aula será realizada no Laboratório 3, no bloco B. O horário permanece às 19h. Tragam seus materiais.", publishedAt = 1796143800000), Notice("makeup", "teacher", NoticeCategory.MAKEUP, "ads2024", "Compensação de falta", "Confira a atividade de reposição e o prazo com seu professor.", publishedAt = 1796140200000), Notice("campus", "cae", NoticeCategory.CAMPUS, null, "Renovação de auxílio estudantil", "Consulte os prazos de renovação no portal institucional.", publishedAt = 1796136600000), Notice("other-course", "cae", NoticeCategory.ACTIVITY, "info2026", "Atividade de Informática", "Atividade exclusiva da turma de Informática.", publishedAt = 1796130000000) )
}
