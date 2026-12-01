package com.example.wif.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.courses

@Composable
fun UserScreen(actor: User, viewModel: AppViewModel) {
    if (actor.role != Role.CAE) { Page { Text("Acesso restrito à CAE.") }; return }
    val data by viewModel.data.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("Todos") }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    if (editingId != null) {
        UserForm(data.users.firstOrNull { it.id == editingId }, viewModel) { editingId = null }
        return
    }
    Page {
        Heading("Gestão de usuários", "Acesso restrito à CAE. Gerencie permissões conforme sua atribuição.")
        Text("${data.users.count { it.active }} usuários ativos • ${Role.entries.size} perfis de acesso")
        Button(onClick = { editingId = "new" }) { Text("Cadastrar usuário") }
        Field("Nome ou prontuário", query) { query = it }
        SelectField("Perfil", filter, listOf("Todos", "Alunos", "Servidores")) { filter = it }
        val filtered = data.users.filter { user -> (user.name.contains(query.trim(), true) || user.registration.contains(query.trim(), true)) && (filter == "Todos" || (filter == "Alunos" && user.role == Role.STUDENT) || (filter == "Servidores" && user.role != Role.STUDENT)) }
        if (filtered.isEmpty()) Text("Nenhum usuário encontrado.")
        filtered.sortedBy { it.name }.forEach { user ->
            Panel {
                Heading(user.name, "${user.registration} • ${user.role.label}", compact = true)
                Text(if (user.active) "Ativo" else "Inativo")
                TextButton(onClick = { editingId = user.id }) { Text("Editar ${user.name}") }
            }
        }
    }
}

@Composable
private fun UserForm(user: User?, viewModel: AppViewModel, onClose: () -> Unit) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    var name by rememberSaveable { mutableStateOf(user?.name ?: "") }
    var registration by rememberSaveable { mutableStateOf(user?.registration ?: "") }
    var roleName by rememberSaveable { mutableStateOf(user?.role?.name ?: Role.STUDENT.name) }
    val role = Role.valueOf(roleName)
    var courseId by rememberSaveable { mutableStateOf(user?.courseId?.ifBlank { "ADS" } ?: "ADS") }
    var classIds by rememberSaveable { mutableStateOf(user?.classIds?.toList() ?: emptyList()) }
    var active by rememberSaveable { mutableStateOf(user?.active ?: true) }
    var confirm by rememberSaveable { mutableStateOf(false) }
    fun save() {
        viewModel.execute("Usuário salvo.") {
            val selectedClasses = if (role in listOf(Role.STUDENT, Role.TEACHER)) classIds.toSet() else emptySet()
            viewModel.container.users.save(User(user?.id ?: "", name, registration, role, if (role == Role.CAE) "" else courseId, selectedClasses, active))
            onClose()
        }
    }
    BackHandler { onClose() }
    Page {
        Heading(if (user == null) "Cadastrar usuário" else "Editar usuário", "Cadastro fictício. Não cria uma conta no SUAP nem define senhas.")
        Field("Nome completo *", name, 100) { name = it }
        Field("Prontuário *", registration, 12) { registration = it }
        SelectField("Perfil de acesso *", roleName, Role.entries.map { it.name }, { Role.valueOf(it).label }) { roleName = it; classIds = emptyList() }
        if (role != Role.CAE) SelectField("Curso *", courseId, courses.keys.toList(), { courses[it] ?: it }) { courseId = it; classIds = emptyList() }
        if (role in listOf(Role.STUDENT, Role.TEACHER)) {
            Text("Turmas vinculadas")
            data.classes.filter { it.courseId == courseId && (it.active || it.id in classIds) }.forEach { schoolClass ->
                Row {
                    Checkbox(checked = schoolClass.id in classIds, onCheckedChange = { checked -> classIds = if (checked) classIds + schoolClass.id else classIds - schoolClass.id })
                    TextButton(onClick = { classIds = if (schoolClass.id in classIds) classIds - schoolClass.id else classIds + schoolClass.id }) { Text(schoolClass.name) }
                }
            }
        }
        SelectField("Situação *", if (active) "Ativo" else "Inativo", listOf("Ativo", "Inativo")) { active = it == "Ativo" }
        Button(onClick = { if (user?.active == true && !active) confirm = true else save() }) { Text("Salvar usuário") }
        TextButton(onClick = onClose) { Text("Cancelar") }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Inativar usuário?") }, text = { Text("O usuário perderá o acesso. Os registros e vínculos serão preservados.") }, confirmButton = { TextButton(onClick = { confirm = false; save() }) { Text("Confirmar inativação") } }, dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } })
}
