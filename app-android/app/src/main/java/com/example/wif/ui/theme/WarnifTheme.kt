package com.example.wif.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wif.domain.model.NoticeCategory

object WifColors {
    val IfspGreen = Color(0xFF176B45)
    val IfspGreenDark = Color(0xFF103E2D)
    val IfspGreenSoft = Color(0xFFE7F2EB)
    val IfspGreenBorder = Color(0xFFBED9C9)

    val Background = Color(0xFFF4F6F3)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceMuted = Color(0xFFEDF1EC)
    val CardBorder = Color(0xFFDCE4DC)

    val TextPrimary = Color(0xFF172C23)
    val TextSecondary = Color(0xFF52645A)
    val TextMuted = Color(0xFF62756A)

    val AmberBg = Color(0xFFFEF3C7)
    val AmberText = Color(0xFFB45309)

    val BlueBg = Color(0xFFDBEAFE)
    val BlueText = Color(0xFF1D4ED8)

    val GreenBadgeBg = Color(0xFFDCFCE7)
    val GreenBadgeText = Color(0xFF15803D)

    val PurpleBg = Color(0xFFEDE9FE)
    val PurpleText = Color(0xFF6D28D9)

    val DangerBg = Color(0xFFFEE2E2)
    val DangerText = Color(0xFFB91C1C)

    val WarningBg = Color(0xFFFFFBEB)
    val WarningBorder = Color(0xFFFDE68A)
}

fun NoticeCategory.badgeColors(): Pair<Color, Color> = when (this) {
    NoticeCategory.ALTERACAO_AULA -> WifColors.AmberBg to WifColors.AmberText
    NoticeCategory.REPOSICAO -> WifColors.BlueBg to WifColors.BlueText
    NoticeCategory.CAMPUS -> WifColors.GreenBadgeBg to WifColors.GreenBadgeText
    NoticeCategory.ATIVIDADE -> WifColors.PurpleBg to WifColors.PurpleText
    NoticeCategory.ACADEMICO -> WifColors.IfspGreenSoft to WifColors.IfspGreen
}

private val LightColorScheme = lightColorScheme(
    primary = WifColors.IfspGreen,
    onPrimary = Color.White,
    primaryContainer = WifColors.IfspGreenSoft,
    onPrimaryContainer = WifColors.IfspGreenDark,
    secondary = WifColors.IfspGreenDark,
    onSecondary = Color.White,
    background = WifColors.Background,
    onBackground = WifColors.TextPrimary,
    surface = WifColors.Surface,
    onSurface = WifColors.TextPrimary,
    surfaceVariant = WifColors.SurfaceMuted,
    onSurfaceVariant = WifColors.TextSecondary,
    outline = WifColors.CardBorder,
    error = WifColors.DangerText
)

private val WifTypography = Typography(
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun WifTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = WifTypography,
        shapes = Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(20.dp),
            large = RoundedCornerShape(28.dp)
        ),
        content = content
    )
}
