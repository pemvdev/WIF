package com.example.wif.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wif.ui.theme.WifColors
import com.example.wif.R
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
    showBell: Boolean = false,
    onBellClick: () -> Unit = {}
) {
    Surface(color = WifColors.Surface, modifier = Modifier.fillMaxWidth(), shadowElevation = 1.dp) {
        Column(
            Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (showBack) IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(48.dp)
                        .background(WifColors.SurfaceMuted, RoundedCornerShape(16.dp))
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = WifColors.IfspGreen
                    )
                } else WarnifLogo()
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "WarnIF",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = WifColors.TextPrimary
                    )
                    Text(
                        "IFSP • Campus Salto",
                        style = MaterialTheme.typography.labelMedium,
                        color = WifColors.TextSecondary
                    )
                }
                if (showBell) IconButton(
                    onClick = onBellClick,
                    modifier = Modifier.size(48.dp)
                        .background(WifColors.IfspGreenSoft, RoundedCornerShape(16.dp))
                ) {
                    Box {
                        Icon(
                            WifIcons.Bell,
                            contentDescription = if (unreadCount > 0) "Filtrar $unreadCount avisos não lidos" else "Ver avisos",
                            tint = WifColors.IfspGreen
                        )
                        if (unreadCount > 0) Box(
                            Modifier.align(Alignment.TopEnd).size(8.dp)
                                .background(WifColors.DangerText, CircleShape)
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    subtitleTag,
                    style = MaterialTheme.typography.labelMedium,
                    color = WifColors.IfspGreen
                )
                if (title.isNotBlank()) Text(
                    title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = WifColors.TextPrimary,
                    modifier = Modifier.semantics { heading() })
            }
        }
    }
}

@Composable
fun WarnifLogo(modifier: Modifier = Modifier) {
    Image(
        painterResource(R.drawable.warnif_logo),
        contentDescription = "Logo do WarnIF",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(48.dp).background(Color.White, RoundedCornerShape(12.dp))
            .padding(5.dp)
    )
}

@Composable
fun EmptyState(title: String, description: String, onClear: () -> Unit) {
    Surface(
        color = WifColors.Surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, WifColors.CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Default.Search, contentDescription = null, tint = WifColors.IfspGreen)
            Text(title, style = MaterialTheme.typography.titleMedium, color = WifColors.TextPrimary)
            Text(
                description,
                style = MaterialTheme.typography.bodyMedium,
                color = WifColors.TextSecondary
            )
            androidx.compose.material3.TextButton(onClick = onClear) { Text("Limpar busca e filtros") }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(color = backgroundColor, shape = RoundedCornerShape(999.dp), modifier = modifier) {
        Text(
            text = text,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, WifColors.CardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(text = value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = accentColor)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = label, fontSize = 12.sp, color = WifColors.TextSecondary)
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
        onValueChange = { onValueChange(it.take(120)) },
        placeholder = { Text(placeholder, color = WifColors.TextMuted, fontSize = 14.sp) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = WifColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
        },
        trailingIcon = {
            if (value.isNotEmpty()) IconButton(onClick = { onValueChange("") }) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Limpar busca",
                    tint = WifColors.TextSecondary
                )
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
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
        modifier = modifier.heightIn(min = 48.dp).semantics { this.selected = selected }
            .clickable(role = Role.Tab, onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else WifColors.TextSecondary,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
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
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    .clickable(role = Role.Button) { expanded = true }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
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
fun LgpdNoticeBanner(text: String, isWarning: Boolean = false, modifier: Modifier = Modifier) {
    val bg = if (isWarning) WifColors.WarningBg else WifColors.IfspGreenSoft
    val border = if (isWarning) WifColors.WarningBorder else WifColors.IfspGreenBorder
    val iconColor = if (isWarning) WifColors.AmberText else WifColors.IfspGreen

    Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, border),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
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
        else -> SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR")).format(
            Date(
                timestampMillis
            )
        )
    }
}

fun formatFullDateTimePtBr(timestampMillis: Long): String {
    val sdf = SimpleDateFormat("dd MMM. yyyy, 'às' HH'h'mm", Locale.forLanguageTag("pt-BR"))
    return sdf.format(Date(timestampMillis))
}
