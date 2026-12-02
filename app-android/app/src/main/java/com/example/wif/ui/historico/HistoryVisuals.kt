package com.example.wif.ui.historico

import com.example.wif.ui.components.IconTile
import com.example.wif.ui.components.PersonAvatar
import com.example.wif.ui.components.RecordCard

import com.example.wif.ui.components.displayNoticeDate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wif.ui.components.ClickableRowArrow
import com.example.wif.ui.components.StatusPill
import com.example.wif.ui.components.WifIcons
import com.example.wif.ui.theme.WifColors
import com.example.wif.domain.avisos.Notice
import com.example.wif.domain.avisos.NoticeEvent
import com.example.wif.domain.historico.TeacherNoticeHistory
import com.example.wif.domain.historico.noticeDate
import java.util.Locale

fun NoticeEvent.accent(): Color = when (this) {
    NoticeEvent.ABSENCE -> WifColors.DangerText; NoticeEvent.PRESENCE -> WifColors.IfspGreen; NoticeEvent.MAKEUP -> WifColors.BlueText; NoticeEvent.NONE -> WifColors.IfspGreen
}

fun NoticeEvent.background(): Color = when (this) {
    NoticeEvent.ABSENCE -> WifColors.DangerBg; NoticeEvent.PRESENCE -> WifColors.IfspGreenSoft; NoticeEvent.MAKEUP -> WifColors.BlueBg; NoticeEvent.NONE -> WifColors.IfspGreenSoft
}

@Composable
fun TeacherMetrics(report: TeacherNoticeHistory) {
    var showExplanation by remember { mutableStateOf(false) }
    val metrics = report.attendance
    val percentage = metrics.percentage
    RecordCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PersonAvatar(report.teacher.name)
            Column(Modifier.weight(1f)) {
                Text(
                    report.teacher.name,
                    style = MaterialTheme.typography.titleLarge
                ); Text(
                "Resumo do período",
                style = MaterialTheme.typography.bodyMedium,
                color = WifColors.TextSecondary
            )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.testTag("teacher-attendance")
        ) {
            Box(Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                if (percentage != null) CircularProgressIndicator(
                    progress = {
                        (percentage / 100).toFloat().coerceIn(0f, 1f)
                    },
                    modifier = Modifier.size(80.dp),
                    color = WifColors.IfspGreen,
                    trackColor = WifColors.IfspGreenSoft,
                    strokeWidth = 7.dp
                )
                IconTile(WifIcons.Calendar)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Frequência por avisos",
                    style = MaterialTheme.typography.labelMedium,
                    color = WifColors.TextSecondary
                )
                Text(percentage?.let { String.format(Locale.forLanguageTag("pt-BR"), "%.1f%%", it) }
                    ?: "Sem registros",
                    fontSize = if (percentage == null) 22.sp else 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = WifColors.IfspGreen)
            }
        }
        Text(
            "Indicador declaratório • Não é frequência oficial",
            style = MaterialTheme.typography.labelSmall,
            color = WifColors.TextSecondary
        )
        TextButton(onClick = { showExplanation = true }) { Text("Como é calculado?") }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MetricTile(metrics.absences, "Faltas informadas", WifColors.DangerText, Modifier.weight(1f))
        MetricTile(metrics.presences, "Aulas realizadas", WifColors.IfspGreen, Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MetricTile(metrics.compensated, "Faltas repostas", WifColors.BlueText, Modifier.weight(1f))
        MetricTile(metrics.pending, "Pendentes", WifColors.AmberText, Modifier.weight(1f))
    }
    if (showExplanation) AlertDialog(
        onDismissRequest = { showExplanation = false },
        icon = { IconTile(WifIcons.Calendar) },
        title = { Text("Sobre o indicador") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("(Aulas realizadas + faltas repostas) ÷ (aulas realizadas + faltas informadas) × 100."); Text(
                "Somente avisos válidos do período entram no cálculo. Comunicados gerais, rascunhos e cancelados são desconsiderados. Cada falta admite uma reposição."
            ); Text("Sem grade de horários, o aplicativo não identifica aulas ou faltas que não foram informadas.")
            }
        },
        confirmButton = { TextButton(onClick = { showExplanation = false }) { Text("Entendi") } })
}

@Composable
private fun MetricTile(value: Int, label: String, accent: Color, modifier: Modifier) {
    androidx.compose.material3.Surface(
        color = WifColors.Surface,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, WifColors.CardBorder),
        modifier = modifier
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                value.toString(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            ); Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = WifColors.TextSecondary
        )
        }
    }
}

@Composable
fun HistoryNoticeCard(notice: Notice, onOpen: () -> Unit) {
    RecordCard {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(
                if (notice.cancelledAt == null) notice.event.label else "Cancelado",
                if (notice.cancelledAt == null) notice.event.background() else WifColors.SurfaceMuted,
                if (notice.cancelledAt == null) notice.event.accent() else WifColors.TextSecondary
            )
            Text(
                displayNoticeDate(noticeDate(notice)),
                style = MaterialTheme.typography.labelSmall,
                color = WifColors.TextSecondary
            )
        }
        Text(notice.title, style = MaterialTheme.typography.titleMedium)
        Text(
            notice.authorName.orEmpty(),
            style = MaterialTheme.typography.bodyMedium,
            color = WifColors.TextSecondary
        )
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Versão ${notice.version}",
                style = MaterialTheme.typography.labelSmall,
                color = WifColors.TextSecondary
            )
            TextButton(onClick = onOpen) { Text("Abrir aviso e versões"); ClickableRowArrow() }
        }
    }
}
