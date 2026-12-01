package com.example.wif.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wif.BuildConfig
import com.example.wif.domain.DomainException
import com.example.wif.domain.Role
import com.example.wif.domain.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WifApp(viewModel: AppViewModel) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val user = data.users.firstOrNull { it.id == session && it.active }
    Scaffold(topBar = {
        TopAppBar(title = { Column { Text("IFSP / Campus Salto", style = MaterialTheme.typography.titleMedium); Text("WarnIF", style = MaterialTheme.typography.labelMedium) } }, actions = {
            if (user != null) TextButton(onClick = { viewModel.execute { viewModel.container.auth.signOut() } }) { Text("Sair") }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (busy) androidx.compose.material3.LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            if (BuildConfig.DEMO_MODE) Text("DEMONSTRAÇÃO • Dados fictícios neste dispositivo", Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            if (user == null) LoginScreen(viewModel) else HomeScreen(user, viewModel)
        }
    }
    if (message != null) AlertDialog(onDismissRequest = viewModel::clearMessage, title = { Text("WarnIF") }, text = { Text(message!!) }, confirmButton = { TextButton(onClick = viewModel::clearMessage) { Text("Entendi") } })
}

@Composable
private fun LoginScreen(viewModel: AppViewModel) {
    var registration by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var chooseProfile by rememberSaveable { mutableStateOf(false) }
    BackHandler(chooseProfile) { chooseProfile = false }
    Page {
        Heading("Seu campus. Mais conectado.", "Avisos, turmas e sua vida acadêmica em um só lugar.")
        if (chooseProfile) {
            Heading("Escolha um perfil", "A demonstração não exige credenciais e não acessa o SUAP.")
            Role.entries.forEach { role -> Button(onClick = { viewModel.execute { viewModel.container.auth.enterDemo(role) } }, modifier = Modifier.fillMaxWidth()) { Text(role.label) } }
            TextButton(onClick = { chooseProfile = false }) { Text("Voltar para o acesso") }
        } else {
            Panel {
                Heading("Acesse sua conta", "Use suas credenciais institucionais após a homologação do SUAP.")
                Field("Prontuário", registration, 12) { registration = it }
                OutlinedTextField(value = password, onValueChange = { if (it.length <= 256) password = it }, label = { Text("Senha SUAP") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                TextButton(onClick = { viewModel.execute { throw DomainException("Para recuperar sua senha, utilize o portal institucional do SUAP. Este aplicativo ainda não está conectado ao serviço.") } }) { Text("Esqueci minha senha") }
                Button(onClick = {
                    val submittedPassword = password
                    password = ""
                    viewModel.execute { viewModel.container.auth.institutionalLogin(registration, submittedPassword) }
                }, modifier = Modifier.fillMaxWidth()) { Text("Entrar com conta institucional") }
                Text("Integração SUAP pendente. Credenciais não são transmitidas nem armazenadas.", style = MaterialTheme.typography.bodySmall)
            }
            if (BuildConfig.DEMO_MODE) Button(onClick = { password = ""; chooseProfile = true }, modifier = Modifier.fillMaxWidth()) { Text("Explorar demonstração") }
        }
    }
}

@Composable
fun HomeScreen(user: User, viewModel: AppViewModel) {
    var tab by rememberSaveable(user.id) { mutableStateOf(if (user.role == Role.STUDENT) "Avisos" else if (user.role == Role.CAE) "Usuários" else "Turmas") }
    val tabs = if (user.role == Role.STUDENT) listOf("Avisos", "Histórico", "Perfil") else if (user.role == Role.CAE) listOf("Usuários", "Turmas", "Avisos", "Histórico", "Perfil") else listOf("Turmas", "Avisos", "Histórico", "Perfil")
    Column {
        Column(Modifier.weight(1f)) {
            when (tab) {
                "Turmas" -> ClassScreen(user, viewModel)
                "Usuários" -> UserScreen(user, viewModel)
                "Avisos" -> NoticeHub(user, viewModel)
                "Histórico" -> HistoryScreen(user, viewModel)
                "Perfil" -> Page { ProfileScreen(user, viewModel) }
                else -> Page { ProfileScreen(user, viewModel) }
            }
        }
        androidx.compose.material3.NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            tabs.forEach { item -> NavigationBarItem(selected = tab == item, onClick = { tab = item }, icon = { NavigationIcon(item) }, label = { Text(item) }) }
        }
    }
}

@Composable
fun ProfileScreen(user: User, viewModel: AppViewModel) {
    Panel {
        Heading("Meu perfil", compact = true)
        Text(user.name)
        Text("${user.registration} • ${user.role.label}")
        Text("Curso: ${user.courseId.ifBlank { "Campus" }}")
        Text("Dados fictícios • Sem sincronização web ou SUAP", style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = { viewModel.execute { viewModel.container.auth.signOut() } }) { Text("Encerrar sessão") }
    }
}
