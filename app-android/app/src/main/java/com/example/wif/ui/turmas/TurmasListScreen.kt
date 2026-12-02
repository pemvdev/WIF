package com.example.wif.ui.turmas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wif.domain.model.Turma
import com.example.wif.domain.model.TurmaStatus
import com.example.wif.domain.model.UserRole
import com.example.wif.domain.model.WifUser
import com.example.wif.ui.components.ClickableRowArrow
import com.example.wif.ui.components.EmptyState
import com.example.wif.ui.components.StatusPill
import com.example.wif.ui.components.WifSearchField
import com.example.wif.ui.components.WifTopBar
import com.example.wif.ui.theme.WifColors

/**
 * Tela 7 do protótipo: Minhas turmas ("COORDENADOR • ADS" / também consultável pelo Professor).
 */
@Composable
fun TurmasListScreen(
    currentUser: WifUser,
    turmas: List<Turma>,
    onNewTurmaClick: () -> Unit,
    onManageTurmaClick: (Turma) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val canManage = currentUser.role == UserRole.CAE

    val activeTurmas = remember(turmas) { turmas.filter { it.status == TurmaStatus.ATIVA } }
    val totalStudents = remember(activeTurmas) { activeTurmas.sumOf { it.studentCount } }

    val filteredTurmas = remember(turmas, searchQuery) {
        turmas.filter {
            searchQuery.isBlank() ||
                    it.name.contains(searchQuery, ignoreCase = true) ||
                    it.course.contains(searchQuery, ignoreCase = true) ||
                    it.turno.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(modifier = modifier.fillMaxSize().background(WifColors.Background)) {
        WifTopBar(
            subtitleTag = currentUser.roleAndTurmaHeader,
            title = "Minhas turmas",
            showBell = false
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("classes-list"),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = WifColors.Surface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, WifColors.CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = if (currentUser.role == UserRole.CAE) "SEU CAMPUS" else "SEU CURSO",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = WifColors.IfspGreen
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = currentUser.course,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = WifColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${activeTurmas.size} turmas ativas • $totalStudents estudantes",
                            fontSize = 13.sp,
                            color = WifColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Turmas do seu acesso",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WifColors.TextMuted
                            )
                            if (canManage) {
                                Button(
                                    onClick = onNewTurmaClick,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = WifColors.IfspGreen,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(
                                        horizontal = 14.dp,
                                        vertical = 6.dp
                                    )
                                ) {
                                    Text(
                                        text = "+ Nova turma",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                WifSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Buscar turma"
                )
            }

            if (filteredTurmas.isEmpty()) item {
                EmptyState(
                    "Nenhuma turma encontrada",
                    "Busque pelo nome, curso ou turno."
                ) { searchQuery = "" }
            }

            items(filteredTurmas, key = { it.id }) { turma ->
                TurmaCard(
                    turma = turma,
                    canManage = canManage,
                    onClick = { onManageTurmaClick(turma) }
                )
            }
        }
    }
}

@Composable
private fun TurmaCard(turma: Turma, canManage: Boolean, onClick: () -> Unit) {
    val (pillBg, pillText) = when (turma.status) {
        TurmaStatus.ATIVA -> WifColors.GreenBadgeBg to WifColors.GreenBadgeText
        TurmaStatus.INATIVA -> WifColors.AmberBg to WifColors.AmberText
        TurmaStatus.CONCLUIDA -> WifColors.BlueBg to WifColors.BlueText
    }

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
                Text(
                    text = turma.name,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = WifColors.TextPrimary,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                StatusPill(
                    text = turma.status.label,
                    backgroundColor = pillBg,
                    textColor = pillText
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${turma.semestre} • ${turma.turno}",
                fontSize = 13.sp,
                color = WifColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${turma.studentCount} ${if (turma.studentCount == 1) "estudante" else "estudantes"}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = WifColors.TextMuted
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Ver detalhes",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = WifColors.IfspGreen
                    )
                    ClickableRowArrow()
                }
            }
        }
    }
}
