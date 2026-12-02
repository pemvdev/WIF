package com.example.wif.ui.turmas

import com.example.wif.ui.components.LabeledTextField

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.wif.domain.model.Turma
import com.example.wif.domain.model.TurmaStatus
import com.example.wif.ui.components.WifDropdownField
import java.util.Calendar
import com.example.wif.ui.components.FeaturePage
import com.example.wif.ui.components.RecordCard
import com.example.wif.ui.components.SectionTitle
import com.example.wif.ui.components.InfoNote

@Composable
fun TurmaFormScreen(
    editingTurma: Turma?,
    allowedCourses: List<String>,
    onBack: () -> Unit,
    onSaveTurma: (Turma) -> Unit
) {
    var name by rememberSaveable(editingTurma?.id) { mutableStateOf(editingTurma?.name ?: "") }
    var course by rememberSaveable(editingTurma?.id) {
        mutableStateOf(
            editingTurma?.course ?: allowedCourses.first()
        )
    }
    var semester by rememberSaveable(editingTurma?.id) {
        mutableStateOf(
            editingTurma?.semestre ?: "1º semestre"
        )
    }
    var shift by rememberSaveable(editingTurma?.id) {
        mutableStateOf(
            editingTurma?.turno ?: "Noturno"
        )
    }
    var year by rememberSaveable(editingTurma?.id) {
        mutableStateOf(
            (editingTurma?.anoIngresso ?: Calendar.getInstance().get(Calendar.YEAR)).toString()
        )
    }
    var state by rememberSaveable(editingTurma?.id) {
        mutableStateOf(
            editingTurma?.status ?: TurmaStatus.ATIVA
        )
    }
    FeaturePage(
        if (editingTurma == null) "Nova turma" else "Editar turma",
        "GESTÃO DE TURMAS",
        onBack
    ) {
        RecordCard {
            SectionTitle("Identificação", subtitle = "Dados básicos da turma.")
            LabeledTextField("Nome da turma *", name, { name = it.take(80) }, "Ex.: ADS 2024")
            if (editingTurma == null && allowedCourses.size > 1) WifDropdownField(
                "Curso *",
                course,
                allowedCourses.map { it to it },
                { course = it }) else Text("Curso: $course")
        }
        RecordCard {
            SectionTitle("Organização da turma")
            WifDropdownField(
                "Semestre *",
                semester,
                (1..12).map { "${it}º semestre" to "${it}º semestre" },
                { semester = it })
            WifDropdownField(
                "Turno *",
                shift,
                listOf("Matutino", "Vespertino", "Noturno", "Integral").map { it to it },
                { shift = it })
            LabeledTextField(
                "Ano de ingresso *",
                year,
                { year = it.filter(Char::isDigit).take(4) },
                "Ex.: 2026"
            )
        }
        RecordCard {
            SectionTitle("Situação da turma")
            WifDropdownField(
                "Situação *",
                state.label,
                TurmaStatus.entries.map { it to it.label },
                { state = it })
            if (state != TurmaStatus.ATIVA) InfoNote(
                if (state == TurmaStatus.CONCLUIDA) "Transfira ou inative os alunos antes de concluir. A conclusão é definitiva." else "Transfira ou inative os alunos antes de inativar a turma.",
                warning = true
            )
        }
        Button(onClick = {
            onSaveTurma(
                Turma(
                    editingTurma?.id ?: "",
                    name,
                    course,
                    semester,
                    shift,
                    year.toIntOrNull() ?: 0,
                    state,
                    editingTurma?.studentCount ?: 0
                )
            )
        }, modifier = Modifier.fillMaxWidth()) { Text("Salvar alterações") }
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
    }
}
