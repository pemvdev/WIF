package com.example.wif.ui.turmas

import com.example.wif.ui.AppViewModel
import com.example.wif.ui.components.FeaturePage
import com.example.wif.ui.components.IconTile
import com.example.wif.ui.components.PersonCard
import com.example.wif.ui.components.QuietState
import com.example.wif.ui.components.RecordCard
import com.example.wif.ui.components.SectionTitle

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.wif.ui.components.KpiStatCard
import com.example.wif.ui.components.StatusPill
import com.example.wif.ui.components.WifIcons
import com.example.wif.ui.theme.WifColors
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wif.domain.model.TurmaStatus
import com.example.wif.domain.turmas.ClassState
import com.example.wif.domain.Role
import com.example.wif.domain.turmas.SchoolClass
import com.example.wif.domain.User
import com.example.wif.domain.turmas.canViewClass
import com.example.wif.domain.turmas.courses

@Composable
fun ClassScreen(
    user: User,
    viewModel: AppViewModel,
    onTeacherSelected: ((String, String) -> Unit)? = null
) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    var selectedId by rememberSaveable(user.id) { mutableStateOf<String?>(null) }
    var editingId by rememberSaveable(user.id) { mutableStateOf<String?>(null) }
    var memberId by rememberSaveable(user.id) { mutableStateOf<String?>(null) }
    val schoolClass = data.classes.firstOrNull { it.id == selectedId && canViewClass(user, it) }
    val editing = data.classes.firstOrNull { it.id == editingId }
    BackHandler(selectedId != null || editingId != null || memberId != null) {
        if (memberId != null) memberId = null else if (editingId != null) editingId =
            null else selectedId = null
    }
    if (editingId != null && user.role == Role.CAE) {
        TurmaFormScreen(
            editing?.toPresentation(data.users),
            courses.values.toList(),
            { editingId = null }) { value ->
            viewModel.execute("Turma salva.") {
                val courseId = courses.entries.first { it.value == value.course }.key
                val state = when (value.status) {
                    TurmaStatus.ATIVA -> ClassState.ACTIVE; TurmaStatus.INATIVA -> ClassState.INACTIVE; TurmaStatus.CONCLUIDA -> ClassState.COMPLETED
                }
                viewModel.container.classes.save(
                    SchoolClass(
                        value.id,
                        value.name,
                        courseId,
                        value.semestre.substringBefore('º').toIntOrNull() ?: 0,
                        value.turno,
                        value.anoIngresso,
                        state == ClassState.ACTIVE,
                        state
                    )
                )
                editingId = null
            }
        }
    } else if (schoolClass != null) FeaturePage(
        "Detalhes da turma",
        "TURMAS",
        { if (memberId != null) memberId = null else selectedId = null }) {
        val members = data.users.filter { schoolClass.id in it.classIds }
        val teachers = members.filter { it.role == Role.TEACHER }
        val students = members.filter { it.role == Role.STUDENT }
        val member = data.users.firstOrNull { it.id == memberId }
        if (member != null) {
            PersonCard(member.name, member.registration, member.active)
            RecordCard {
                SectionTitle("Vínculos atuais"); Text(member.role.label); Text(member.courseIds.mapNotNull { courses[it] }
                .joinToString(" • "), color = WifColors.TextSecondary)
            }
        } else {
            RecordCard {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconTile(WifIcons.School)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(schoolClass.name, style = MaterialTheme.typography.headlineMedium)
                        Text(
                            courses[schoolClass.courseId].orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = WifColors.TextSecondary
                        )
                    }
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${schoolClass.shift} • Ingresso ${schoolClass.entryYear}",
                        style = MaterialTheme.typography.labelMedium,
                        color = WifColors.TextSecondary
                    )
                    StatusPill(
                        schoolClass.state.label,
                        if (schoolClass.active) WifColors.IfspGreenSoft else WifColors.SurfaceMuted,
                        if (schoolClass.active) WifColors.IfspGreen else WifColors.TextSecondary
                    )
                }
                if (user.role == Role.CAE && schoolClass.state != ClassState.COMPLETED) Button(
                    onClick = { editingId = schoolClass.id },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Editar turma") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiStatCard(students.size.toString(), "Alunos vinculados", Modifier.weight(1f))
                KpiStatCard(teachers.size.toString(), "Professores", Modifier.weight(1f))
            }
            SectionTitle("Professores", teachers.size, "Consulte os comunicados de cada docente.")
            if (teachers.isEmpty()) QuietState(
                "Nenhum professor vinculado",
                "A CAE pode adicionar os vínculos no cadastro do professor.",
                WifIcons.Group
            )
            teachers.forEach { teacher ->
                PersonCard(
                    teacher.name,
                    "Professor • ${teacher.registration}",
                    teacher.active,
                    "Ver professor"
                ) {
                    if (onTeacherSelected != null && (user.role != Role.TEACHER || teacher.id == user.id)) onTeacherSelected(
                        teacher.id,
                        schoolClass.id
                    ) else memberId = teacher.id
                }
            }
            SectionTitle("Alunos", students.size)
            if (students.isEmpty()) QuietState(
                "Nenhum aluno vinculado",
                "Os alunos desta turma aparecerão aqui.",
                WifIcons.Group
            )
            students.forEach { student ->
                PersonCard(
                    student.name,
                    student.registration,
                    student.active
                )
            }
            if (user.role == Role.CAE || user.role == Role.COORDINATOR) {
                val former =
                    data.membershipChanges.filter { schoolClass.id in it.before?.classIds.orEmpty() && schoolClass.id !in it.after.classIds }
                        .map { it.userId }.distinct()
                if (former.isNotEmpty()) {
                    SectionTitle("Vínculos anteriores", former.size)
                    former.forEach { id ->
                        val previous = data.users.firstOrNull { it.id == id }
                        if (previous != null) PersonCard(
                            previous.name,
                            "Vínculo encerrado nesta turma",
                            previous.active,
                            if (data.membershipChanges.any { it.userId == id && it.before?.role == Role.TEACHER }) "Ver professor: ${previous.name}" else null
                        ) {
                            if (onTeacherSelected != null) onTeacherSelected(
                                id,
                                schoolClass.id
                            ) else memberId = id
                        }
                    }
                }
            }
        }
    } else TurmasListScreen(
        user.withClassInfo(data.classes),
        data.classes.filter { canViewClass(user, it) }.map { it.toPresentation(data.users) },
        { editingId = "new" },
        { selectedId = it.id })
}
