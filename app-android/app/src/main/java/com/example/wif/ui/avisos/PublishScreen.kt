package com.example.wif.ui.avisos

import com.example.wif.ui.turmas.toPresentation
import com.example.wif.ui.AppViewModel
import com.example.wif.ui.components.Page
import com.example.wif.ui.turmas.withClassInfo

import androidx.activity.compose.BackHandler
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wif.domain.model.Notice as PresentationNotice
import com.example.wif.domain.model.NoticeStatus
import com.example.wif.domain.avisos.NoticeInput
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.avisos.canPublishTo

@Composable
fun PublishScreen(user: User, viewModel: AppViewModel) {
    ProfessorDashboard(user, viewModel)
}

@Composable
fun ProfessorDashboard(user: User, viewModel: AppViewModel, onSeeAll: (() -> Unit)? = null) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    var editingId by rememberSaveable(user.id) { mutableStateOf<String?>(null) }
    if (user.role != Role.TEACHER) {
        Page { Text("A publicação de avisos é restrita aos professores.") }; return
    }
    val authored = data.notices.filter { it.authorId == user.id && it.cancelledAt == null }
    val classes = data.classes.filter { canPublishTo(user, it.id, data.classes) }
    val editing = authored.firstOrNull { it.id == editingId }
    BackHandler(editingId != null) { editingId = null }
    fun save(value: PresentationNotice) {
        viewModel.execute(if (value.status == NoticeStatus.RASCUNHO) "Rascunho salvo." else "Aviso publicado localmente. Notificações remotas não são enviadas.") {
            viewModel.container.saveNoticeForm(value)
            editingId = null
        }
    }
    if (editingId != null) PublishNoticeScreen(
        user.withClassInfo(data.classes),
        classes.map { it.toPresentation(data.users) },
        editing?.toPresentation(data, user),
        { editingId = null },
        ::save,
        { id, reason ->
            viewModel.execute("Comunicado cancelado. O histórico foi preservado.") {
                viewModel.container.notices.delete(
                    id,
                    reason
                ); editingId = null
            }
        },
        relatedNotices = authored.map { it.toPresentation(data, user) }) else ProfessorHomeScreen(
        user.withClassInfo(data.classes),
        authored.map { it.toPresentation(data, user) },
        classes.map { it.toPresentation(data.users) },
        { editingId = "new" },
        { if (onSeeAll != null) onSeeAll() else viewModel.execute("Todos os seus avisos estão listados abaixo.") {} },
        { editingId = it.id },
        { editingId = it.id })
}
