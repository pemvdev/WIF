package com.example.wif.ui.components


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.wif.ui.theme.WifColors

@Composable
fun FeaturePage(
    title: String,
    eyebrow: String,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize().background(WifColors.Background)) {
        WifTopBar(eyebrow, title, showBack = onBack != null, onBackClick = { onBack?.invoke() })
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            content = content
        )
    }
}

@Composable
fun SectionTitle(title: String, count: Int? = null, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = WifColors.TextPrimary,
                modifier = Modifier.semantics { heading() })
            if (count != null) StatusPill(
                count.toString(),
                WifColors.IfspGreenSoft,
                WifColors.IfspGreen
            )
        }
        if (subtitle != null) Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = WifColors.TextSecondary
        )
    }
}

@Composable
fun IconTile(
    icon: ImageVector,
    tint: Color = WifColors.IfspGreen,
    background: Color = WifColors.IfspGreenSoft
) {
    Box(
        Modifier.size(44.dp).background(background, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) { Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp)) }
}

@Composable
fun PersonAvatar(name: String) {
    val initials = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
    Box(
        Modifier.size(44.dp).background(WifColors.IfspGreenSoft, CircleShape),
        contentAlignment = Alignment.Center
    ) { Text(initials, style = MaterialTheme.typography.titleMedium, color = WifColors.IfspGreen) }
}

@Composable
fun PersonCard(
    name: String,
    subtitle: String,
    active: Boolean,
    action: String? = null,
    onClick: (() -> Unit)? = null
) {
    RecordCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PersonAvatar(name)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(name, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WifColors.TextSecondary
                )
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatusPill(
                if (active) "Ativo" else "Inativo",
                if (active) WifColors.IfspGreenSoft else WifColors.SurfaceMuted,
                if (active) WifColors.IfspGreen else WifColors.TextSecondary
            )
            if (action != null && onClick != null) TextButton(onClick = onClick) { Text(action); ClickableRowArrow() }
        }
    }
}

@Composable
fun InfoNote(text: String, warning: Boolean = false) {
    Surface(
        color = if (warning) WifColors.WarningBg else WifColors.IfspGreenSoft,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(
                WifIcons.ShieldCheck,
                contentDescription = null,
                tint = if (warning) WifColors.AmberText else WifColors.IfspGreen,
                modifier = Modifier.size(20.dp)
            )
            Text(text, style = MaterialTheme.typography.bodyMedium, color = WifColors.TextSecondary)
        }
    }
}

@Composable
fun QuietState(title: String, description: String, icon: ImageVector = WifIcons.Document) {
    RecordCard {
        IconTile(icon)
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(
            description,
            style = MaterialTheme.typography.bodyMedium,
            color = WifColors.TextSecondary
        )
    }
}

@Composable
fun SelectionCard(
    title: String,
    subtitle: String? = null,
    selected: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
    control: @Composable () -> Unit
) {
    Surface(
        color = if (selected) WifColors.IfspGreenSoft else WifColors.Surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            if (selected) WifColors.IfspGreenBorder else WifColors.CardBorder
        ),
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)
            .semantics(mergeDescendants = true) { this.selected = selected }
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            control()
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                if (subtitle != null) Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WifColors.TextSecondary
                )
            }
        }
    }
}
