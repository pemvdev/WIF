package br.edu.ifsp.salto.wif.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifsp.salto.wif.ui.theme.WifColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WifTopBar(
    subtitleTag: String,
    title: String,
    showBack: Boolean = false,
    onBackClick: () -> Unit = {},
    unreadCount: Int = 0,
    showBell: Boolean = true,
    onBellClick: () -> Unit = {}
) {
    Surface(
        color = WifColors.Surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBack) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(36.dp).clip(CircleShape).background(WifColors.SurfaceMuted)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = WifColors.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                } else {
                    IfspMiniLogo()
                    Spacer(modifier = Modifier.width(10.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "IFSP / Campus Salto",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = WifColors.TextSecondary
                    )
                    Text(
                        text = subtitleTag,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = WifColors.IfspGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (showBell) {
                    Box(
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(WifColors.SurfaceMuted).clickable(onClick = onBellClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = WifIcons.Bell,
                            contentDescription = "Notificações",
                            tint = WifColors.TextPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(8.dp).clip(CircleShape).background(WifColors.IfspGreen)
                            )
                        }
                    }
                }
            }
            if (title.isNotBlank()) {
                Text(
                    text = title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = WifColors.TextPrimary,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
                )
            }
        }
    }
}

@Composable
fun IfspMiniLogo(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .size(32.dp).clip(RoundedCornerShape(8.dp)).background(WifColors.IfspGreenSoft).padding(5.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(
                modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFDC2626))
            )
            LogoSquare(WifColors.IfspGreen)
            LogoSquare(WifColors.IfspGreen)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            LogoSquare(WifColors.IfspGreen)
            LogoSquare(WifColors.IfspGreen)
            Spacer(modifier = Modifier.size(6.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            LogoSquare(WifColors.IfspGreen)
            LogoSquare(WifColors.IfspGreen)
            LogoSquare(WifColors.IfspGreen)
        }
    }
}

@Composable
private fun LogoSquare(color: Color) {
    Box(
        modifier = Modifier.size(6.dp).clip(RoundedCornerShape(1.5.dp)).background(color)
    )
}

@Composable
fun StatusPill(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun KpiStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    accentColor: Color = WifColors.IfspGreen
) {
    Surface(
        color = WifColors.Surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, WifColors.CardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                color = WifColors.TextSecondary
            )
        }
    }
}

@Composable
fun WifSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = WifColors.TextMuted, fontSize = 14.sp) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = WifColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = WifColors.Surface,
            unfocusedContainerColor = WifColors.Surface,
            focusedBorderColor = WifColors.IfspGreen,
            unfocusedBorderColor = WifColors.CardBorder
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) WifColors.IfspGreen else WifColors.Surface,
        shape = RoundedCornerShape(999.dp),
        border = if (selected) null else BorderStroke(1.dp, WifColors.CardBorder),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else WifColors.TextSecondary,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun <T> WifDropdownField(
    label: String,
    selectedLabel: String,
    options: List<Pair<T, String>>,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = WifColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box {
            Surface(
                color = WifColors.Surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, WifColors.CardBorder),
                modifier = Modifier.fillMaxWidth().clickable { expanded = true }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = selectedLabel,
                        fontSize = 14.sp,
                        color = WifColors.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = WifColors.TextSecondary
                    )
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { (value, optionLabel) ->
                    DropdownMenuItem(
                        text = { Text(optionLabel, fontSize = 14.sp) },
                        onClick = {
                            onOptionSelected(value)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LgpdNoticeBanner(
    text: String,
    isWarning: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bg = if (isWarning) WifColors.WarningBg else WifColors.IfspGreenSoft
    val border = if (isWarning) WifColors.WarningBorder else WifColors.IfspGreenBorder
    val iconColor = if (isWarning) WifColors.AmberText else WifColors.IfspGreen

    Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, border),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = WifIcons.ShieldCheck,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = if (isWarning) WifColors.AmberText else WifColors.TextSecondary
            )
        }
    }
}

@Composable
fun ClickableRowArrow(modifier: Modifier = Modifier) {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = WifColors.TextMuted,
        modifier = modifier.size(20.dp)
    )
}

fun formatRelativeTimePtBr(timestampMillis: Long): String {
    val diff = (System.currentTimeMillis() - timestampMillis).coerceAtLeast(0L)
    val minutes = diff / 60_000L
    val hours = minutes / 60L
    val days = hours / 24L
    return when {
        minutes < 2L -> "Agora"
        minutes < 60L -> "Há $minutes min"
        hours < 24L -> "Há $hours h"
        days == 1L -> "Ontem"
        days < 7L -> "Há $days dias"
        else -> SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR")).format(Date(timestampMillis))
    }
}

fun formatFullDateTimePtBr(timestampMillis: Long): String {
    val sdf = SimpleDateFormat("dd MMM. yyyy, 'às' HH'h'mm", Locale.forLanguageTag("pt-BR"))
    return sdf.format(Date(timestampMillis))
}
