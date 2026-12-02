package com.example.wif.ui

import com.example.wif.ui.avisos.NoticeHub
import com.example.wif.ui.avisos.ProfessorDashboard
import com.example.wif.ui.components.IconForTab
import com.example.wif.ui.components.NotificationPermission
import com.example.wif.ui.historico.HistoryScreen
import com.example.wif.ui.login.LoginRoute
import com.example.wif.ui.perfil.ProfileScreen
import com.example.wif.ui.turmas.ClassScreen
import com.example.wif.ui.usuarios.UserScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
        Box(
            Modifier.fillMaxSize().padding(padding).imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(Modifier.widthIn(max = 840.dp).fillMaxSize()) {
                if (busy) androidx.compose.material3.LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                if (user != null) androidx.compose.foundation.layout.Row(
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(
                        "Conta local • Dados neste aparelho",
                        Modifier.weight(1f).padding(horizontal = 16.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(onClick = { viewModel.execute { viewModel.container.auth.signOut() } }) {
                        Text(
                            "Sair"
                        )
                    }
                }
                if (user == null) LoginRoute(viewModel) else {
                    NotificationPermission(user, viewModel.container.notifications)
                    HomeScreen(user, viewModel)
                }
            }
        }
    }
    if (message != null) AlertDialog(
        onDismissRequest = viewModel::clearMessage,
        title = { Text("WarnIF") },
        text = { Text(message!!) },
        confirmButton = { TextButton(onClick = viewModel::clearMessage) { Text("Entendi") } })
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
    val notificationRoute by viewModel.container.notifications.route.collectAsStateWithLifecycle()
    val requestedNoticeId = notificationRoute?.takeIf { it.userId == user.id }?.noticeId
    LaunchedEffect(requestedNoticeId) { if (requestedNoticeId != null) tab = "Avisos" }
    Column {
        Column(Modifier.weight(1f)) {
            when (tab) {
                "Turmas" -> ClassScreen(user, viewModel) { teacher, schoolClass ->
                    inspectTeacher = teacher; inspectClass = schoolClass; tab = "Histórico"
                }

                "Perfil" -> ProfileScreen(user, viewModel)
                "Usuários" -> UserScreen(user, viewModel)
                "Início" -> ProfessorDashboard(user, viewModel, onSeeAll = { tab = "Avisos" })
                "Avisos" -> if (user.role in listOf(Role.CAE, Role.COORDINATOR)) HistoryScreen(
                    user,
                    viewModel
                ) else NoticeHub(
                    user,
                    viewModel,
                    requestedNoticeId,
                    viewModel.container.notifications::consumeRoute
                )

                "Histórico" -> HistoryScreen(user, viewModel, inspectTeacher, inspectClass)
                else -> ProfileScreen(user, viewModel)
            }
        }
        androidx.compose.material3.NavigationBar(
            windowInsets = WindowInsets(0, 0, 0, 0),
            tonalElevation = 0.dp,
            containerColor = com.example.wif.ui.theme.WifColors.Surface
        ) {
            tabs.forEach { item ->
                NavigationBarItem(
                    selected = tab == item,
                    onClick = { tab = item; inspectTeacher = null; inspectClass = null },
                    icon = { IconForTab(item) },
                    label = { Text(item, style = MaterialTheme.typography.labelMedium) },
                    colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                        indicatorColor = com.example.wif.ui.theme.WifColors.IfspGreenSoft,
                        selectedIconColor = com.example.wif.ui.theme.WifColors.IfspGreen,
                        selectedTextColor = com.example.wif.ui.theme.WifColors.IfspGreen
                    )
                )
            }
        }
    }
}
