package com.example.wif.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.ifsp.salto.wif.ui.screens.NoticeDetailScreen
import br.edu.ifsp.salto.wif.ui.screens.NoticesFeedScreen
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.canReadNotice

@Composable
fun NoticeHub(user: User, viewModel: AppViewModel) {
    if (user.role == Role.TEACHER) PublishScreen(user, viewModel) else NoticeScreen(user, viewModel)
}

@Composable
fun NoticeScreen(user: User, viewModel: AppViewModel, onPublish: (String?) -> Unit = {}) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    var selectedId by rememberSaveable(user.id) { mutableStateOf<String?>(null) }
    val visible = data.notices.filter { canReadNotice(user, it, data.classes) }.sortedByDescending { it.publishedAt }
    val selected = visible.firstOrNull { it.id == selectedId }
    BackHandler(selectedId != null) { selectedId = null }
    if (selectedId != null) {
        if (selected == null) Page { Text("Aviso não encontrado ou acesso não permitido."); TextButton(onClick = { selectedId = null }) { Text("Voltar") } } else NoticeDetailScreen(selected.toPresentation(data, user), user.withClassInfo(data.classes), { selectedId = null }, { id -> viewModel.execute { viewModel.container.noticeReader.markRead(id) } }, { onPublish(it.id) }, { id -> viewModel.execute { viewModel.container.noticeReader.openAttachment(id) } })
    } else NoticesFeedScreen(user.withClassInfo(data.classes), visible.map { it.toPresentation(data, user) }, { selectedId = it.id }, { onPublish(null) })
}
