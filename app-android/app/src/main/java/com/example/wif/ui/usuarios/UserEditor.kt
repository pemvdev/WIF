package com.example.wif.ui.usuarios

import com.example.wif.ui.components.FeaturePage
import com.example.wif.ui.components.IconTile
import com.example.wif.ui.components.InfoNote
import com.example.wif.ui.components.RecordCard
import com.example.wif.ui.components.SectionTitle
import com.example.wif.ui.components.SelectionCard

import androidx.compose.material3.MaterialTheme
import com.example.wif.ui.components.WifIcons
import com.example.wif.ui.theme.WifColors
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.wif.ui.components.WifDropdownField
import com.example.wif.domain.Role
import com.example.wif.domain.turmas.SchoolClass
import com.example.wif.domain.User
import com.example.wif.domain.turmas.courses

@Composable
fun UserEditor(
    editing: User?,
    classes: List<SchoolClass>,
    onBack: () -> Unit,
    passwordEnabled: Boolean = false,
    onHistoryClick: (() -> Unit)? = null,
    onResetPassword: ((String) -> Unit)? = null,
    onSave: (User, String?) -> Unit
) {
    var name by rememberSaveable(editing?.id) { mutableStateOf(editing?.name.orEmpty()) }
    var registration by rememberSaveable(editing?.id) { mutableStateOf(editing?.registration.orEmpty()) }
    var role by rememberSaveable(editing?.id) { mutableStateOf(editing?.role ?: Role.STUDENT) }
    var selectedCourses by rememberSaveable(editing?.id) {
        mutableStateOf(
            editing?.courseIds?.toList() ?: listOf("ADS")
        )
    }
    var classIds by rememberSaveable(editing?.id) {
        mutableStateOf(
            editing?.classIds?.toList() ?: emptyList()
        )
    }
    var active by rememberSaveable(editing?.id) { mutableStateOf(editing?.active ?: true) }
    var password by remember(editing?.id) { mutableStateOf("") }
    var passwordError by remember(editing?.id) { mutableStateOf(false) }
    FeaturePage(
        if (editing == null) "Novo usuário" else "Editar usuário",
        "GESTÃO DE PESSOAS",
        onBack
    ) {
        RecordCard {
            SectionTitle("Dados pessoais", subtitle = "Identifique a conta do usuário.")
            OutlinedTextField(
                name,
                { name = it.take(100) },
                label = { Text("Nome completo *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("Nome completo *")
            )
            OutlinedTextField(
                registration,
                { registration = it.take(12) },
                label = { Text("Prontuário *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("Prontuário SUAP *")
            )
        }
        RecordCard {
            SectionTitle("Acesso e autoridade", subtitle = "Cada usuário possui um único perfil.")
            WifDropdownField(
                "Perfil *",
                role.label,
                Role.entries.map { it to it.label },
                {
                    role = it; classIds = emptyList(); if (role != Role.TEACHER) selectedCourses =
                    selectedCourses.take(1)
                })
            if (passwordEnabled) {
                OutlinedTextField(
                    password,
                    { password = it.take(128); passwordError = false },
                    label = { Text(if (editing == null) "Senha inicial *" else "Nova senha (opcional)") },
                    isError = passwordError,
                    supportingText = { Text(if (passwordError) "A senha deve ter de 8 a 128 caracteres." else if (editing == null) "De 8 a 128 caracteres." else "Deixe em branco para manter a senha atual.") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        autoCorrectEnabled = false
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("user-password")
                )
                if (editing != null && onResetPassword != null) TextButton(onClick = {
                    if (password.length !in 8..128) passwordError = true else onResetPassword(
                        password
                    )
                }, modifier = Modifier.fillMaxWidth()) { Text("Alterar senha") }
            }
            WifDropdownField(
                "Situação *",
                if (active) "Ativo" else "Inativo",
                listOf(true to "Ativo", false to "Inativo"),
                { active = it })
        }
        if (role != Role.CAE) {
            RecordCard {
                SectionTitle(
                    if (role == Role.TEACHER) "Cursos do professor" else "Curso",
                    subtitle = if (role == Role.TEACHER) "Selecione um ou mais cursos." else "O vínculo do aluno e da coordenação é único."
                )
                if (role == Role.TEACHER) courses.forEach { (id, label) ->
                    fun toggle() {
                        selectedCourses =
                            if (id in selectedCourses) selectedCourses - id else selectedCourses + id; classIds =
                            classIds.filter { selected -> classes.any { it.id == selected && it.courseId in selectedCourses } }
                    }
                    SelectionCard(
                        label,
                        selected = id in selectedCourses,
                        onClick = ::toggle
                    ) { Checkbox(id in selectedCourses, null) }
                } else WifDropdownField(
                    "Curso *",
                    courses[selectedCourses.firstOrNull()] ?: "Selecione",
                    courses.map { it.key to it.value },
                    { selectedCourses = listOf(it); classIds = emptyList() })
            }
            RecordCard {
                val available =
                    classes.filter { it.courseId in selectedCourses && (it.active || it.id in editing?.classIds.orEmpty()) }
                SectionTitle(
                    if (role == Role.STUDENT) "Turma do aluno" else if (role == Role.COORDINATOR) "Turmas coordenadas" else "Turmas do professor",
                    classIds.size,
                    if (role == Role.STUDENT) "Escolha exatamente uma turma." else "Selecione as turmas deste usuário."
                )
                if (available.isEmpty()) InfoNote("Nenhuma turma disponível nos cursos selecionados.")
                available.forEach { schoolClass ->
                    SelectionCard(
                        "${schoolClass.name} • ${courses[schoolClass.courseId]}",
                        selected = schoolClass.id in classIds,
                        onClick = {
                            classIds =
                                if (role == Role.STUDENT) listOf(schoolClass.id) else if (schoolClass.id in classIds) classIds - schoolClass.id else classIds + schoolClass.id
                        }) {
                        if (role == Role.STUDENT) RadioButton(
                            schoolClass.id in classIds,
                            null
                        ) else Checkbox(schoolClass.id in classIds, null)
                    }
                }
            }
        } else InfoNote("A CAE administra usuários e turmas de todo o campus.")
        if (onHistoryClick != null) RecordCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconTile(WifIcons.Sync); Column(Modifier.weight(1f)) {
                Text(
                    "Alterações de vínculo",
                    style = MaterialTheme.typography.titleMedium
                ); Text(
                "Consulte transferências e responsáveis.",
                style = MaterialTheme.typography.bodyMedium,
                color = WifColors.TextSecondary
            )
            }
            }
            TextButton(onClick = onHistoryClick) { Text("Histórico de vínculos") }
        }
        Button(
            onClick = {
                val selected = if (role == Role.CAE) emptySet() else selectedCourses.toSet()
                val value = User(
                    editing?.id.orEmpty(),
                    name,
                    registration,
                    role,
                    selected.firstOrNull().orEmpty(),
                    if (role == Role.CAE) emptySet() else classIds.toSet(),
                    active,
                    selected
                )
                if (password.isNotEmpty() && password.length !in 8..128) passwordError =
                    true else onSave(value, password.takeIf { it.isNotEmpty() })
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (editing == null) "Cadastrar usuário" else "Salvar alterações") }
    }
}
