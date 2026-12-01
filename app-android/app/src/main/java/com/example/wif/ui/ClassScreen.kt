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
import br.edu.ifsp.salto.wif.domain.model.Turma
import br.edu.ifsp.salto.wif.domain.model.TurmaStatus
import br.edu.ifsp.salto.wif.ui.screens.TurmaFormScreen
import br.edu.ifsp.salto.wif.ui.screens.TurmasListScreen
import com.example.wif.domain.Role
import com.example.wif.domain.SchoolClass
import com.example.wif.domain.User
import com.example.wif.domain.canViewClass
import com.example.wif.domain.courses

@Composable
fun ClassScreen(user: User, viewModel: AppViewModel) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    var editingId by rememberSaveable(user.id) { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf<Turma?>(null) }
    val editing = data.classes.firstOrNull { it.id == editingId }
    fun save(value: Turma) {
        viewModel.execute("Turma salva.") {
            val courseId = courses.entries.firstOrNull { it.value == value.course }?.key.orEmpty()
            viewModel.container.classes.save(SchoolClass(value.id, value.name, courseId, value.semestre.substringBefore('º').toIntOrNull() ?: 0, value.turno, value.anoIngresso, value.status == TurmaStatus.ATIVA))
            editingId = null
        }
    }
    BackHandler(editingId != null) { editingId = null }
    if (editingId == null) TurmasListScreen(user.withClassInfo(data.classes), data.classes.filter { canViewClass(user, it) }.map { it.toPresentation(data.users) }, { editingId = "new" }, { editingId = it.id }) else {
        val options = if (user.role == Role.CAE) courses.values.toList() else listOf(courses[user.courseId].orEmpty())
        TurmaFormScreen(editing?.toPresentation(data.users), options, { editingId = null }, { value -> if (editing?.active == true && value.status != TurmaStatus.ATIVA) pending = value else save(value) })
    }
    if (pending != null) AlertDialog(onDismissRequest = { pending = null }, title = { Text("Inativar turma?") }, text = { Text("Os registros e vínculos serão preservados.") }, confirmButton = { TextButton(onClick = { val value = pending!!; pending = null; save(value) }) { Text("Confirmar inativação") } }, dismissButton = { TextButton(onClick = { pending = null }) { Text("Cancelar") } })
}
