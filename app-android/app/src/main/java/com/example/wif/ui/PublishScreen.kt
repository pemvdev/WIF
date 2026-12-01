package com.example.wif.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.ifsp.salto.wif.domain.model.Notice as PresentationNotice
import br.edu.ifsp.salto.wif.domain.model.NoticeStatus
import br.edu.ifsp.salto.wif.ui.screens.ProfessorHomeScreen
import br.edu.ifsp.salto.wif.ui.screens.PublishNoticeScreen
import com.example.wif.domain.NoticeInput
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.canPublishTo

@Composable
fun PublishScreen(user: User, viewModel: AppViewModel, initialEditingId: String? = null) { ProfessorDashboard(user, viewModel, initialEditingId = initialEditingId) }

@Composable
fun ProfessorDashboard(user: User, viewModel: AppViewModel, onSeeAll: (() -> Unit)? = null, initialEditingId: String? = null) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    var editingId by rememberSaveable(user.id, initialEditingId) { mutableStateOf(initialEditingId) }
    var selectedId by rememberSaveable(user.id) { mutableStateOf<String?>(null) }
    if (user.role == Role.STUDENT) { Page { Text("Alunos não podem publicar avisos.") }; return }
    val authored = data.notices.filter { it.authorId == user.id }
    val classes = data.classes.filter { canPublishTo(user, it.id, data.classes) }
    val editing = authored.firstOrNull { it.id == editingId }
    val selected = authored.firstOrNull { it.id == selectedId && it.publishedAt != null }
    if (selected != null) {
        BackHandler { selectedId = null }
        br.edu.ifsp.salto.wif.ui.screens.NoticeDetailScreen(selected.toPresentation(data, user), user.withClassInfo(data.classes), { selectedId = null }, { id -> viewModel.execute { viewModel.container.noticeReader.markRead(id) } }, { editingId = it.id; selectedId = null }, { id -> viewModel.execute { viewModel.container.noticeReader.openAttachment(id) } })
        return
    }

    BackHandler(editingId != null) { editingId = null }
    fun save(value: PresentationNotice) {
        viewModel.execute(if (value.status == NoticeStatus.RASCUNHO) "Rascunho salvo." else "Aviso publicado localmente. Notificações remotas não são enviadas.") {
            viewModel.container.auth.requireUser()
            val attachment = value.attachmentUri?.let { uri -> if (uri == editing?.attachment?.id) editing.attachment else viewModel.container.pdfStorage.importPdf(uri) }
            viewModel.container.notices.save(NoticeInput(id = value.id, category = value.category.toDomain(), targetClassId = value.targetTurmaId, title = value.title, message = value.message, attachment = attachment, notifyRecipients = value.notifyRecipients, publish = value.status == NoticeStatus.PUBLICADO, subjectName = value.subjectName, eventDateLabel = value.eventDateLabel, eventTimeLabel = value.eventTimeLabel))
            editingId = null
        }
    }
    if (editingId != null) PublishNoticeScreen(user.withClassInfo(data.classes), classes.map { it.toPresentation(data.users) }, editing?.toPresentation(data, user), { editingId = null }, ::save, { id -> viewModel.execute("Comunicado excluído.") { viewModel.container.notices.delete(id); editingId = null } }) else ProfessorHomeScreen(user.withClassInfo(data.classes), authored.map { it.toPresentation(data, user) }, classes.map { it.toPresentation(data.users) }, { editingId = "new" }, { if (onSeeAll != null) onSeeAll() else viewModel.execute("Todos os seus avisos estão listados abaixo.") {} }, { if (it.status == NoticeStatus.RASCUNHO) editingId = it.id else selectedId = it.id }, { editingId = it.id })
}
