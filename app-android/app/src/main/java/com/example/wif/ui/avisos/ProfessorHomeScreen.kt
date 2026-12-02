package com.example.wif.ui.avisos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wif.domain.model.Notice
import com.example.wif.domain.model.NoticeStatus
import com.example.wif.domain.model.Turma
import com.example.wif.domain.model.TurmaStatus
import com.example.wif.domain.model.WifUser
import com.example.wif.ui.components.KpiStatCard
import com.example.wif.ui.components.StatusPill
import com.example.wif.ui.components.WifTopBar
import com.example.wif.ui.components.formatRelativeTimePtBr
import com.example.wif.ui.theme.WifColors
import com.example.wif.ui.theme.badgeColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Tela 5 do protótipo: Painel do Professor ("Olá, Ricardo").
 */
@Composable
fun ProfessorHomeScreen(
    currentUser: WifUser,
    notices: List<Notice>,
    turmas: List<Turma>,
    onPublishNewClick: () -> Unit,
    onSeeAllNoticesClick: () -> Unit,
    onNoticeClick: (Notice) -> Unit,
    onEditNoticeClick: (Notice) -> Unit,
    modifier: Modifier = Modifier
) {
    val myNotices = remember(notices, currentUser.id) {
        notices.filter { it.authorId == currentUser.id }
    }
    val publishedCount = remember(myNotices) {
        myNotices.count { it.status == NoticeStatus.PUBLICADO }
    }
    val activeTurmasCount = remember(turmas) {
        turmas.count { it.status == TurmaStatus.ATIVA }
    }

    val todayHeader = remember {
        SimpleDateFormat("EEEE, dd MMMM", Locale.forLanguageTag("pt-BR")).format(Date())
            .uppercase(Locale.forLanguageTag("pt-BR"))
    }

    Column(modifier = modifier.fillMaxSize().background(WifColors.Background)) {
        WifTopBar(
            subtitleTag = currentUser.roleAndTurmaHeader,
            title = "Olá, ${currentUser.firstName}",
            showBell = true,
            onBellClick = onSeeAllNoticesClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("professor-list"),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = todayHeader,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = WifColors.TextMuted
                )
            }

            item {
                Surface(
                    color = WifColors.IfspGreen,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Tudo pronto para hoje?",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Você tem $activeTurmasCount turmas ativas e $publishedCount ${if (publishedCount == 1) "aviso publicado" else "avisos publicados"}.",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onPublishNewClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = WifColors.IfspGreen
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Publicar novo aviso",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiStatCard(
                        value = publishedCount.toString().padStart(2, '0'),
                        label = "Avisos publicados",
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        value = activeTurmasCount.toString().padStart(2, '0'),
                        label = "Turmas ativas",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Meus avisos",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = WifColors.TextPrimary
                    )
                    Text(
                        text = "Ver todos",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WifColors.IfspGreen,
                        modifier = Modifier.heightIn(min = 48.dp)
                            .clickable(onClick = onSeeAllNoticesClick).padding(vertical = 14.dp)
                    )
                }
            }

            if (myNotices.isEmpty()) {
                item {
                    Surface(
                        color = WifColors.Surface,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, WifColors.CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Você ainda não publicou avisos. Toque em \"Publicar novo aviso\" para começar.",
                            fontSize = 13.sp,
                            color = WifColors.TextSecondary,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(myNotices, key = { it.id }) { notice ->
                    ProfessorNoticeCard(
                        notice = notice,
                        onClick = { onNoticeClick(notice) },
                        onEdit = { onEditNoticeClick(notice) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfessorNoticeCard(notice: Notice, onClick: () -> Unit, onEdit: () -> Unit) {
    val isDraft = notice.status == NoticeStatus.RASCUNHO
    val (catBg, catText) = notice.category.badgeColors()

    Surface(
        color = WifColors.Surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, WifColors.CardBorder),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusPill(
                        text = if (isDraft) "RASCUNHO" else "PUBLICADO",
                        backgroundColor = if (isDraft) WifColors.AmberBg else WifColors.GreenBadgeBg,
                        textColor = if (isDraft) WifColors.AmberText else WifColors.GreenBadgeText
                    )
                    StatusPill(
                        text = notice.category.badgeText,
                        backgroundColor = catBg,
                        textColor = catText
                    )
                }

                IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar aviso",
                        tint = WifColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = notice.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = WifColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${notice.targetLabel} • ${formatRelativeTimePtBr(notice.publishedAtMillis)}",
                fontSize = 12.sp,
                color = WifColors.TextSecondary
            )

            if (!isDraft) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${notice.readCount} de ${notice.totalRecipients} alunos leram",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WifColors.IfspGreen
                )
            }
        }
    }
}
