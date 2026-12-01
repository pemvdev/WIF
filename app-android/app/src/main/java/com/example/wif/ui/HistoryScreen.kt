package com.example.wif.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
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
import br.edu.ifsp.salto.wif.ui.components.WifDropdownField
import br.edu.ifsp.salto.wif.ui.screens.PublishNoticeScreen
import com.example.wif.domain.targets
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.TeacherNoticeHistory
import com.example.wif.domain.canViewClass
import com.example.wif.domain.canPublishTo
import com.example.wif.domain.scopedTeacherNotices
import com.example.wif.domain.noticeDate
import com.example.wif.domain.validNoticeDate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(user: User, viewModel: AppViewModel, initialTeacherId: String? = null, initialClassId: String? = null) {
    if (user.role == Role.STUDENT) { Page { Text("Alunos consultam apenas seus avisos recebidos.") }; return }
    val data by viewModel.data.collectAsStateWithLifecycle()
    var classId by rememberSaveable(user.id, initialClassId) { mutableStateOf(initialClassId) }
    var teacherId by rememberSaveable(user.id, initialTeacherId) { mutableStateOf(if (user.role == Role.TEACHER) user.id else initialTeacherId) }
    var from by rememberSaveable { mutableStateOf("") }
    var to by rememberSaveable { mutableStateOf("") }
    var dates by rememberSaveable { mutableStateOf(listOf("", "")) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var teachers by remember { mutableStateOf(emptyList<User>()) }
    var report by remember { mutableStateOf<TeacherNoticeHistory?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(data, classId, teacherId, dates) {
        try {
            teachers = viewModel.container.history.teachers(classId)
            report = teacherId?.let { viewModel.container.history.find(it, classId, dates[0], dates[1]) }
            error = null
        } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled } catch (failure: com.example.wif.domain.DomainException) { report = null; error = failure.message } catch (_: Exception) { report = null; error = "Não foi possível consultar o histórico." }
    }
    val all = if (error == null) scopedTeacherNotices(user, data, classId).filter { (dates[0].isBlank() || noticeDate(it) >= dates[0]) && (dates[1].isBlank() || noticeDate(it) <= dates[1]) } else emptyList()
    val notices = if (teacherId == null) all else report?.notices.orEmpty()
    val selected = notices.firstOrNull { it.id == selectedId }
    val editing = data.notices.firstOrNull { it.id == editingId && it.authorId == user.id }
    BackHandler(selectedId != null || editingId != null) { if (editingId != null) editingId = null else selectedId = null }
    if (editing != null) {
        PublishNoticeScreen(user.withClassInfo(data.classes), data.classes.filter { canPublishTo(user, it.id, data.classes) }.map { it.toPresentation(data.users) }, editing.toPresentation(data, user), { editingId = null }, { value -> viewModel.execute("Aviso atualizado. Versão anterior preservada.") { viewModel.container.saveNoticeForm(value); editingId = null } }, { id, reason -> viewModel.execute("Aviso cancelado.") { viewModel.container.notices.delete(id, reason); editingId = null; selectedId = null } }, relatedNotices = data.notices.filter { it.authorId == user.id }.map { it.toPresentation(data, user) })
        return
    }
    Page {
        if (selected != null) {
            TextButton(onClick = { selectedId = null }) { Text("Voltar ao histórico") }
            Heading(selected.title, "${selected.authorName} • Versão ${selected.version}")
            Text(selected.event.label)
            Text("${selected.eventDateLabel.orEmpty()} ${selected.eventTimeLabel.orEmpty()}")
            Text(selected.message)
            if (selected.cancelledAt != null) Text("Cancelado: ${selected.cancellationReason}")
            if (user.role == Role.TEACHER && selected.authorId == user.id && selected.cancelledAt == null && selected.targets().all { canPublishTo(user, it, data.classes) }) TextButton(onClick = { editingId = selected.id }) { Text("Editar comunicado") }
            if (selected.attachment != null) TextButton(onClick = { viewModel.execute { viewModel.container.noticeReader.openAttachment(selected.id) } }) { Text("Abrir PDF") }
            Heading("Destinatários da publicação")
            val allowedClasses = data.classes.filter { canViewClass(user, it) }.map { it.id }.toSet()
            selected.recipients.orEmpty().filter { user.role != Role.COORDINATOR || it.classIds.intersect(allowedClasses).isNotEmpty() }.forEach { recipient -> Text("${recipient.name} • ${if (recipient.userId in selected.readBy) selected.readAt[recipient.userId]?.let { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("pt-BR")).format(Date(it)) } ?: "Lido • horário anterior não disponível" else "Não lido"}") }
            Heading("Histórico de versões")
            if (selected.revisions.isEmpty()) Text("Nenhuma alteração registrada.")
            selected.revisions.reversed().forEach { revision -> RecordCard { Text("Versão ${revision.version} • ${revision.action}"); Text(SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("pt-BR")).format(Date(revision.changedAt))); Text(revision.snapshot.title); Text(revision.snapshot.message); Text("Registro: ${revision.snapshot.event.label} • ${revision.snapshot.eventDateLabel.orEmpty()} ${revision.snapshot.eventTimeLabel.orEmpty()}") } }
        } else {
            Heading(if (teacherId == null) "Avisos dos professores" else "Histórico de avisos", "Consulta por professor, turma e período.")
            val classes = data.classes.filter { canViewClass(user, it) || (user.role == Role.TEACHER && data.notices.any { n -> n.authorId == user.id && it.id in n.targets() }) }
            WifDropdownField("Turma", classes.firstOrNull { it.id == classId }?.name ?: "Todas as turmas autorizadas", listOf(null to "Todas as turmas autorizadas") + classes.map { it.id to it.name }, { classId = it; if (user.role != Role.TEACHER) teacherId = null })
            if (user.role != Role.TEACHER) WifDropdownField("Professor", teachers.firstOrNull { it.id == teacherId }?.name ?: "Todos os professores", listOf(null to "Todos os professores") + teachers.map { it.id to it.name }, { teacherId = it })
            OutlinedTextField(from, { from = it.take(10) }, label = { Text("De • AAAA-MM-DD") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(to, { to = it.take(10) }, label = { Text("Até • AAAA-MM-DD") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(onClick = { if ((from.isBlank() || validNoticeDate(from)) && (to.isBlank() || validNoticeDate(to)) && (from.isBlank() || to.isBlank() || from <= to)) { dates = listOf(from, to); error = null } else error = "Informe um período válido no formato AAAA-MM-DD." }) { Text("Aplicar período") }
            if (error != null) Text(error!!)
            if (teacherId != null && report != null) RecordCard {
                Heading(report!!.teacher.name)
                val metrics = report!!.attendance
                Text("Faltas informadas: ${metrics.absences}")
                Text("Aulas realizadas informadas: ${metrics.presences}")
                Text("Faltas compensadas: ${metrics.compensated} • Pendentes: ${metrics.pending}")
                Text("Frequência por avisos: ${metrics.percentage?.let { String.format(Locale.forLanguageTag("pt-BR"), "%.1f%%", it) } ?: "Sem registros"}")
                Text("Indicador declaratório, sem grade horária: (aulas realizadas + faltas repostas) ÷ (aulas realizadas + faltas informadas). Comunicados gerais e cancelados não entram no cálculo; uma reposição não aumenta a base.")
            }
            if (teacherId == null) { Heading("Professores"); teachers.forEach { teacher -> TextButton(onClick = { teacherId = teacher.id }) { Text("Ver professor: ${teacher.name}") } } }
            if (notices.isEmpty() && error == null) Text("Nenhum aviso publicado nesse filtro.")
            notices.forEach { notice -> RecordCard { Text(if (notice.cancelledAt == null) notice.title else "Cancelado • ${notice.title}"); Text("${notice.authorName} • ${notice.event.label} • ${noticeDate(notice)}"); TextButton(onClick = { selectedId = notice.id }) { Text("Abrir aviso e versões") } } }
        }
    }
}
