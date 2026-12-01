package com.example.wif.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
        Box(Modifier.fillMaxSize().padding(padding).imePadding(), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 840.dp).fillMaxSize()) {
                if (busy) androidx.compose.material3.LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                if (user != null) androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text("Demonstração • Dados fictícios", Modifier.weight(1f).padding(horizontal = 16.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    TextButton(onClick = { viewModel.execute { viewModel.container.auth.signOut() } }) { Text("Sair") }
                }
                if (user == null) LoginScreen(viewModel) else HomeScreen(user, viewModel)
            }
        }
    }
    if (message != null) AlertDialog(onDismissRequest = viewModel::clearMessage, title = { Text("WarnIF") }, text = { Text(message!!) }, confirmButton = { TextButton(onClick = viewModel::clearMessage) { Text("Entendi") } })
}

@Composable
private fun LoginScreen(viewModel: AppViewModel) {
    var chooseProfile by rememberSaveable { mutableStateOf(false) }
    BackHandler(chooseProfile) { chooseProfile = false }
    if (chooseProfile) Page {
        br.edu.ifsp.salto.wif.ui.components.IfspMiniLogo()
        Heading("Escolha um perfil", "Explore os recursos com dados fictícios. Cada perfil possui permissões próprias.")
        Role.entries.forEach { role ->
            val description = when (role) {
                Role.STUDENT -> "Consulte avisos e acompanhe seu histórico."
                Role.TEACHER -> "Publique comunicados e acompanhe suas turmas."
                Role.COORDINATOR -> "Organize turmas e acompanhe seu curso."
                Role.CAE -> "Gerencie usuários, turmas e avisos do campus."
            }
            Surface(onClick = { viewModel.execute { viewModel.container.auth.enterDemo(role) } }, shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(role.label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    br.edu.ifsp.salto.wif.ui.components.ClickableRowArrow()
                }
            }
        }
        TextButton(onClick = { chooseProfile = false }) { Text("Voltar para o acesso") }
    } else br.edu.ifsp.salto.wif.ui.screens.LoginScreen(errorMessage = null, onLoginSubmit = { registration, password -> viewModel.execute { viewModel.container.auth.institutionalLogin(registration, password) } }, onClearError = {}, demoContent = {
        if (BuildConfig.DEMO_MODE) Button(onClick = { chooseProfile = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Explorar demonstração") }
    })
}

@Composable
fun HomeScreen(user: User, viewModel: AppViewModel) {
    val tabs = when (user.role) {
        Role.STUDENT -> listOf("Avisos", "Histórico", "Perfil")
        Role.CAE -> listOf("Usuários", "Turmas", "Avisos", "Histórico", "Perfil")
        Role.TEACHER -> listOf("Início", "Avisos", "Turmas", "Histórico", "Perfil")
        else -> listOf("Turmas", "Avisos", "Histórico", "Perfil")
    }
    var tab by rememberSaveable(user.id) { mutableStateOf(tabs.first()) }
    Column {
        Column(Modifier.weight(1f)) {
            when (tab) {
                "Turmas" -> ClassScreen(user, viewModel)
                "Perfil" -> ProfileScreen(user, viewModel)
                "Usuários" -> UserScreen(user, viewModel)
                "Início" -> ProfessorDashboard(user, viewModel, onSeeAll = { tab = "Avisos" })
                "Avisos" -> NoticeHub(user, viewModel)
                "Histórico" -> HistoryScreen(user, viewModel)
                else -> ProfileScreen(user, viewModel)
            }
        }
        androidx.compose.material3.NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0), tonalElevation = 0.dp, containerColor = br.edu.ifsp.salto.wif.ui.theme.WifColors.Surface) {
            tabs.forEach { item ->
                NavigationBarItem(selected = tab == item, onClick = { tab = item }, icon = { IconForTab(item) }, label = { Text(item, style = MaterialTheme.typography.labelMedium) }, colors = androidx.compose.material3.NavigationBarItemDefaults.colors(indicatorColor = br.edu.ifsp.salto.wif.ui.theme.WifColors.IfspGreenSoft, selectedIconColor = br.edu.ifsp.salto.wif.ui.theme.WifColors.IfspGreen, selectedTextColor = br.edu.ifsp.salto.wif.ui.theme.WifColors.IfspGreen))
            }
        }
    }
}

@Composable
fun ProfileScreen(user: User, viewModel: AppViewModel) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    br.edu.ifsp.salto.wif.ui.screens.ProfileScreen(currentUser = user.withClassInfo(data.classes), onSyncClick = { viewModel.execute { throw DomainException("Integração SUAP e web pendente. Os dados são fictícios e locais.") } }, onLogoutClick = { viewModel.execute { viewModel.container.auth.signOut() } })
}
