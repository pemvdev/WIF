package com.example.wif.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (busy) androidx.compose.material3.LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            if (user != null) androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("Demonstração • Dados fictícios", Modifier.weight(1f).padding(horizontal = 16.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                TextButton(onClick = { viewModel.execute { viewModel.container.auth.signOut() } }) { Text("Sair") }
            }
            if (user == null) LoginScreen(viewModel) else HomeScreen(user, viewModel)
        }
    }
    if (message != null) AlertDialog(onDismissRequest = viewModel::clearMessage, title = { Text("WarnIF") }, text = { Text(message!!) }, confirmButton = { TextButton(onClick = viewModel::clearMessage) { Text("Entendi") } })
}

@Composable
private fun LoginScreen(viewModel: AppViewModel) {
    var chooseProfile by rememberSaveable { mutableStateOf(false) }
    BackHandler(chooseProfile) { chooseProfile = false }
    if (chooseProfile) Page {
        Heading("Escolha um perfil", "Demonstração com dados fictícios. Sem conexão com o SUAP.")
        Role.entries.forEach { role -> Button(onClick = { viewModel.execute { viewModel.container.auth.enterDemo(role) } }, modifier = Modifier.fillMaxWidth()) { Text(role.label) } }
        TextButton(onClick = { chooseProfile = false }) { Text("Voltar para o acesso") }
    } else br.edu.ifsp.salto.wif.ui.screens.LoginScreen(errorMessage = null, onLoginSubmit = { registration, password -> viewModel.execute { viewModel.container.auth.institutionalLogin(registration, password) } }, onClearError = {}, demoContent = {
        if (BuildConfig.DEMO_MODE) TextButton(onClick = { chooseProfile = true }, modifier = Modifier.fillMaxWidth()) { Text("Explorar demonstração") }
    })
}

@Composable
fun HomeScreen(user: User, viewModel: AppViewModel) {
    val tabs = when (user.role) {
        Role.STUDENT -> listOf("Avisos", "Perfil")
        Role.CAE -> listOf("Usuários", "Turmas", "Avisos", "Histórico", "Perfil")
        Role.TEACHER -> listOf("Turmas", "Avisos", "Histórico", "Perfil")
        else -> listOf("Turmas", "Avisos", "Histórico", "Perfil")
    }
    var tab by rememberSaveable(user.id) { mutableStateOf(tabs.first()) }
    var inspectTeacher by rememberSaveable(user.id) { mutableStateOf<String?>(null) }
    var inspectClass by rememberSaveable(user.id) { mutableStateOf<String?>(null) }
    Column {
        Column(Modifier.weight(1f)) {
            when (tab) {
                "Turmas" -> ClassScreen(user, viewModel) { teacher, schoolClass -> inspectTeacher = teacher; inspectClass = schoolClass; tab = "Histórico" }
                "Perfil" -> ProfileScreen(user, viewModel)
                "Usuários" -> UserScreen(user, viewModel)
                "Início" -> ProfessorDashboard(user, viewModel, onSeeAll = { tab = "Avisos" })
                "Avisos" -> if (user.role in listOf(Role.CAE, Role.COORDINATOR)) HistoryScreen(user, viewModel) else NoticeHub(user, viewModel)
                "Histórico" -> HistoryScreen(user, viewModel, inspectTeacher, inspectClass)
                else -> ProfileScreen(user, viewModel)
            }
        }
        androidx.compose.material3.NavigationBar(containerColor = br.edu.ifsp.salto.wif.ui.theme.WifColors.Surface) {
            tabs.forEach { item ->
                NavigationBarItem(selected = tab == item, onClick = { tab = item; inspectTeacher = null; inspectClass = null }, icon = { IconForTab(item) }, label = { Text(item, style = MaterialTheme.typography.labelSmall) }, colors = androidx.compose.material3.NavigationBarItemDefaults.colors(indicatorColor = br.edu.ifsp.salto.wif.ui.theme.WifColors.IfspGreenSoft, selectedIconColor = br.edu.ifsp.salto.wif.ui.theme.WifColors.IfspGreen, selectedTextColor = br.edu.ifsp.salto.wif.ui.theme.WifColors.IfspGreen))
            }
        }
    }
}

@Composable
fun ProfileScreen(user: User, viewModel: AppViewModel) {
    br.edu.ifsp.salto.wif.ui.screens.ProfileScreen(currentUser = user.toPresentation(), onSyncClick = { viewModel.execute { throw DomainException("Integração SUAP e web pendente. Os dados são fictícios e locais.") } }, onLogoutClick = { viewModel.execute { viewModel.container.auth.signOut() } })
}
