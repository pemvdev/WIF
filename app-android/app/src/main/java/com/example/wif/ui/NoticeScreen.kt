package com.example.wif.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.canReadNotice
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NoticeHub(user: User, viewModel: AppViewModel) {
    var published by rememberSaveable(user.id) { mutableStateOf(false) }
    Column {
        if (user.role != Role.STUDENT) Row {
            TextButton(onClick = { published = false }) { Text(if (!published) "• Recebidos" else "Recebidos") }
            TextButton(onClick = { published = true }) { Text(if (published) "• Meus avisos" else "Meus avisos") }
        }
        Column(Modifier.weight(1f)) { if (published) PublishScreen(user, viewModel) else NoticeScreen(user, viewModel) }
    }
}

@Composable
fun NoticeScreen(user: User, viewModel: AppViewModel) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("Todos") }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val visible = data.notices.filter { canReadNotice(user, it, data.classes) }.sortedByDescending { it.publishedAt }
    if (selectedId != null) {
        val notice = visible.firstOrNull { it.id == selectedId }
        BackHandler { selectedId = null }
        Page {
            TextButton(onClick = { selectedId = null }) { Text("Voltar aos avisos") }
            if (notice == null) Text("Aviso não encontrado ou acesso não permitido.") else {
                Heading("Aviso", notice.category.label)
                Panel {
                    Heading(notice.title, compact = true)
                    val author = data.users.firstOrNull { it.id == notice.authorId }
                    Text("${author?.name ?: "Autor indisponível"} • ${author?.role?.label.orEmpty()}")
                    Text(SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("pt-BR")).format(Date(notice.publishedAt!!)))
                    Text(notice.message)
                    Text("Visível para: ${notice.targetClassId?.let { id -> data.classes.firstOrNull { it.id == id }?.name } ?: "Campus"}")
                    notice.attachment?.let { attachment -> TextButton(onClick = { viewModel.execute { viewModel.container.noticeReader.openAttachment(notice.id) } }) { Text("Abrir PDF: ${attachment.name}") } }
                }
                Button(onClick = { viewModel.execute { viewModel.container.noticeReader.markRead(notice.id) } }, enabled = user.id !in notice.readBy) { Text(if (user.id in notice.readBy) "Lido" else "Marcar como lido") }
                Text("Comunicado de demonstração • Sem sincronização web")
            }
        }
        return
    }
    Page {
        Heading("Últimos avisos", "Olá, ${user.name.substringBefore(' ')}")
        Field("Buscar nos avisos", query) { query = it }
        SelectField("Exibir", filter, listOf("Todos", "Minha turma", "Campus")) { filter = it }
        val filtered = visible.filter { notice -> (notice.title.contains(query.trim(), true) || notice.message.contains(query.trim(), true)) && (filter == "Todos" || (filter == "Campus" && notice.targetClassId == null) || (filter == "Minha turma" && notice.targetClassId != null)) }
        Text("${filtered.count { user.id !in it.readBy }} não lidos")
        if (filtered.isEmpty()) Text("Nenhum aviso encontrado.")
        filtered.forEach { notice ->
            Panel {
                Text("${notice.category.label} • ${if (user.id in notice.readBy) "Lido" else "Não lido"}")
                Heading(notice.title, compact = true)
                Text(notice.message.take(140))
                Text(notice.targetClassId?.let { id -> data.classes.firstOrNull { it.id == id }?.name } ?: "Campus")
                TextButton(onClick = { selectedId = notice.id }) { Text("Ler aviso: ${notice.title}") }
            }
        }
    }
}
