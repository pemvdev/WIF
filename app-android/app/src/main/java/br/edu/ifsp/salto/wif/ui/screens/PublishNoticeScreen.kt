package br.edu.ifsp.salto.wif.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import br.edu.ifsp.salto.wif.domain.model.Notice
import br.edu.ifsp.salto.wif.domain.model.NoticeStatus
import br.edu.ifsp.salto.wif.domain.model.Turma
import br.edu.ifsp.salto.wif.domain.model.WifUser
import br.edu.ifsp.salto.wif.ui.components.WifDropdownField
import com.example.wif.domain.NoticeEvent
import com.example.wif.ui.Heading
import com.example.wif.ui.Page

@Composable
fun PublishNoticeScreen(currentUser: WifUser, turmas: List<Turma>, editingNotice: Notice?, onBack: () -> Unit, onSaveNotice: (Notice) -> Unit, onDeleteNotice: (String, String) -> Unit, relatedNotices: List<Notice> = emptyList()) {
    val context = LocalContext.current
    var title by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.title.orEmpty()) }
    var message by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.message.orEmpty()) }
    var targetIds by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.targetTurmaIds?.toList() ?: listOfNotNull(turmas.firstOrNull()?.id)) }
    var event by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.event ?: "NONE") }
    var date by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.eventDateLabel.orEmpty()) }
    var time by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.eventTimeLabel.orEmpty()) }
    var replacesId by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.replacesNoticeId) }
    var attachmentUri by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.attachmentUri) }
    var attachmentName by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.attachmentName) }
    var notify by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.notifyRecipients ?: true) }
    var cancelling by remember { mutableStateOf(false) }
    var reason by remember { mutableStateOf("") }
    var fileError by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val name = runCatching { context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null } }.getOrNull()
            if (name == null) fileError = "Não foi possível ler o anexo." else { attachmentUri = uri.toString(); attachmentName = name.take(120); fileError = null }
        }
    }
    fun submit(status: NoticeStatus) {
        onSaveNotice(Notice(id = editingNotice?.id.orEmpty(), title = title, message = message, category = editingNotice?.category ?: br.edu.ifsp.salto.wif.domain.model.NoticeCategory.ACADEMICO, authorId = currentUser.id, authorName = currentUser.name, authorRoleLabel = currentUser.role.displayName, targetTurmaId = targetIds.firstOrNull(), targetLabel = "", eventDateLabel = date.ifBlank { null }, eventTimeLabel = time.ifBlank { null }, attachmentUri = attachmentUri, attachmentName = attachmentName, notifyRecipients = notify, status = status, targetTurmaIds = targetIds.toSet(), event = event, replacesNoticeId = if (event == "MAKEUP") replacesId else null))
    }
    Page {
        TextButton(onClick = onBack) { Text("Voltar") }
        Heading(if (editingNotice == null) "Novo aviso" else "Editar aviso", "Comunicados para suas turmas, sem grade horária ou curricular.")
        Text("Turmas destinatárias")
        turmas.forEach { turma -> Row {
            Checkbox(turma.id in targetIds, { checked -> targetIds = if (checked) targetIds + turma.id else targetIds - turma.id; replacesId = null }, enabled = editingNotice?.status != NoticeStatus.PUBLICADO)
            Text("${turma.name} • ${turma.course}")
        } }
        if (editingNotice?.status == NoticeStatus.PUBLICADO) Text("Os destinatários originais desta publicação são preservados.")
        WifDropdownField("Tipo de registro *", NoticeEvent.valueOf(event).label, NoticeEvent.entries.map { it.name to it.label }, { event = it; replacesId = null })
        OutlinedTextField(title, { title = it.take(120) }, label = { Text("Título *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("Título *"))
        OutlinedTextField(message, { message = it.take(5000) }, label = { Text("Mensagem *") }, minLines = 4, modifier = Modifier.fillMaxWidth().testTag("Mensagem *"))
        OutlinedTextField(date, { date = it.take(10) }, label = { Text("Data • AAAA-MM-DD") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("notice-date"))
        OutlinedTextField(time, { time = it.take(5) }, label = { Text("Horário • HH:mm") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("notice-time"))
        if (event != "NONE") Text("Data e horário são obrigatórios. Esse registro entra no indicador declaratório baseado em avisos.")
        if (event == "MAKEUP") {
            val absences = relatedNotices.filter { it.event == "ABSENCE" && !it.cancelled && it.status == NoticeStatus.PUBLICADO && it.targetTurmaIds == targetIds.toSet() }
            WifDropdownField("Falta que será reposta *", absences.firstOrNull { it.id == replacesId }?.title ?: "Selecione uma falta", absences.map { it.id to "${it.eventDateLabel} • ${it.title}" }, { replacesId = it })
        }
        TextButton(onClick = { picker.launch(arrayOf("application/pdf")) }) { Text(attachmentName ?: "Adicionar PDF de até 10 MB") }
        if (attachmentUri != null) TextButton(onClick = { attachmentUri = null; attachmentName = null }) { Text("Remover anexo") }
        if (fileError != null) Text(fileError!!)
        Row { Checkbox(notify, { notify = it }); Text("Gerar alerta local para os destinatários") }
        Button(onClick = { submit(NoticeStatus.PUBLICADO) }, modifier = Modifier.fillMaxWidth()) { Text("Publicar aviso") }
        if (editingNotice?.status != NoticeStatus.PUBLICADO) TextButton(onClick = { submit(NoticeStatus.RASCUNHO) }) { Text("Salvar como rascunho") }
        if (editingNotice != null) TextButton(onClick = { cancelling = true }) { Text("Cancelar comunicado") }
    }
    if (cancelling && editingNotice != null) AlertDialog(onDismissRequest = { cancelling = false }, title = { Text("Cancelar comunicado?") }, text = { OutlinedTextField(reason, { reason = it.take(500) }, label = { Text("Motivo do cancelamento") }) }, confirmButton = { TextButton(onClick = { onDeleteNotice(editingNotice.id, reason); cancelling = false }) { Text("Confirmar cancelamento") } }, dismissButton = { TextButton(onClick = { cancelling = false }) { Text("Voltar") } })
}
