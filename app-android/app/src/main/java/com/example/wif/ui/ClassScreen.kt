package com.example.wif.ui

import androidx.activity.compose.BackHandler
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.ifsp.salto.wif.domain.model.TurmaStatus
import br.edu.ifsp.salto.wif.ui.screens.TurmaFormScreen
import br.edu.ifsp.salto.wif.ui.screens.TurmasListScreen
import com.example.wif.domain.ClassState
import com.example.wif.domain.Role
import com.example.wif.domain.SchoolClass
import com.example.wif.domain.User
import com.example.wif.domain.canViewClass
import com.example.wif.domain.courses

@Composable
fun ClassScreen(user: User, viewModel: AppViewModel, onTeacherSelected: ((String, String) -> Unit)? = null) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    var selectedId by rememberSaveable(user.id) { mutableStateOf<String?>(null) }
    var editingId by rememberSaveable(user.id) { mutableStateOf<String?>(null) }
    var memberId by rememberSaveable(user.id) { mutableStateOf<String?>(null) }
    val schoolClass = data.classes.firstOrNull { it.id == selectedId && canViewClass(user, it) }
    val editing = data.classes.firstOrNull { it.id == editingId }
    BackHandler(selectedId != null || editingId != null || memberId != null) { if (memberId != null) memberId = null else if (editingId != null) editingId = null else selectedId = null }
    if (editingId != null && user.role == Role.CAE) {
        TurmaFormScreen(editing?.toPresentation(data.users), courses.values.toList(), { editingId = null }) { value ->
            viewModel.execute("Turma salva.") {
                val courseId = courses.entries.first { it.value == value.course }.key
                val state = when (value.status) { TurmaStatus.ATIVA -> ClassState.ACTIVE; TurmaStatus.INATIVA -> ClassState.INACTIVE; TurmaStatus.CONCLUIDA -> ClassState.COMPLETED }
                viewModel.container.classes.save(SchoolClass(value.id, value.name, courseId, value.semestre.substringBefore('º').toIntOrNull() ?: 0, value.turno, value.anoIngresso, state == ClassState.ACTIVE, state))
                editingId = null
            }
        }
    } else if (schoolClass != null) Page {
        TextButton(onClick = { if (memberId != null) memberId = null else selectedId = null }) { Text("Voltar") }
        Heading(schoolClass.name, "${courses[schoolClass.courseId]} • ${schoolClass.state.label}")
        val members = data.users.filter { schoolClass.id in it.classIds }
        val member = data.users.firstOrNull { it.id == memberId }
        if (member != null) RecordCard { Heading(member.name, member.role.label); Text(member.registration); Text(member.courseIds.mapNotNull { courses[it] }.joinToString(" • ")) } else {
            if (user.role == Role.CAE && schoolClass.state != ClassState.COMPLETED) Button(onClick = { editingId = schoolClass.id }) { Text("Editar turma") }
            Heading("Professores")
            if (members.none { it.role == Role.TEACHER }) Text("Nenhum professor vinculado.")
            members.filter { it.role == Role.TEACHER }.forEach { teacher -> RecordCard {
                Text(teacher.name)
                Text(if (teacher.active) "Ativo" else "Inativo")
                TextButton(onClick = { if (onTeacherSelected != null && (user.role != Role.TEACHER || teacher.id == user.id)) onTeacherSelected(teacher.id, schoolClass.id) else memberId = teacher.id }) { Text("Ver professor") }
            } }
            Heading("Alunos")
            if (members.none { it.role == Role.STUDENT }) Text("Nenhum aluno vinculado.")
            members.filter { it.role == Role.STUDENT }.forEach { student -> RecordCard { Text(student.name); Text(student.registration); Text(if (student.active) "Ativo" else "Inativo") } }
            if (user.role == Role.CAE || user.role == Role.COORDINATOR) {
                val former = data.membershipChanges.filter { schoolClass.id in it.before?.classIds.orEmpty() && schoolClass.id !in it.after.classIds }.map { it.userId }.distinct()
                if (former.isNotEmpty()) { Heading("Vínculos anteriores"); former.forEach { id -> val formerUser = data.users.firstOrNull { it.id == id }; if (formerUser != null && data.membershipChanges.any { it.userId == id && it.before?.role == Role.TEACHER }) TextButton(onClick = { if (onTeacherSelected != null) onTeacherSelected(id, schoolClass.id) else memberId = id }) { Text("Ver professor: ${formerUser.name}") } else Text(formerUser?.name ?: "Usuário arquivado") } }
            }
        }
    } else TurmasListScreen(user.withClassInfo(data.classes), data.classes.filter { canViewClass(user, it) }.map { it.toPresentation(data.users) }, { editingId = "new" }, { selectedId = it.id })
}
