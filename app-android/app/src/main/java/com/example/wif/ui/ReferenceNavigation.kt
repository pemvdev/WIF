package com.example.wif.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import br.edu.ifsp.salto.wif.ui.components.WifIcons

@Composable
fun IconForTab(tab: String) {
    val icon = when (tab) { "Início" -> Icons.Default.Home; "Turmas" -> WifIcons.School; "Usuários" -> WifIcons.Group; "Avisos" -> WifIcons.Bell; "Histórico" -> WifIcons.Document; else -> Icons.Default.Person }
    Icon(icon, contentDescription = null)
}
