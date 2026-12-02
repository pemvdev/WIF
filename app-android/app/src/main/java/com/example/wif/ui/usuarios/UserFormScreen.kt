package com.example.wif.ui.usuarios

import com.example.wif.ui.components.LabeledTextField

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.wif.domain.model.Turma
import com.example.wif.domain.model.TurmaStatus
import com.example.wif.domain.model.UserRole
import com.example.wif.domain.model.UserStatus
import com.example.wif.domain.model.WifUser
import com.example.wif.ui.components.LgpdNoticeBanner
import com.example.wif.ui.components.WifDropdownField
import com.example.wif.ui.components.WifTopBar

@Composable
fun UserFormScreen(
    editingUser: WifUser?,
    turmas: List<Turma>,
    courses: List<String>,
    onBack: () -> Unit,
    onSaveUser: (WifUser, String?) -> Unit
) {
    var name by rememberSaveable(editingUser?.id) { mutableStateOf(editingUser?.name ?: "") }
    var registration by rememberSaveable(editingUser?.id) {
        mutableStateOf(
            editingUser?.prontuario ?: ""
        )
    }
    var roleName by rememberSaveable(editingUser?.id) {
        mutableStateOf(
            editingUser?.role?.name ?: UserRole.ALUNO.name
        )
    }
    var course by rememberSaveable(editingUser?.id) {
        mutableStateOf(editingUser?.course?.takeIf { it in courses } ?: courses.first())
    }
    var classIds by rememberSaveable(editingUser?.id) {
        mutableStateOf(
            editingUser?.classIds?.toList() ?: emptyList()
        )
    }
    var active by rememberSaveable(editingUser?.id) { mutableStateOf(editingUser?.status != UserStatus.INATIVO) }
    var password by remember(editingUser?.id) { mutableStateOf("") }
    val role = UserRole.valueOf(roleName)
    Column(Modifier.fillMaxSize()) {
        WifTopBar(
            subtitleTag = "EQUIPE CAE • CONTROLE DE ACESSO",
            title = if (editingUser == null) "Cadastrar usuário" else "Editar usuário",
            showBack = true,
            onBackClick = onBack,
            showBell = false
        )
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LabeledTextField(
                "Nome completo *",
                name,
                { name = it.take(100) },
                "Ex.: Mariana Oliveira"
            )
            LabeledTextField(
                "Prontuário SUAP *",
                registration,
                { registration = it.take(12) },
                "Ex.: SL3012456"
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it.take(128) },
                label = { Text(if (editingUser == null) "Senha inicial *" else "Nova senha (opcional)") },
                supportingText = { Text("De 8 a 128 caracteres. Ao editar, deixe vazio para manter a senha.") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    autoCorrectEnabled = false
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("user-password")
            )
            WifDropdownField(
                "Perfil de acesso *",
                role.displayName,
                UserRole.entries.map { it.name to it.displayName },
                { roleName = it; classIds = emptyList() })
            if (role != UserRole.CAE) WifDropdownField(
                "Curso *",
                course,
                courses.map { it to it },
                { course = it; classIds = emptyList() })
            if (role in listOf(UserRole.ALUNO, UserRole.PROFESSOR)) {
                Text("Turmas vinculadas")
                turmas.filter { it.course == course && (it.status == TurmaStatus.ATIVA || it.id in classIds) }
                    .forEach { turma ->
                        fun select(checked: Boolean) {
                            classIds =
                                if (checked) (classIds + turma.id).distinct() else classIds - turma.id
                        }
                        Row(
                            Modifier.fillMaxWidth().clickable { select(turma.id !in classIds) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = turma.id in classIds, onCheckedChange = ::select)
                            Text(turma.name)
                        }
                    }
            }
            WifDropdownField(
                "Situação *",
                if (active) "Ativo" else "Inativo",
                listOf(true to "Ativo", false to "Inativo"),
                { active = it })
            LgpdNoticeBanner("Conta local do WarnIF. A senha é protegida por hash; o cadastro não cria conta no SUAP.")
            Button(
                onClick = {
                    val submittedPassword = password.takeIf { it.isNotEmpty() }; password = ""
                    val selected = if (role in listOf(
                            UserRole.ALUNO,
                            UserRole.PROFESSOR
                        )
                    ) classIds.toSet() else emptySet()
                    onSaveUser(
                        WifUser(
                            id = editingUser?.id ?: "",
                            name = name,
                            prontuario = registration,
                            email = "",
                            role = role,
                            course = if (role == UserRole.CAE) "" else course,
                            classIds = selected,
                            turmaId = selected.firstOrNull(),
                            status = if (active) UserStatus.ATIVO else UserStatus.INATIVO
                        ), submittedPassword
                    )
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text(if (editingUser == null) "Cadastrar usuário" else "Salvar alterações") }
            TextButton(onClick = onBack) { Text("Cancelar") }
        }
    }
}
