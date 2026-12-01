package com.example.wif.ui

import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wif.domain.Role
import com.example.wif.domain.SchoolClass
import com.example.wif.domain.User
import com.example.wif.domain.canManageClass
import com.example.wif.domain.canViewClass
import com.example.wif.domain.courses
import java.util.Calendar

@Composable
fun ClassScreen(user: User, viewModel: AppViewModel) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    val editing = data.classes.firstOrNull { it.id == editingId }
    if (editingId != null) {
        ClassForm(user, editing, viewModel) { editingId = null }
        return
    }
    Page {
        Heading(if (user.role == Role.CAE) "Gestão de turmas" else "Minhas turmas", if (user.role == Role.CAE) "Turmas do campus" else courses[user.courseId])
        val visible = data.classes.filter { canViewClass(user, it) }
        Text("${visible.count { it.active }} turmas ativas")
        if (user.role in listOf(Role.CAE, Role.COORDINATOR)) Button(onClick = { editingId = "new" }) { Text("Nova turma") }
        Field("Buscar turma", query) { query = it }
        val filtered = visible.filter { it.name.contains(query.trim(), true) }
        if (filtered.isEmpty()) Text("Nenhuma turma encontrada.")
        filtered.sortedBy { it.name }.forEach { schoolClass ->
            Panel {
                Heading(schoolClass.name, "${schoolClass.semester}º semestre • ${schoolClass.shift}", compact = true)
                Text("${courses[schoolClass.courseId]} • ${if (schoolClass.active) "Ativa" else "Inativa"}")
                Text("${data.users.count { it.role == Role.STUDENT && schoolClass.id in it.classIds && it.active }} estudantes vinculados")
                if (canManageClass(user, schoolClass)) TextButton(onClick = { editingId = schoolClass.id }) { Text("Gerenciar ${schoolClass.name}") }
            }
        }
    }
}

@Composable
private fun ClassForm(user: User, schoolClass: SchoolClass?, viewModel: AppViewModel, onClose: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(schoolClass?.name ?: "") }
    var courseId by rememberSaveable { mutableStateOf(schoolClass?.courseId ?: user.courseId.ifBlank { "ADS" }) }
    var semester by rememberSaveable { mutableStateOf(schoolClass?.semester?.toString() ?: "1") }
    var shift by rememberSaveable { mutableStateOf(schoolClass?.shift ?: "Noturno") }
    var entryYear by rememberSaveable { mutableStateOf(schoolClass?.entryYear?.toString() ?: Calendar.getInstance().get(Calendar.YEAR).toString()) }
    var active by rememberSaveable { mutableStateOf(schoolClass?.active ?: true) }
    var confirm by rememberSaveable { mutableStateOf(false) }
    fun save() {
        viewModel.execute("Turma salva.") {
            viewModel.container.classes.save(SchoolClass(schoolClass?.id ?: "", name, courseId, semester.toIntOrNull() ?: 0, shift, entryYear.toIntOrNull() ?: 0, active))
            onClose()
        }
    }
    BackHandler { onClose() }
    Page {
        Heading(if (schoolClass == null) "Nova turma" else "Editar turma", "Atualize os dados da turma. Os vínculos acadêmicos são preservados.")
        Field("Nome da turma *", name, 80) { name = it }
        if (schoolClass == null && user.role == Role.CAE) SelectField("Curso *", courseId, courses.keys.toList(), { courses[it] ?: it }) { courseId = it } else Text("Curso: ${courses[courseId]}")
        SelectField("Semestre *", semester, (1..12).map { it.toString() }, { "${it}º semestre" }) { semester = it }
        SelectField("Turno *", shift, listOf("Matutino", "Vespertino", "Noturno", "Integral")) { shift = it }
        Field("Ano de ingresso *", entryYear, 4) { entryYear = it.filter(Char::isDigit) }
        SelectField("Situação *", if (active) "Ativa" else "Inativa", listOf("Ativa", "Inativa")) { active = it == "Ativa" }
        Button(onClick = { if (schoolClass?.active == true && !active) confirm = true else save() }) { Text("Salvar turma") }
        TextButton(onClick = onClose) { Text("Cancelar") }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Inativar turma?") }, text = { Text("Os vínculos e registros serão preservados. A turma deixará de receber novos avisos.") }, confirmButton = { TextButton(onClick = { confirm = false; save() }) { Text("Confirmar inativação") } }, dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } })
}
