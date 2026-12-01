package br.edu.ifsp.salto.wif.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import br.edu.ifsp.salto.wif.domain.model.NoticeCategory

object WifColors {
    val IfspGreen = Color(0xFF1B7D44)
    val IfspGreenDark = Color(0xFF136034)
    val IfspGreenSoft = Color(0xFFE8F5ED)
    val IfspGreenBorder = Color(0xFFC5E3D0)

    val Background = Color(0xFFF6F8F7)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceMuted = Color(0xFFF0F3F1)
    val CardBorder = Color(0xFFE3E8E5)

    val TextPrimary = Color(0xFF14211A)
    val TextSecondary = Color(0xFF5A6961)
    val TextMuted = Color(0xFF7D8C84)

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
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = WifColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = WifColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = WifColors.TextPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = WifColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = WifColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun WifTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = WifTypography,
        content = content
    )
}
