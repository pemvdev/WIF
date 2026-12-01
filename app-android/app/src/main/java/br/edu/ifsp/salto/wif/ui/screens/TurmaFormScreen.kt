package br.edu.ifsp.salto.wif.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.ifsp.salto.wif.domain.model.Turma
import br.edu.ifsp.salto.wif.domain.model.TurmaStatus
import br.edu.ifsp.salto.wif.ui.components.WifDropdownField
import br.edu.ifsp.salto.wif.ui.components.WifTopBar
import java.util.Calendar

@Composable
fun TurmaFormScreen(editingTurma: Turma?, allowedCourses: List<String>, onBack: () -> Unit, onSaveTurma: (Turma) -> Unit) {
    var name by rememberSaveable(editingTurma?.id) { mutableStateOf(editingTurma?.name ?: "") }
    var course by rememberSaveable(editingTurma?.id) { mutableStateOf(editingTurma?.course ?: allowedCourses.first()) }
    var semester by rememberSaveable(editingTurma?.id) { mutableStateOf(editingTurma?.semestre ?: "1º semestre") }
    var shift by rememberSaveable(editingTurma?.id) { mutableStateOf(editingTurma?.turno ?: "Noturno") }
    var year by rememberSaveable(editingTurma?.id) { mutableStateOf((editingTurma?.anoIngresso ?: Calendar.getInstance().get(Calendar.YEAR)).toString()) }
    var active by rememberSaveable(editingTurma?.id) { mutableStateOf(editingTurma?.status != TurmaStatus.INATIVA) }
    Column(Modifier.fillMaxSize()) {
        WifTopBar(subtitleTag = "GESTÃO ACADÊMICA", title = if (editingTurma == null) "Nova turma" else "Editar turma", showBack = true, onBackClick = onBack, showBell = false)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            LabeledTextField("Nome da turma *", name, { name = it.take(80) }, "Ex.: ADS 2024")
            if (editingTurma == null && allowedCourses.size > 1) WifDropdownField("Curso *", course, allowedCourses.map { it to it }, { course = it }) else Text("Curso: $course")
            WifDropdownField("Semestre *", semester, (1..12).map { "${it}º semestre" to "${it}º semestre" }, { semester = it })
            WifDropdownField("Turno *", shift, listOf("Matutino", "Vespertino", "Noturno", "Integral").map { it to it }, { shift = it })
            LabeledTextField("Ano de ingresso *", year, { year = it.filter(Char::isDigit).take(4) }, "Ex.: 2026")
            WifDropdownField("Situação *", if (active) "Ativa" else "Inativa", listOf(true to "Ativa", false to "Inativa"), { active = it })
            Text("${editingTurma?.studentCount ?: 0} estudantes vinculados. Os vínculos acadêmicos são preservados.")
            Button(onClick = { onSaveTurma(Turma(editingTurma?.id ?: "", name, course, semester, shift, year.toIntOrNull() ?: 0, if (active) TurmaStatus.ATIVA else TurmaStatus.INATIVA, editingTurma?.studentCount ?: 0)) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Salvar alterações") }
            TextButton(onClick = onBack) { Text("Cancelar") }
        }
    }
}
