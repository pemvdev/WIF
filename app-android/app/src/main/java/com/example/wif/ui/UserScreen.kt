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
import br.edu.ifsp.salto.wif.domain.model.UserRole
import br.edu.ifsp.salto.wif.domain.model.UserStatus
import br.edu.ifsp.salto.wif.domain.model.WifUser
import br.edu.ifsp.salto.wif.ui.screens.UserFormScreen
import br.edu.ifsp.salto.wif.ui.screens.UserManagementScreen
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.courses

@Composable
fun UserScreen(actor: User, viewModel: AppViewModel) {
    if (actor.role != Role.CAE) { Page { Text("Acesso restrito à CAE.") }; return }
    val data by viewModel.data.collectAsStateWithLifecycle()
    var editingId by rememberSaveable(actor.id) { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf<Pair<WifUser, String?>?>(null) }
    val editing = data.users.firstOrNull { it.id == editingId }
    fun save(value: WifUser, password: String?) {
        viewModel.execute("Usuário salvo.") {
            val role = when (value.role) { UserRole.ALUNO -> Role.STUDENT; UserRole.PROFESSOR -> Role.TEACHER; UserRole.COORDENADOR -> Role.COORDINATOR; UserRole.CAE -> Role.CAE }
            val courseId = if (role == Role.CAE) "" else courses.entries.firstOrNull { it.value == value.course }?.key.orEmpty()
            viewModel.container.users.save(User(value.id, value.name, value.prontuario, role, courseId, value.classIds, value.status == UserStatus.ATIVO), password)
            editingId = null
        }
    }
    BackHandler(editingId != null) { editingId = null }
    if (editingId == null) UserManagementScreen(actor.withClassInfo(data.classes), data.users.map { it.withClassInfo(data.classes) }, { editingId = "new" }, { editingId = it.id }) else UserFormScreen(editing?.withClassInfo(data.classes), data.classes.map { it.toPresentation(data.users) }, courses.values.toList(), { editingId = null }, { value, password -> if (editing?.active == true && value.status == UserStatus.INATIVO) pending = value to password else save(value, password) })
    if (pending != null) AlertDialog(onDismissRequest = { pending = null }, title = { Text("Inativar usuário?") }, text = { Text("O usuário perderá o acesso. Os vínculos e registros serão preservados.") }, confirmButton = { TextButton(onClick = { val value = pending!!; pending = null; save(value.first, value.second) }) { Text("Confirmar inativação") } }, dismissButton = { TextButton(onClick = { pending = null }) { Text("Cancelar") } })
}
