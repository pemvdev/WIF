package com.example.wif.ui

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.example.wif.R

@Composable
fun NavigationIcon(tab: String) {
    val resource = when (tab) {
        "Avisos" -> R.drawable.ic_notices
        "Histórico" -> R.drawable.ic_history
        "Usuários" -> R.drawable.ic_users
        "Turmas" -> R.drawable.ic_classes
        else -> R.drawable.ic_profile
    }
    Icon(painter = painterResource(resource), contentDescription = null)
}
