package br.edu.ifsp.salto.wif.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifsp.salto.wif.domain.model.Notice
import br.edu.ifsp.salto.wif.domain.model.NoticeCategory
import br.edu.ifsp.salto.wif.domain.model.NoticeStatus
import br.edu.ifsp.salto.wif.domain.model.UserRole
import br.edu.ifsp.salto.wif.domain.model.WifUser
import br.edu.ifsp.salto.wif.ui.components.FilterChipPill
import br.edu.ifsp.salto.wif.ui.components.StatusPill
import br.edu.ifsp.salto.wif.ui.components.WifIcons
import br.edu.ifsp.salto.wif.ui.components.WifSearchField
import br.edu.ifsp.salto.wif.ui.components.WifTopBar
import br.edu.ifsp.salto.wif.ui.components.formatRelativeTimePtBr
import br.edu.ifsp.salto.wif.ui.theme.WifColors
import br.edu.ifsp.salto.wif.ui.theme.badgeColors

private enum class NoticeFilter(val label: String) {
    TODOS("Todos"),
    MINHA_TURMA("Minha turma"),
    CAMPUS("Campus")
}

@Composable
fun NoticesFeedScreen(
    currentUser: WifUser,
    notices: List<Notice>,
    onNoticeClick: (Notice) -> Unit,
    onCreateNoticeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(NoticeFilter.TODOS) }

    val publishedNotices = remember(notices, currentUser) {
        notices.filter { notice ->
            notice.status == NoticeStatus.PUBLICADO && when (currentUser.role) {
                UserRole.ALUNO -> notice.targetTurmaId == null || notice.targetTurmaId in currentUser.classIds
                else -> true
            }
        }
    }

    val unreadCount = remember(publishedNotices) {
        publishedNotices.count { !it.isReadByCurrentUser }
    }

    val filteredNotices = remember(publishedNotices, searchQuery, selectedFilter, currentUser) {
        publishedNotices.filter { notice ->
            val matchesFilter = when (selectedFilter) {
                NoticeFilter.TODOS -> true
                NoticeFilter.MINHA_TURMA -> {
                    if (currentUser.role == UserRole.ALUNO) {
                        notice.targetTurmaId != null && notice.targetTurmaId in currentUser.classIds
                    } else {
                        notice.targetTurmaId != null
                    }
                }
                NoticeFilter.CAMPUS -> notice.targetTurmaId == null
            }
            val matchesSearch = searchQuery.isBlank() ||
                notice.title.contains(searchQuery, ignoreCase = true) ||
                notice.message.contains(searchQuery, ignoreCase = true) ||
                notice.targetLabel.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesSearch
        }
    }

    val canPublish = currentUser.role != UserRole.ALUNO

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = WifColors.Background,
        floatingActionButton = {
            if (canPublish) {
                FloatingActionButton(
                    onClick = onCreateNoticeClick,
                    containerColor = WifColors.IfspGreen,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Publicar aviso")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            WifTopBar(
                subtitleTag = currentUser.roleAndTurmaHeader,
                title = if (currentUser.role == UserRole.ALUNO) {
                    "Olá, ${currentUser.firstName}"
                } else {
                    "Mural de avisos"
                },
                unreadCount = unreadCount,
                onBellClick = { selectedFilter = NoticeFilter.TODOS }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("notices-list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    WifSearchField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = "Buscar nos avisos"
                    )
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        NoticeFilter.entries.forEach { filter ->
                            val chipLabel = if (filter == NoticeFilter.MINHA_TURMA && currentUser.role != UserRole.ALUNO) {
                                "Turmas"
                            } else {
                                filter.label
                            }
                            FilterChipPill(
                                label = chipLabel,
                                selected = selectedFilter == filter,
                                onClick = { selectedFilter = filter }
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Últimos avisos",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = WifColors.TextPrimary
                        )
                        if (unreadCount > 0) {
                            StatusPill(
                                text = "$unreadCount não ${if (unreadCount == 1) "lido" else "lidos"}",
                                backgroundColor = WifColors.IfspGreenSoft,
                                textColor = WifColors.IfspGreen
                            )
                        } else {
                            Text(
                                text = "Tudo lido",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WifColors.TextMuted
                            )
                        }
                    }
                }

                if (filteredNotices.isEmpty()) {
                    item {
                        Surface(
                            color = WifColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, WifColors.CardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Nenhum aviso encontrado",
                                    fontWeight = FontWeight.Bold,
                                    color = WifColors.TextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tente limpar a busca ou selecionar outro filtro.",
                                    fontSize = 13.sp,
                                    color = WifColors.TextSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(filteredNotices, key = { it.id }) { notice ->
                        NoticeFeedCard(
                            notice = notice,
                            onClick = { onNoticeClick(notice) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NoticeFeedCard(
    notice: Notice,
    onClick: () -> Unit
) {
    val (badgeBg, badgeText) = notice.category.badgeColors()

    Surface(
        color = WifColors.Surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (!notice.isReadByCurrentUser) WifColors.IfspGreenBorder else WifColors.CardBorder
        ),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!notice.isReadByCurrentUser) {
                        Box(
                            modifier = Modifier.size(8.dp).clip(CircleShape).background(WifColors.IfspGreen)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    StatusPill(
                        text = notice.category.badgeText,
                        backgroundColor = badgeBg,
                        textColor = badgeText
                    )
                }

                Text(
                    text = formatRelativeTimePtBr(notice.publishedAtMillis),
                    fontSize = 12.sp,
                    color = WifColors.TextMuted
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = notice.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = WifColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = notice.message.replace("\n", " "),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = WifColors.TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = notice.targetLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = WifColors.TextMuted
                )
                if (!notice.attachmentName.isNullOrBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = WifIcons.AttachFile,
                            contentDescription = "Anexo PDF",
                            tint = WifColors.IfspGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "PDF",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = WifColors.IfspGreen
                        )
                    }
                }
            }
        }
    }
}
