package br.edu.ifsp.salto.wif.ui.screens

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import br.edu.ifsp.salto.wif.domain.java.SuapCredentialsValidator
import br.edu.ifsp.salto.wif.domain.model.DisciplineGrade
import br.edu.ifsp.salto.wif.domain.model.DisciplineStatus
import br.edu.ifsp.salto.wif.domain.model.WifUser
import br.edu.ifsp.salto.wif.ui.components.ClickableRowArrow
import br.edu.ifsp.salto.wif.ui.components.KpiStatCard
import br.edu.ifsp.salto.wif.ui.components.StatusPill
import br.edu.ifsp.salto.wif.ui.components.WifIcons
import br.edu.ifsp.salto.wif.ui.components.WifTopBar
import br.edu.ifsp.salto.wif.ui.theme.WifColors

/**
 * Tela 4 do protótipo: Meu histórico ("Ver Histórico" com dados do SUAP).
 */
@Composable
fun AcademicHistoryScreen( currentUser: WifUser, allGrades: List<DisciplineGrade>, onSyncSuap: () -> Unit, modifier: Modifier = Modifier ) {
    val studentGrades = remember(allGrades, currentUser.prontuario) {
        val exact = allGrades.filter { it.studentProntuario.equals(currentUser.prontuario, ignoreCase = true) }
        exact
    }

    val semesters = remember(studentGrades) {
        studentGrades.map { it.semesterLabel }.distinct()
    }

    var selectedSemester by rememberSaveable(currentUser.prontuario, semesters) {
        mutableStateOf(semesters.firstOrNull() ?: "2026 • 2º semestre")
    }
    var showSemesterMenu by remember { mutableStateOf(false) }
    var showFullHistoryDialog by rememberSaveable(currentUser.prontuario) { mutableStateOf(false) }
    var lastSyncLabel by remember { mutableStateOf("Dados fictícios • SUAP não conectado") }

    val overallAverage = remember(studentGrades) {
        SuapCredentialsValidator.calculateAverageGrade(studentGrades.mapNotNull { it.grade })
    }
    val overallAttendance = remember(studentGrades) {
        SuapCredentialsValidator.calculateAverageAttendance(studentGrades.map { it.attendancePercent })
    }

    val semesterGrades = remember(studentGrades, selectedSemester) {
        studentGrades.filter { it.semesterLabel == selectedSemester }
    }

    Column( modifier = modifier .fillMaxSize().background(WifColors.Background) ) {
        WifTopBar( subtitleTag = currentUser.roleAndTurmaHeader, title = "Meu histórico", showBell = false )

        LazyColumn( modifier = Modifier.fillMaxSize().testTag("history-list"), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp) ) {
            item {
                Surface( color = WifColors.Surface, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, WifColors.CardBorder), modifier = Modifier.fillMaxWidth() ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        StatusPill( text = "EM CURSO", backgroundColor = WifColors.IfspGreenSoft, textColor = WifColors.IfspGreen )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text( text = currentUser.course, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = WifColors.TextPrimary )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text( text = "${currentUser.name} • ${currentUser.prontuario}", fontSize = 13.sp, color = WifColors.TextSecondary )
                        Text( text = "Ingresso em ${currentUser.ingressoAno ?: 2024} • ${currentUser.turno ?: "Noturno"}", fontSize = 12.sp, color = WifColors.TextMuted )
                    }
                }
            }

            item {
                Row( modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp) ) {
                    KpiStatCard(
                        value = if (studentGrades.any { it.grade != null }) SuapCredentialsValidator.formatGradePtBr(overallAverage) else "—",
                        label = "Média geral",
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard( value = "$overallAttendance%", label = "Frequência", modifier = Modifier.weight(1f) )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { showSemesterMenu = true }
                        .heightIn(min = 48.dp).padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text( text = selectedSemester, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WifColors.TextPrimary )
                    ClickableRowArrow()

                    DropdownMenu(
                        expanded = showSemesterMenu,
                        onDismissRequest = { showSemesterMenu = false }
                    ) {
                        semesters.forEach { sem ->
                            DropdownMenuItem(
                                text = { Text(sem) },
                                onClick = {
                                    selectedSemester = sem
                                    showSemesterMenu = false
                                }
                            )
                        }
                    }
                }
            }

            items(semesterGrades, key = { it.id }) { item ->
                DisciplineCard(item)
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = { showFullHistoryDialog = true },
                    colors = ButtonDefaults.buttonColors( containerColor = WifColors.IfspGreen, contentColor = Color.White ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    Text( text = "Consultar histórico completo", fontSize = 15.sp, fontWeight = FontWeight.SemiBold )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable {
                            onSyncSuap()
                            lastSyncLabel = "Integração SUAP pendente"
                        }
                        .heightIn(min = 48.dp).padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon( imageVector = WifIcons.Sync, contentDescription = "Sincronizar SUAP", tint = WifColors.IfspGreen, modifier = Modifier.size(15.dp) )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text( text = lastSyncLabel, fontSize = 12.sp, color = WifColors.TextMuted )
                }
            }
        }
    }

    if (showFullHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showFullHistoryDialog = false },
            title = {
                Text( text = "Histórico completo • ${currentUser.prontuario}", fontWeight = FontWeight.Bold, fontSize = 18.sp )
            },
            text = {
                Column(modifier = Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text( text = "Dados fictícios de demonstração. O SUAP será a fonte oficial após homologação.", fontSize = 12.sp, color = WifColors.TextSecondary )
                    studentGrades.forEach { g ->
                        Row( modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text( text = g.disciplineName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = WifColors.TextPrimary )
                                Text( text = "${g.semesterLabel} • ${g.teacherName}", fontSize = 12.sp, color = WifColors.TextMuted )
                            }
                            Text( text = "${g.grade?.let { SuapCredentialsValidator.formatGradePtBr(it) } ?: "Não disponível"} • ${g.attendancePercent}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WifColors.IfspGreen )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFullHistoryDialog = false }) {
                    Text("Fechar", color = WifColors.IfspGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun DisciplineCard(item: DisciplineGrade) {
    val (pillBg, pillText) = when (item.status) {
        DisciplineStatus.APROVADO -> WifColors.GreenBadgeBg to WifColors.GreenBadgeText
        DisciplineStatus.EM_CURSO -> WifColors.BlueBg to WifColors.BlueText
        DisciplineStatus.REPROVADO -> WifColors.DangerBg to WifColors.DangerText
    }

    Surface( color = WifColors.Surface, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, WifColors.CardBorder), modifier = Modifier.fillMaxWidth() ) {
        Row( modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text( text = item.disciplineName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = WifColors.TextPrimary )
                Spacer(modifier = Modifier.height(3.dp))
                Text( text = "Nota ${item.grade?.let { SuapCredentialsValidator.formatGradePtBr(it) } ?: "Não disponível"} • Freq. ${item.attendancePercent}%", fontSize = 13.sp, color = WifColors.TextSecondary )
            }
            StatusPill( text = item.status.label, backgroundColor = pillBg, textColor = pillText )
        }
    }
}
