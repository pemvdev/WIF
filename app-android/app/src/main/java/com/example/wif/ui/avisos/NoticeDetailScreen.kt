package com.example.wif.ui.avisos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wif.domain.model.Notice
import com.example.wif.domain.model.UserRole
import com.example.wif.domain.model.WifUser
import com.example.wif.ui.components.StatusPill
import com.example.wif.ui.components.WifIcons
import com.example.wif.ui.components.WifTopBar
import com.example.wif.ui.components.formatFullDateTimePtBr
import com.example.wif.ui.theme.WifColors
import com.example.wif.ui.theme.badgeColors

/**
 * Tela 3 do protótipo: Detalhe do Aviso ("COMUNICADO DA TURMA" / "Aviso").
 */
@Composable
fun NoticeDetailScreen(
    notice: Notice,
    currentUser: WifUser,
    onBack: () -> Unit,
    onMarkAsRead: (String) -> Unit,
    onEditNotice: (Notice) -> Unit,
    onOpenAttachment: (String) -> Unit
) {
    val (badgeBg, badgeText) = notice.category.badgeColors()
    val canEdit =
        currentUser.id == notice.authorId && currentUser.role == UserRole.PROFESSOR && !notice.cancelled

    Column(modifier = Modifier.fillMaxSize().background(WifColors.Background)) {
        WifTopBar(
            subtitleTag = if (notice.targetTurmaId == null) "COMUNICADO DO CAMPUS" else "COMUNICADO DA TURMA",
            title = "Aviso",
            showBack = true,
            onBackClick = onBack,
            showBell = false
        )

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = WifColors.Surface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, WifColors.CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    StatusPill(
                        text = notice.category.badgeText,
                        backgroundColor = badgeBg,
                        textColor = badgeText
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = notice.title,
                        fontSize = 21.sp,
                        lineHeight = 27.sp,
                        fontWeight = FontWeight.Bold,
                        color = WifColors.TextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${notice.authorName} • ${notice.authorRoleLabel}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WifColors.TextSecondary
                    )
                    Text(
                        text = formatFullDateTimePtBr(notice.publishedAtMillis),
                        fontSize = 12.sp,
                        color = WifColors.TextMuted
                    )

                    if (!notice.eventDateLabel.isNullOrBlank() || !notice.subjectName.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            color = WifColors.IfspGreenSoft,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, WifColors.IfspGreenBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp))
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = WifIcons.Calendar,
                                        contentDescription = null,
                                        tint = WifColors.IfspGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    if (!notice.eventDateLabel.isNullOrBlank()) {
                                        Text(
                                            text = com.example.wif.ui.components.displayNoticeDate(
                                                notice.eventDateLabel
                                            ),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = WifColors.TextPrimary
                                        )
                                    }
                                    if (!notice.eventTimeLabel.isNullOrBlank()) {
                                        Text(
                                            text = notice.eventTimeLabel,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = WifColors.IfspGreen
                                        )
                                    }
                                    if (!notice.subjectName.isNullOrBlank()) {
                                        Text(
                                            text = notice.subjectName,
                                            fontSize = 12.sp,
                                            color = WifColors.TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = notice.message,
                        fontSize = 15.sp,
                        lineHeight = 23.sp,
                        color = WifColors.TextPrimary
                    )

                    if (!notice.attachmentName.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            color = WifColors.SurfaceMuted,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, WifColors.CardBorder),
                            modifier = Modifier.fillMaxWidth().clickable {
                                onOpenAttachment(notice.id)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = WifIcons.AttachFile,
                                    contentDescription = null,
                                    tint = WifColors.IfspGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = notice.attachmentName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = WifColors.TextPrimary
                                    )
                                    val sizeMb =
                                        (notice.attachmentSizeBytes ?: 0L) / (1024f * 1024f)
                                    Text(
                                        text = if (sizeMb > 0f) {
                                            String.format("Anexo PDF • %.2f MB", sizeMb)
                                        } else {
                                            "Anexo PDF"
                                        },
                                        fontSize = 12.sp,
                                        color = WifColors.TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Surface(
                        color = WifColors.SurfaceMuted,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "VISÍVEL PARA",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = WifColors.TextMuted,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = notice.targetLabel,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WifColors.TextPrimary
                            )
                        }
                    }
                }
            }

            if (currentUser.role == UserRole.ALUNO || !notice.isReadByCurrentUser) {
                Button(
                    onClick = { onMarkAsRead(notice.id) },
                    enabled = !notice.isReadByCurrentUser,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WifColors.IfspGreen,
                        disabledContainerColor = WifColors.IfspGreenSoft,
                        contentColor = Color.White,
                        disabledContentColor = WifColors.IfspGreen
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (notice.isReadByCurrentUser) "Marcado como lido" else "Marcar como lido",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (canEdit) {
                OutlinedButton(
                    onClick = { onEditNotice(notice) },
                    border = BorderStroke(1.dp, WifColors.IfspGreenBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = WifColors.IfspGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Editar comunicado",
                        color = WifColors.IfspGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = "Comunicado local • Sem sincronização entre aparelhos.",
                fontSize = 12.sp,
                color = WifColors.TextMuted,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 12.dp)
            )
        }
    }
}
