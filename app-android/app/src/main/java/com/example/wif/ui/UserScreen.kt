package com.example.wif.ui

import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.ifsp.salto.wif.ui.screens.UserManagementScreen
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.courses
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UserScreen(actor: User, viewModel: AppViewModel) {
    if (actor.role != Role.CAE) { Page { Text("Acesso restrito à CAE.") }; return }
    val data by viewModel.data.collectAsStateWithLifecycle()
    var editingId by rememberSaveable(actor.id) { mutableStateOf<String?>(null) }
    var showLinks by rememberSaveable { mutableStateOf(false) }
    var pending by remember { mutableStateOf<Pair<User, String?>?>(null) }
    val editing = data.users.firstOrNull { it.id == editingId }
    fun save(value: User, password: String?) { viewModel.execute("Usuário salvo.") { viewModel.container.users.save(value, password); editingId = null } }
    BackHandler(editingId != null || showLinks) { if (showLinks) showLinks = false else editingId = null }
    if (showLinks && editing != null) Page {
        TextButton(onClick = { showLinks = false }) { Text("Voltar") }
        Heading("Histórico de vínculos", editing.name)
        val changes = data.membershipChanges.filter { it.userId == editing.id }.sortedByDescending { it.changedAt }
        if (changes.isEmpty()) Text("Nenhuma alteração de vínculo registrada.")
        changes.forEach { change -> RecordCard {
            Text(SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("pt-BR")).format(Date(change.changedAt)))
            Text(change.reason)
            fun labels(ids: Set<String>) = ids.map { id -> data.classes.firstOrNull { it.id == id }?.name ?: id }.joinToString().ifBlank { "Sem turma" }
            Text("Antes: ${change.before?.let { labels(it.classIds) } ?: "Sem cadastro"}")
            Text("Depois: ${labels(change.after.classIds)} • ${if (change.after.active) "Ativo" else "Inativo"}")
            Text("Cursos: ${change.after.courseIds.mapNotNull { courses[it] }.joinToString()}")
            Text("Responsável: ${data.users.firstOrNull { it.id == change.actorId }?.name ?: change.actorId}")
        } }
    } else if (editingId != null) androidx.compose.foundation.layout.Column {
        if (editing != null) TextButton(onClick = { showLinks = true }) { Text("Histórico de vínculos") }
        UserEditor(editing, data.classes, { editingId = null }, passwordEnabled = true) { value, password -> if (editing?.active == true && !value.active) pending = value to password else save(value, password) }
    } else UserManagementScreen(actor.withClassInfo(data.classes), data.users.map { it.withClassInfo(data.classes) }, { editingId = "new" }, { editingId = it.id })
    if (pending != null) AlertDialog(onDismissRequest = { pending = null }, title = { Text("Inativar usuário?") }, text = { Text("O acesso será bloqueado e os vínculos anteriores serão preservados.") }, confirmButton = { TextButton(onClick = { val value = pending!!; pending = null; save(value.first, value.second) }) { Text("Confirmar inativação") } }, dismissButton = { TextButton(onClick = { pending = null }) { Text("Cancelar") } })
}
