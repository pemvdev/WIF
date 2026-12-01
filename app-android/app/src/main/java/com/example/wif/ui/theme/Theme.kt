package com.example.wif.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(primary = Color(0xFF176B46), onPrimary = Color.White, primaryContainer = Color(0xFFDDEFE4), secondary = Color(0xFF176B46), secondaryContainer = Color(0xFFDDEFE4), onSecondaryContainer = Color(0xFF19352B), surfaceContainer = Color(0xFFEBF3EE), onSurfaceVariant = Color(0xFF52685E), outline = Color(0xFF96ADA0), background = Color(0xFFF4F8F6), surface = Color.White, onSurface = Color(0xFF19352B), onBackground = Color(0xFF19352B))
private val DarkColors = darkColorScheme(primary = Color(0xFF8BD5AA), primaryContainer = Color(0xFF214F39), secondaryContainer = Color(0xFF214F39), onSecondaryContainer = Color(0xFFDDEFE4), surfaceContainer = Color(0xFF15281F), background = Color(0xFF102019), surface = Color(0xFF1B3027), onSurface = Color(0xFFE1F1E7))

@Composable
fun WIFTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors, typography = Typography, content = content)
}
