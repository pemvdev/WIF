package com.example.wif.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoticeHub(user: User, viewModel: AppViewModel, initialNoticeId: String? = null, onNotificationHandled: () -> Unit = {}) {
    var published by rememberSaveable(user.id) { mutableStateOf(false) }
    var editingId by rememberSaveable(user.id) { mutableStateOf<String?>(null) }
    LaunchedEffect(initialNoticeId) { if (initialNoticeId != null) published = false }
    Column {
        if (user.role != Role.STUDENT) PrimaryTabRow(selectedTabIndex = if (published) 1 else 0) {
            Tab(selected = !published, onClick = { published = false }, text = { Text("Recebidos") })
            Tab(selected = published, onClick = { editingId = null; published = true }, text = { Text("Meus avisos") })
        }
        Column(Modifier.weight(1f)) { if (published) PublishScreen(user, viewModel, editingId) else NoticeScreen(user, viewModel, onPublish = { id -> editingId = id; published = true }, initialNoticeId = initialNoticeId, onNotificationHandled = onNotificationHandled) }
    }
}

@Composable
fun NoticeScreen(user: User, viewModel: AppViewModel, onPublish: (String?) -> Unit = {}, initialNoticeId: String? = null, onNotificationHandled: () -> Unit = {}) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    var selectedId by rememberSaveable(user.id) { mutableStateOf<String?>(null) }
    LaunchedEffect(initialNoticeId) { if (initialNoticeId != null) { selectedId = initialNoticeId; onNotificationHandled() } }
    val visible = data.notices.filter { canReadNotice(user, it, data.classes) }.sortedByDescending { it.publishedAt }
    val selected = visible.firstOrNull { it.id == selectedId }
    BackHandler(selectedId != null) { selectedId = null }
    if (selectedId != null) {
        if (selected == null) Page { Text("Aviso não encontrado ou acesso não permitido."); TextButton(onClick = { selectedId = null }) { Text("Voltar") } } else NoticeDetailScreen(selected.toPresentation(data, user), user.withClassInfo(data.classes), { selectedId = null }, { id -> viewModel.execute { viewModel.container.noticeReader.markRead(id) } }, { onPublish(it.id) }, { id -> viewModel.execute { viewModel.container.noticeReader.openAttachment(id) } })
    } else NoticesFeedScreen(user.withClassInfo(data.classes), visible.map { it.toPresentation(data, user) }, { selectedId = it.id }, { onPublish(null) })
}
