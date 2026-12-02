package com.example.wif.ui.perfil

import com.example.wif.ui.AppViewModel
import com.example.wif.ui.turmas.withClassInfo

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import com.example.wif.domain.User
import com.example.wif.domain.DomainException

@Composable
fun ProfileScreen(user: User, viewModel: AppViewModel) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    com.example.wif.ui.perfil.ProfileScreen(
        currentUser = user.withClassInfo(data.classes),
        onSyncClick = { viewModel.execute { throw DomainException("Integração SUAP e web pendente. Os dados são fictícios e locais.") } },
        onLogoutClick = { viewModel.execute { viewModel.container.auth.signOut() } },
        notificationContent = {
            TextButton(onClick = viewModel.container.notifications::openSettings) {
                Text("Configurar notificações do aparelho")
            }
        })
}
