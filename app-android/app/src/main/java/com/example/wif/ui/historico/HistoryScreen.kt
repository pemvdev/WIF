package com.example.wif.ui.historico

import com.example.wif.ui.avisos.toPresentation
import com.example.wif.ui.turmas.toPresentation
import com.example.wif.ui.AppViewModel
import com.example.wif.ui.avisos.saveNoticeForm
import com.example.wif.ui.components.FeaturePage
import com.example.wif.ui.components.IconTile
import com.example.wif.ui.components.InfoNote
import com.example.wif.ui.components.Page
import com.example.wif.ui.components.PersonAvatar
import com.example.wif.ui.components.PersonCard
import com.example.wif.ui.components.QuietState
import com.example.wif.ui.components.RecordCard
import com.example.wif.ui.components.SectionTitle
import com.example.wif.ui.turmas.withClassInfo

import com.example.wif.ui.components.displayNoticeDate
import com.example.wif.ui.components.DateTimeField
import com.example.wif.ui.components.dateInputToIso
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.example.wif.ui.components.WifIcons
import com.example.wif.ui.components.StatusPill
import com.example.wif.ui.theme.WifColors
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wif.ui.components.WifDropdownField
import com.example.wif.ui.avisos.PublishNoticeScreen
import com.example.wif.domain.avisos.targets
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.historico.TeacherNoticeHistory
import com.example.wif.domain.turmas.canViewClass
import com.example.wif.domain.avisos.canPublishTo
import com.example.wif.domain.historico.scopedTeacherNotices
import com.example.wif.domain.historico.noticeDate
import com.example.wif.domain.avisos.validNoticeDate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    user: User,
    viewModel: AppViewModel,
    initialTeacherId: String? = null,
    initialClassId: String? = null
) {
    if (user.role == Role.STUDENT) {
        Page { Text("Alunos consultam apenas seus avisos recebidos.") }; return
    }
    val data by viewModel.data.collectAsStateWithLifecycle()
    var classId by rememberSaveable(user.id, initialClassId) { mutableStateOf(initialClassId) }
    var teacherId by rememberSaveable(
        user.id,
        initialTeacherId
    ) { mutableStateOf(if (user.role == Role.TEACHER) user.id else initialTeacherId) }
    var from by rememberSaveable { mutableStateOf("") }
    var to by rememberSaveable { mutableStateOf("") }
    var dates by rememberSaveable { mutableStateOf(listOf("", "")) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var teachers by remember { mutableStateOf(emptyList<User>()) }
    var report by remember { mutableStateOf<TeacherNoticeHistory?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var showRecipients by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(data, classId, teacherId, dates) {
        try {
            teachers = viewModel.container.history.teachers(classId)
            report =
                teacherId?.let { viewModel.container.history.find(it, classId, dates[0], dates[1]) }
            error = null
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (failure: com.example.wif.domain.DomainException) {
            report = null; error = failure.message
        } catch (_: Exception) {
            report = null; error = "Não foi possível consultar o histórico."
        }
    }
    val all = if (error == null) scopedTeacherNotices(
        user,
        data,
        classId
    ).filter {
        (dates[0].isBlank() || noticeDate(it) >= dates[0]) && (dates[1].isBlank() || noticeDate(
            it
        ) <= dates[1])
    } else emptyList()
    val notices = if (teacherId == null) all else report?.notices.orEmpty()
    val selected = notices.firstOrNull { it.id == selectedId }
    val editing = data.notices.firstOrNull { it.id == editingId && it.authorId == user.id }
    BackHandler(selectedId != null || editingId != null) {
        if (editingId != null) editingId = null else selectedId = null
    }
    if (editing != null) {
        PublishNoticeScreen(
            user.withClassInfo(data.classes),
            data.classes.filter { canPublishTo(user, it.id, data.classes) }
                .map { it.toPresentation(data.users) },
            editing.toPresentation(data, user),
            { editingId = null },
            { value ->
                viewModel.execute("Aviso atualizado. Versão anterior preservada.") {
                    viewModel.container.saveNoticeForm(value); editingId = null
                }
            },
            { id, reason ->
                viewModel.execute("Aviso cancelado.") {
                    viewModel.container.notices.delete(
                        id,
                        reason
                    ); editingId = null; selectedId = null
                }
            },
            relatedNotices = data.notices.filter { it.authorId == user.id }
                .map { it.toPresentation(data, user) })
        return
    }
    FeaturePage(
        if (selected != null) "Detalhes do aviso" else if (teacherId == null) "Avisos dos professores" else "Histórico de avisos",
        "COMUNICADOS",
        if (selected != null) ({ selectedId = null }) else null
    ) {
        if (selected != null) {
            RecordCard {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        selected.event.label,
                        selected.event.background(),
                        selected.event.accent()
                    )
                    Text(
                        "Versão ${selected.version}",
                        style = MaterialTheme.typography.labelMedium,
                        color = WifColors.TextSecondary
                    )
                }
                Text(selected.title, style = MaterialTheme.typography.headlineMedium)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PersonAvatar(selected.authorName.orEmpty())
                    Column {
                        Text(
                            selected.authorName.orEmpty(),
                            style = MaterialTheme.typography.titleMedium
                        ); Text(
                        "${displayNoticeDate(noticeDate(selected))} ${selected.eventTimeLabel.orEmpty()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = WifColors.TextSecondary
                    )
                    }
                }
                HorizontalDivider(color = WifColors.CardBorder)
                Text(selected.message, style = MaterialTheme.typography.bodyLarge)
                if (selected.cancelledAt != null) InfoNote(
                    "Cancelado: ${selected.cancellationReason}",
                    warning = true
                )
                if (user.role == Role.TEACHER && selected.authorId == user.id && selected.cancelledAt == null && selected.targets()
                        .all { canPublishTo(user, it, data.classes) }
                ) Button(
                    onClick = { editingId = selected.id },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Editar comunicado") }
                if (selected.attachment != null) OutlinedButton(onClick = {
                    viewModel.execute {
                        viewModel.container.noticeReader.openAttachment(
                            selected.id
                        )
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Abrir PDF") }
            }
            val allowedClasses =
                data.classes.filter { canViewClass(user, it) }.map { it.id }.toSet()
            val recipients = selected.recipients.orEmpty().filter {
                user.role != Role.COORDINATOR || it.classIds.intersect(allowedClasses).isNotEmpty()
            }
            val read = recipients.count { it.userId in selected.readBy }
            RecordCard {
                SectionTitle("Leitura do comunicado", recipients.size)
                Text(
                    "$read de ${recipients.size} destinatários confirmaram",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WifColors.TextSecondary
                )
                if (recipients.isNotEmpty()) androidx.compose.material3.LinearProgressIndicator(
                    progress = { read.toFloat() / recipients.size },
                    modifier = Modifier.fillMaxWidth(),
                    color = WifColors.IfspGreen,
                    trackColor = WifColors.IfspGreenSoft
                )
                TextButton(onClick = {
                    showRecipients = !showRecipients
                }) { Text(if (showRecipients) "Ocultar destinatários" else "Ver destinatários") }
                if (showRecipients) recipients.forEach { recipient ->
                    HorizontalDivider(color = WifColors.CardBorder)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PersonAvatar(recipient.name)
                        Column(Modifier.weight(1f)) {
                            Text(recipient.name, style = MaterialTheme.typography.titleMedium)
                            Text(if (recipient.userId in selected.readBy) selected.readAt[recipient.userId]?.let {
                                SimpleDateFormat(
                                    "dd/MM/yyyy HH:mm",
                                    Locale.forLanguageTag("pt-BR")
                                ).format(Date(it))
                            }
                                ?: "Lido • horário não disponível" else "Ainda não confirmou a leitura",
                                style = MaterialTheme.typography.labelSmall,
                                color = WifColors.TextSecondary)
                        }
                        StatusPill(
                            if (recipient.userId in selected.readBy) "Lido" else "Pendente",
                            if (recipient.userId in selected.readBy) WifColors.IfspGreenSoft else WifColors.AmberBg,
                            if (recipient.userId in selected.readBy) WifColors.IfspGreen else WifColors.AmberText
                        )
                    }
                }
            }
            SectionTitle("Histórico de versões", selected.revisions.size)
            if (selected.revisions.isEmpty()) QuietState(
                "Versão original",
                "Este comunicado ainda não foi alterado."
            )
            selected.revisions.reversed().forEach { revision ->
                RecordCard {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconTile(WifIcons.Sync); Column {
                        Text(
                            "Versão ${revision.version} • ${revision.action}",
                            style = MaterialTheme.typography.titleMedium
                        ); Text(
                        SimpleDateFormat(
                            "dd/MM/yyyy HH:mm",
                            Locale.forLanguageTag("pt-BR")
                        ).format(Date(revision.changedAt)),
                        style = MaterialTheme.typography.labelSmall,
                        color = WifColors.TextSecondary
                    )
                    }
                    }
                    Text(revision.snapshot.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        revision.snapshot.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WifColors.TextSecondary
                    )
                    StatusPill(
                        revision.snapshot.event.label,
                        revision.snapshot.event.background(),
                        revision.snapshot.event.accent()
                    )
                    if (!revision.snapshot.eventDateLabel.isNullOrBlank() || !revision.snapshot.eventTimeLabel.isNullOrBlank()) Text(
                        "${displayNoticeDate(revision.snapshot.eventDateLabel.orEmpty())} ${revision.snapshot.eventTimeLabel.orEmpty()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = WifColors.TextSecondary
                    )
                }
            }
        } else {
            val classes = data.classes.filter {
                canViewClass(
                    user,
                    it
                ) || (user.role == Role.TEACHER && data.notices.any { n -> n.authorId == user.id && it.id in n.targets() })
            }
            RecordCard {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        SectionTitle("Filtrar avisos"); Text(
                        classes.firstOrNull { it.id == classId }?.name
                            ?: "Todas as turmas autorizadas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WifColors.TextSecondary
                    )
                    }
                    TextButton(onClick = {
                        showFilters = !showFilters
                    }) { Text(if (showFilters) "Recolher" else "Filtros") }
                }
                if (showFilters) {
                    WifDropdownField(
                        "Turma",
                        classes.firstOrNull { it.id == classId }?.name
                            ?: "Todas as turmas autorizadas",
                        listOf(null to "Todas as turmas autorizadas") + classes.map { it.id to it.name },
                        { classId = it; if (user.role != Role.TEACHER) teacherId = null })
                    if (user.role != Role.TEACHER) WifDropdownField(
                        "Professor",
                        teachers.firstOrNull { it.id == teacherId }?.name ?: "Todos os professores",
                        listOf(null to "Todos os professores") + teachers.map { it.id to it.name },
                        { teacherId = it })
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DateTimeField(from, { from = it }, "De", Modifier.weight(1f))
                        DateTimeField(to, { to = it }, "Até", Modifier.weight(1f))
                    }
                    Button(onClick = {
                        val start = dateInputToIso(from);
                        val end =
                            dateInputToIso(to); if ((start.isBlank() || validNoticeDate(start)) && (end.isBlank() || validNoticeDate(
                            end
                        )) && (start.isBlank() || end.isBlank() || start <= end)
                    ) {
                        dates = listOf(start, end); error = null; showFilters = false
                    } else error = "Informe um período válido no formato DD/MM/AAAA."
                    }, modifier = Modifier.fillMaxWidth()) { Text("Aplicar período") }
                }
                if (showFilters && (classId != null || (user.role != Role.TEACHER && teacherId != null) || dates.any { it.isNotBlank() })) TextButton(
                    onClick = {
                        classId = null; teacherId =
                        if (user.role == Role.TEACHER) user.id else null; from = ""; to =
                        ""; dates = listOf("", ""); error = null
                    }) { Text("Limpar filtros") }
                if (dates.any { it.isNotBlank() }) Text(
                    "${displayNoticeDate(dates[0]).ifBlank { "Início" }} → ${
                        displayNoticeDate(
                            dates[1]
                        ).ifBlank { "Sem limite" }
                    }", style = MaterialTheme.typography.labelMedium, color = WifColors.IfspGreen
                )
                if (error != null) Text(
                    error!!,
                    color = WifColors.DangerText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (teacherId != null && report != null) TeacherMetrics(report!!)
            if (teacherId == null) {
                SectionTitle("Professores", teachers.size)
                teachers.forEach { teacher ->
                    PersonCard(
                        teacher.name,
                        "Histórico de comunicados",
                        teacher.active,
                        "Ver professor: ${teacher.name}"
                    ) { teacherId = teacher.id }
                }
            }
            SectionTitle("Comunicados", notices.size)
            if (notices.isEmpty() && error == null) QuietState(
                "Nenhum aviso neste período",
                "Ajuste os filtros ou consulte outro professor."
            )
            notices.forEach { notice -> HistoryNoticeCard(notice) { selectedId = notice.id } }
        }
    }
}
