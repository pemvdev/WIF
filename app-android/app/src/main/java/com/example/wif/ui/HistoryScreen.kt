package com.example.wif.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.ifsp.salto.wif.domain.model.DisciplineGrade
import br.edu.ifsp.salto.wif.domain.model.DisciplineStatus
import br.edu.ifsp.salto.wif.ui.components.WifDropdownField
import br.edu.ifsp.salto.wif.ui.screens.AcademicHistoryScreen
import com.example.wif.domain.AcademicStatus
import com.example.wif.domain.DomainException
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.canConsultStudent
import com.example.wif.domain.canReadHistory
import com.example.wif.domain.courses

@Composable
fun HistoryScreen(user: User, viewModel: AppViewModel) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    val candidates = data.users.filter { canConsultStudent(user, it) }.sortedBy { it.name }
    var selected by rememberSaveable(user.id) { mutableStateOf(if (user.role == Role.STUDENT) user.id else candidates.firstOrNull()?.id.orEmpty()) }
    val student = candidates.firstOrNull { it.id == selected }
    val history = if (student == null) null else data.histories.firstOrNull { it.studentId == selected && canReadHistory(user, it) }
    Column {
        if (user.role != Role.STUDENT && candidates.isNotEmpty()) WifDropdownField("Estudante", student?.let { "${it.name} • ${it.registration}" } ?: "Selecione", candidates.map { it.id to "${it.name} • ${it.registration}" }, { selected = it }, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
        if (history == null || student == null) Page { Heading("Histórico acadêmico"); Text("Não há histórico disponível para este estudante no seu escopo de acesso.") } else Column(Modifier.weight(1f)) {
            val grades = history.results.mapIndexed { index, subject -> DisciplineGrade("${student.id}:$index", student.registration, subject.period, subject.subject, "Demonstração", subject.grade, subject.attendance, when (subject.status) { AcademicStatus.APPROVED -> DisciplineStatus.APROVADO; AcademicStatus.FAILED -> DisciplineStatus.REPROVADO; AcademicStatus.IN_PROGRESS -> DisciplineStatus.EM_CURSO }) }
            AcademicHistoryScreen(student.withClassInfo(data.classes).copy(course = courses[history.courseId] ?: history.courseId, ingressoAno = history.entryYear, turno = history.shift), grades, { viewModel.execute { throw DomainException("Integração SUAP pendente. Os dados exibidos são fictícios e locais.") } })
        }
    }
}
