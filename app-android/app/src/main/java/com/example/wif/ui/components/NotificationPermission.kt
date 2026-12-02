package com.example.wif.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wif.data.AndroidNoticeNotifications
import com.example.wif.domain.Role
import com.example.wif.domain.User

@Composable
fun NotificationPermission(user: User, notifications: AndroidNoticeNotifications) {
    val enabled by notifications.availability.collectAsStateWithLifecycle()
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { notifications.refresh() }
    LaunchedEffect(user.id) {
        if (user.role == Role.STUDENT && notifications.shouldRequestPermission()) {
            notifications.markPermissionRequested()
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    if (user.role == Role.STUDENT && !enabled) Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text(
                "Permita notificações para receber alertas dos avisos locais.",
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = notifications::openSettings) { Text("Ativar notificações") }
        }
    }
}
