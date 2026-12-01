package com.example.wif.ui

import androidx.compose.foundation.clickable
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
import br.edu.ifsp.salto.wif.ui.components.WifDropdownField
import com.example.wif.domain.Role
import com.example.wif.domain.SchoolClass
import com.example.wif.domain.User
import com.example.wif.domain.courses

@Composable
fun UserEditor(editing: User?, classes: List<SchoolClass>, onBack: () -> Unit, passwordEnabled: Boolean = false, onSave: (User, String?) -> Unit) {
    var name by rememberSaveable(editing?.id) { mutableStateOf(editing?.name.orEmpty()) }
    var registration by rememberSaveable(editing?.id) { mutableStateOf(editing?.registration.orEmpty()) }
    var role by rememberSaveable(editing?.id) { mutableStateOf(editing?.role ?: Role.STUDENT) }
    var selectedCourses by rememberSaveable(editing?.id) { mutableStateOf(editing?.courseIds?.toList() ?: listOf("ADS")) }
    var classIds by rememberSaveable(editing?.id) { mutableStateOf(editing?.classIds?.toList() ?: emptyList()) }
    var active by rememberSaveable(editing?.id) { mutableStateOf(editing?.active ?: true) }
    var password by remember(editing?.id) { mutableStateOf("") }
    Page {
        TextButton(onClick = onBack) { Text("Voltar") }
        Heading(if (editing == null) "Cadastrar usuário" else "Editar usuário", "A CAE administra os cadastros e os vínculos.")
        OutlinedTextField(name, { name = it.take(100) }, label = { Text("Nome completo *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("Nome completo *"))
        OutlinedTextField(registration, { registration = it.take(12) }, label = { Text("Prontuário *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("Prontuário SUAP *"))
        if (passwordEnabled) OutlinedTextField(password, { password = it.take(128) }, label = { Text(if (editing == null) "Senha inicial *" else "Nova senha (opcional)") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false), singleLine = true, modifier = Modifier.fillMaxWidth().testTag("user-password"))
        WifDropdownField("Perfil *", role.label, Role.entries.map { it to it.label }, { role = it; classIds = emptyList(); if (role != Role.TEACHER) selectedCourses = selectedCourses.take(1) })
        if (role != Role.CAE) {
            if (role == Role.TEACHER) {
                Text("Cursos do professor")
                courses.forEach { (id, label) -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(id in selectedCourses, { checked -> selectedCourses = if (checked) selectedCourses + id else selectedCourses - id; classIds = classIds.filter { selected -> classes.any { it.id == selected && it.courseId in selectedCourses } } })
                    Text(label)
                } }
            } else WifDropdownField("Curso *", courses[selectedCourses.firstOrNull()] ?: "Selecione", courses.map { it.key to it.value }, { selectedCourses = listOf(it); classIds = emptyList() })
            Heading(if (role == Role.STUDENT) "Turma do aluno" else if (role == Role.COORDINATOR) "Turmas coordenadas" else "Turmas do professor")
            classes.filter { it.courseId in selectedCourses && (it.active || it.id in editing?.classIds.orEmpty()) }.forEach { schoolClass -> Row(modifier = Modifier.clickable { classIds = if (role == Role.STUDENT) listOf(schoolClass.id) else if (schoolClass.id in classIds) classIds - schoolClass.id else classIds + schoolClass.id }, verticalAlignment = Alignment.CenterVertically) {
                if (role == Role.STUDENT) RadioButton(schoolClass.id in classIds, { classIds = listOf(schoolClass.id) }) else Checkbox(schoolClass.id in classIds, { checked -> classIds = if (checked) classIds + schoolClass.id else classIds - schoolClass.id })
                Text("${schoolClass.name} • ${courses[schoolClass.courseId]}")
            } }
        }
        WifDropdownField("Situação *", if (active) "Ativo" else "Inativo", listOf(true to "Ativo", false to "Inativo"), { active = it })
        Text("Transferências, inativações e mudanças de curso ficam registradas no histórico de vínculos da CAE.")
        Button(onClick = {
            val selected = if (role == Role.CAE) emptySet() else selectedCourses.toSet()
            val value = User(editing?.id.orEmpty(), name, registration, role, selected.firstOrNull().orEmpty(), if (role == Role.CAE) emptySet() else classIds.toSet(), active, selected)
            val submitted = password.takeIf { it.isNotEmpty() }; password = ""; onSave(value, submitted)
        }, modifier = Modifier.fillMaxWidth()) { Text(if (editing == null) "Cadastrar usuário" else "Salvar alterações") }
    }
}
