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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wif.domain.model.Notice
import com.example.wif.domain.model.NoticeCategory
import com.example.wif.domain.model.NoticeStatus
import com.example.wif.domain.model.UserRole
import com.example.wif.domain.model.WifUser
import com.example.wif.ui.components.EmptyState
import com.example.wif.ui.components.FilterChipPill
import com.example.wif.ui.components.StatusPill
import com.example.wif.ui.components.WifIcons
import com.example.wif.ui.components.WifSearchField
import com.example.wif.ui.components.WifTopBar
import com.example.wif.ui.components.formatRelativeTimePtBr
import com.example.wif.ui.theme.WifColors
import com.example.wif.ui.theme.badgeColors

private enum class NoticeFilter(val label: String) {
    TODOS("Todos"),
    NAO_LIDOS("Não lidos"),
    MINHA_TURMA("Minha turma"),
    ARQUIVADOS("Turmas anteriores")
}

@Composable
fun NoticesFeedScreen(
    currentUser: WifUser,
    notices: List<Notice>,
    onNoticeClick: (Notice) -> Unit,
    onCreateNoticeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf(NoticeFilter.TODOS) }

    val publishedNotices = remember(notices, currentUser) {
        notices.filter { notice ->
            notice.status == NoticeStatus.PUBLICADO && when (currentUser.role) {
                UserRole.ALUNO -> true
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
                NoticeFilter.NAO_LIDOS -> !notice.isReadByCurrentUser
                NoticeFilter.MINHA_TURMA -> {
                    if (currentUser.role == UserRole.ALUNO) {
                        notice.targetTurmaIds.intersect(currentUser.classIds).isNotEmpty()
                    } else {
                        notice.targetTurmaId != null
                    }
                }

                NoticeFilter.ARQUIVADOS -> notice.targetTurmaIds.intersect(currentUser.classIds)
                    .isEmpty()
            }
            val matchesSearch = searchQuery.isBlank() ||
                    notice.title.contains(searchQuery, ignoreCase = true) ||
                    notice.message.contains(searchQuery, ignoreCase = true) ||
                    notice.targetLabel.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesSearch
        }
    }

    val canPublish = currentUser.role == UserRole.PROFESSOR

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = WifColors.Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            WifTopBar(
                subtitleTag = currentUser.roleAndTurmaHeader,
                title = if (currentUser.role == UserRole.ALUNO) {
                    "Olá, ${currentUser.firstName}"
                } else {
                    "Mural de avisos"
                },
                unreadCount = unreadCount,
                showBell = true,
                onBellClick = { selectedFilter = NoticeFilter.NAO_LIDOS; searchQuery = "" }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("notices-list"),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    top = 16.dp,
                    end = 20.dp,
                    bottom = 96.dp
                ),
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
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        NoticeFilter.entries.forEach { filter ->
                            val chipLabel =
                                if (filter == NoticeFilter.MINHA_TURMA && currentUser.role != UserRole.ALUNO) {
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
                        EmptyState(
                            "Nenhum aviso encontrado",
                            "Sua busca e os filtros podem ser ajustados para encontrar outros comunicados."
                        ) { searchQuery = ""; selectedFilter = NoticeFilter.TODOS }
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
private fun NoticeFeedCard(notice: Notice, onClick: () -> Unit) {
    val (badgeBg, badgeText) = notice.category.badgeColors()

    Surface(
        color = WifColors.Surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (!notice.isReadByCurrentUser) WifColors.IfspGreenBorder else WifColors.CardBorder
        ),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (!notice.isReadByCurrentUser) {
                        StatusPill(
                            text = "Novo",
                            backgroundColor = WifColors.IfspGreenSoft,
                            textColor = WifColors.IfspGreen
                        )
                        Spacer(Modifier.width(8.dp))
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
                text = if (notice.cancelled) "Cancelado • ${notice.title}" else notice.title,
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
                    color = WifColors.TextMuted,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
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
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = WifColors.IfspGreen
                        )
                    }
                }
            }
        }
    }
}
