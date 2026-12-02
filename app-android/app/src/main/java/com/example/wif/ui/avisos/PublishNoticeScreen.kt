package com.example.wif.ui.avisos

import com.example.wif.ui.components.DateTimeField
import com.example.wif.ui.components.dateInputDigits
import com.example.wif.ui.components.dateInputToIso
import com.example.wif.ui.components.timeInputToLabel
import com.example.wif.ui.components.displayNoticeDate
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.example.wif.ui.components.WifIcons
import com.example.wif.ui.theme.WifColors
import com.example.wif.ui.components.FeaturePage
import com.example.wif.ui.components.RecordCard
import com.example.wif.ui.components.SectionTitle
import com.example.wif.ui.components.SelectionCard
import com.example.wif.ui.components.IconTile
import com.example.wif.ui.components.InfoNote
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
import com.example.wif.domain.model.Notice
import com.example.wif.domain.model.NoticeStatus
import com.example.wif.domain.model.Turma
import com.example.wif.domain.model.WifUser
import com.example.wif.ui.components.WifDropdownField
import com.example.wif.domain.avisos.NoticeEvent

@Composable
fun PublishNoticeScreen(
    currentUser: WifUser,
    turmas: List<Turma>,
    editingNotice: Notice?,
    onBack: () -> Unit,
    onSaveNotice: (Notice) -> Unit,
    onDeleteNotice: (String, String) -> Unit,
    relatedNotices: List<Notice> = emptyList()
) {
    val context = LocalContext.current
    var title by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.title.orEmpty()) }
    var message by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.message.orEmpty()) }
    var targetIds by rememberSaveable(editingNotice?.id) {
        mutableStateOf(
            editingNotice?.targetTurmaIds?.toList() ?: listOfNotNull(turmas.firstOrNull()?.id)
        )
    }
    var event by rememberSaveable(editingNotice?.id) {
        mutableStateOf(
            editingNotice?.event ?: "NONE"
        )
    }
    var date by rememberSaveable(editingNotice?.id) { mutableStateOf(dateInputDigits(editingNotice?.eventDateLabel.orEmpty())) }
    var time by rememberSaveable(editingNotice?.id) {
        mutableStateOf(
            editingNotice?.eventTimeLabel.orEmpty().filter { it in '0'..'9' })
    }
    var replacesId by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.replacesNoticeId) }
    var attachmentUri by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.attachmentUri) }
    var attachmentName by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.attachmentName) }
    var notify by rememberSaveable(editingNotice?.id) {
        mutableStateOf(
            editingNotice?.notifyRecipients ?: true
        )
    }
    var cancelling by remember { mutableStateOf(false) }
    var reason by remember { mutableStateOf("") }
    var fileError by remember { mutableStateOf<String?>(null) }
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri != null) {
                val name = runCatching {
                    context.contentResolver.query(
                        uri,
                        arrayOf(OpenableColumns.DISPLAY_NAME),
                        null,
                        null,
                        null
                    )?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
                }.getOrNull()
                if (name == null) fileError = "Não foi possível ler o anexo." else {
                    attachmentUri = uri.toString(); attachmentName = name.take(120); fileError =
                        null
                }
            }
        }

    fun submit(status: NoticeStatus) {
        onSaveNotice(
            Notice(
                id = editingNotice?.id.orEmpty(),
                title = title,
                message = message,
                category = editingNotice?.category
                    ?: com.example.wif.domain.model.NoticeCategory.ACADEMICO,
                authorId = currentUser.id,
                authorName = currentUser.name,
                authorRoleLabel = currentUser.role.displayName,
                targetTurmaId = targetIds.firstOrNull(),
                targetLabel = "",
                eventDateLabel = dateInputToIso(date).ifBlank { null },
                eventTimeLabel = timeInputToLabel(time).ifBlank { null },
                attachmentUri = attachmentUri,
                attachmentName = attachmentName,
                notifyRecipients = notify,
                status = status,
                targetTurmaIds = targetIds.toSet(),
                event = event,
                replacesNoticeId = if (event == "MAKEUP") replacesId else null
            )
        )
    }
    FeaturePage(
        if (editingNotice == null) "Novo aviso" else "Editar aviso",
        "COMUNICADOS",
        onBack
    ) {
        RecordCard {
            SectionTitle(
                "Destinatários",
                targetIds.size,
                "Selecione as turmas que receberão o aviso."
            )
            if (turmas.isEmpty()) InfoNote("Você precisa de uma turma ativa vinculada para publicar.")
            turmas.forEach { turma ->
                SelectionCard(
                    turma.name,
                    turma.course,
                    turma.id in targetIds,
                    enabled = editingNotice?.status != NoticeStatus.PUBLICADO,
                    onClick = {
                        targetIds =
                            if (turma.id in targetIds) targetIds - turma.id else targetIds + turma.id; replacesId =
                        null
                    }) {
                    Checkbox(
                        turma.id in targetIds,
                        null,
                        enabled = editingNotice?.status != NoticeStatus.PUBLICADO
                    )
                }
            }
            if (editingNotice?.status == NoticeStatus.PUBLICADO) InfoNote("Destinatários preservados desde a primeira publicação.")
        }
        RecordCard {
            SectionTitle(
                "Conteúdo do aviso",
                subtitle = "Escreva uma mensagem clara para suas turmas."
            )
            WifDropdownField(
                "Tipo de registro *",
                NoticeEvent.valueOf(event).label,
                NoticeEvent.entries.map { it.name to it.label },
                { event = it; replacesId = null })
            OutlinedTextField(
                title,
                { title = it.take(120) },
                label = { Text("Título *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("Título *")
            )
            OutlinedTextField(
                message,
                { message = it.take(5000) },
                label = { Text("Mensagem *") },
                minLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("Mensagem *")
            )
        }
        RecordCard {
            SectionTitle(
                "Data e horário",
                subtitle = if (event == "NONE") "Opcional para comunicados gerais." else "Obrigatórios para registrar a ocorrência."
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DateTimeField(
                    date,
                    { date = it },
                    "Data",
                    Modifier
                        .weight(1f)
                        .testTag("notice-date")
                )
                DateTimeField(
                    time,
                    { time = it },
                    "Horário",
                    Modifier
                        .weight(1f)
                        .testTag("notice-time"),
                    date = false
                )
            }
            if (event == "MAKEUP") {
                val absences =
                    relatedNotices.filter { it.event == "ABSENCE" && !it.cancelled && it.status == NoticeStatus.PUBLICADO && it.targetTurmaIds == targetIds.toSet() }
                WifDropdownField(
                    "Falta que será reposta *",
                    absences.firstOrNull { it.id == replacesId }?.title ?: "Selecione uma falta",
                    absences.map { it.id to "${displayNoticeDate(it.eventDateLabel.orEmpty())} • ${it.title}" },
                    { replacesId = it })
            }
            if (event != "NONE") InfoNote("Esse registro compõe o indicador declaratório do professor.")
        }
        RecordCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconTile(WifIcons.AttachFile); Column(Modifier.weight(1f)) {
                SectionTitle("Anexo"); Text(
                attachmentName ?: "PDF de até 10 MB",
                style = MaterialTheme.typography.bodyMedium,
                color = WifColors.TextSecondary
            )
            }
            }
            OutlinedButton(
                onClick = { picker.launch(arrayOf("application/pdf")) },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (attachmentUri == null) "Adicionar PDF" else "Substituir PDF") }
            if (attachmentUri != null) TextButton(onClick = {
                attachmentUri = null; attachmentName = null
            }) { Text("Remover anexo") }
            if (fileError != null) Text(fileError!!, color = WifColors.DangerText)
        }
        RecordCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconTile(WifIcons.Bell)
                Column(Modifier.weight(1f)) {
                    Text(
                        "Notificar destinatários",
                        style = MaterialTheme.typography.titleMedium
                    ); Text(
                    "Alerta local neste aparelho",
                    style = MaterialTheme.typography.labelSmall,
                    color = WifColors.TextSecondary
                )
                }
                Switch(notify, { notify = it })
            }
        }
        Button(
            onClick = { submit(NoticeStatus.PUBLICADO) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Publicar aviso") }
        if (editingNotice?.status != NoticeStatus.PUBLICADO) OutlinedButton(onClick = {
            submit(
                NoticeStatus.RASCUNHO
            )
        }, modifier = Modifier.fillMaxWidth()) { Text("Salvar como rascunho") }
        if (editingNotice != null) TextButton(
            onClick = { cancelling = true },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Cancelar comunicado", color = WifColors.DangerText) }
    }
    if (cancelling && editingNotice != null) AlertDialog(
        onDismissRequest = { cancelling = false },
        title = { Text("Cancelar comunicado?") },
        text = {
            OutlinedTextField(
                reason,
                { reason = it.take(500) },
                label = { Text("Motivo do cancelamento") })
        },
        confirmButton = {
            TextButton(onClick = {
                onDeleteNotice(
                    editingNotice.id,
                    reason
                ); cancelling = false
            }) { Text("Confirmar cancelamento") }
        },
        dismissButton = { TextButton(onClick = { cancelling = false }) { Text("Voltar") } })
}
