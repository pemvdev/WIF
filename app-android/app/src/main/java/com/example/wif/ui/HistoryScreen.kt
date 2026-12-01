package com.example.wif.ui

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.canConsultStudent
import com.example.wif.domain.canReadHistory
import com.example.wif.domain.courses
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(user: User, viewModel: AppViewModel) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    val candidates = data.users.filter { canConsultStudent(user, it) }.sortedBy { it.name }
    var selected by rememberSaveable(user.id) { mutableStateOf(if (user.role == Role.STUDENT) user.id else candidates.firstOrNull()?.id.orEmpty()) }
    val student = candidates.firstOrNull { it.id == selected }
    val history = if (student == null) null else data.histories.firstOrNull { it.studentId == selected && canReadHistory(user, it) }
    var complete by rememberSaveable(selected) { mutableStateOf(false) }
    var period by rememberSaveable(selected) { mutableStateOf(history?.results?.map { it.period }?.maxOrNull().orEmpty()) }
    Page {
        Heading(if (user.role == Role.STUDENT) "Meu histórico" else "Histórico acadêmico", "Consulta de dados fictícios • Não conectado ao SUAP")
        if (user.role != Role.STUDENT && candidates.isNotEmpty()) SelectField("Estudante", selected, candidates.map { it.id }, { id -> candidates.firstOrNull { it.id == id }?.let { "${it.name} • ${it.registration}" } ?: "Selecione" }) { selected = it }
        if (history == null || student == null) Text("Não há histórico disponível para este estudante no seu escopo de acesso.") else {
            Panel {
                Heading(courses[history.courseId] ?: history.courseId, "${student.name} • ${student.registration}", compact = true)
                Text("Ingresso em ${history.entryYear} • ${history.shift}")
                val grades = history.results.mapNotNull { it.grade }
                val average = if (grades.isEmpty()) "—" else String.format(Locale.forLanguageTag("pt-BR"), "%.1f", grades.average())
                val attendance = if (history.results.isEmpty()) "—" else String.format(Locale.forLanguageTag("pt-BR"), "%.0f%%", history.results.map { it.attendance }.average())
                Text("Média geral: $average • Frequência: $attendance")
                Text("Médias simples; consulte os indicadores oficiais no SUAP.", style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
            }
            val periods = history.results.map { it.period }.distinct().sortedDescending()
            if (!complete && periods.isNotEmpty()) SelectField("Período", period, periods) { period = it }
            val results = history.results.filter { complete || it.period == period }
            if (results.isEmpty()) Text("Nenhuma disciplina disponível neste período.")
            results.groupBy { it.period }.toSortedMap(reverseOrder()).forEach { (term, subjects) ->
                Text(term)
                subjects.forEach { subject ->
                    Panel {
                        Heading(subject.subject, subject.status.label, compact = true)
                        val grade = subject.grade?.let { String.format(Locale.forLanguageTag("pt-BR"), "%.1f", it) } ?: "Não disponível"
                        Text("Nota: $grade • Frequência: ${subject.attendance}%")
                    }
                }
            }
            Button(onClick = { complete = !complete }) { Text(if (complete) "Consultar por período" else "Consultar histórico completo") }
            Text("Dados fictícios de referência • ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("pt-BR")).format(Date(history.updatedAt))}")
            Text("Notas e frequência são apenas consultadas. A fonte oficial será o SUAP após homologação.")
        }
    }
}
