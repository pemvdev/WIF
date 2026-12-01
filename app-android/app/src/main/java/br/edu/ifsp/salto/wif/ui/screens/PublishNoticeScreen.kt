package br.edu.ifsp.salto.wif.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifsp.salto.wif.domain.java.LgpdComplianceHelper
import br.edu.ifsp.salto.wif.domain.model.Notice
import br.edu.ifsp.salto.wif.domain.model.NoticeCategory
import br.edu.ifsp.salto.wif.domain.model.NoticeStatus
import br.edu.ifsp.salto.wif.domain.model.Turma
import br.edu.ifsp.salto.wif.domain.model.WifUser
import br.edu.ifsp.salto.wif.ui.components.LgpdNoticeBanner
import br.edu.ifsp.salto.wif.ui.components.WifDropdownField
import br.edu.ifsp.salto.wif.ui.components.WifIcons
import br.edu.ifsp.salto.wif.ui.components.WifTopBar
import br.edu.ifsp.salto.wif.ui.theme.WifColors

private const val MAX_PDF_BYTES = 10L * 1024L * 1024L

/**
 * Tela 6 do protótipo: Publicar aviso ("NOVO COMUNICADO" / "Publicar aviso").
 */
@Composable
fun PublishNoticeScreen(
    currentUser: WifUser,
    turmas: List<Turma>,
    editingNotice: Notice?,
    onBack: () -> Unit,
    onSaveNotice: (Notice) -> Unit,
    onDeleteNotice: (String) -> Unit
) {
    val context = LocalContext.current

    var selectedCategory by rememberSaveable(editingNotice?.id) {
        mutableStateOf(editingNotice?.category ?: NoticeCategory.ALTERACAO_AULA)
    }

    val audienceOptions: List<Pair<Turma?, String>> = remember(turmas) {
        turmas.map { it to it.displayAudience } + (if (currentUser.role == br.edu.ifsp.salto.wif.domain.model.UserRole.CAE) listOf(null to "Campus Salto • Todos os cursos") else emptyList())
    }

    var selectedTurmaId by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.targetTurmaId ?: if (editingNotice == null) turmas.firstOrNull()?.id else null) }
    val selectedTurma = turmas.firstOrNull { it.id == selectedTurmaId }

    var title by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.title ?: "") }
    var message by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.message ?: "") }
    var subjectName by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.subjectName ?: "") }
    var eventDateLabel by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.eventDateLabel ?: "") }
    var eventTimeLabel by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.eventTimeLabel ?: "") }

    var attachmentName by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.attachmentName) }
    var attachmentUri by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.attachmentUri) }
    var attachmentSizeBytes by rememberSaveable(editingNotice?.id) { mutableStateOf(editingNotice?.attachmentSizeBytes) }
    var attachmentError by remember { mutableStateOf<String?>(null) }

    var notifyRecipients by rememberSaveable(editingNotice?.id) {
        mutableStateOf(editingNotice?.notifyRecipients ?: true)
    }
    var formError by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    val lgpdCheck = remember(title, message) {
        LgpdComplianceHelper.inspectNoticeContent(title, message)
    }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val metadata = readUriMetadata(context, uri)
            val size = metadata.second
            if (size != null && size > MAX_PDF_BYTES) {
                attachmentError = "O arquivo selecionado excede o limite de 10 MB."
            } else {
                attachmentUri = uri.toString()
                attachmentName = metadata.first
                attachmentSizeBytes = size
                attachmentError = null
            }
        }
    }

    fun submit(status: NoticeStatus) {
        when {
            title.isBlank() -> formError = "Informe o título do comunicado."
            message.isBlank() && status == NoticeStatus.PUBLICADO -> formError = "Escreva a mensagem do comunicado."
            else -> {
                val target = selectedTurma
                val targetLabel = target?.displayAudience ?: "Campus Salto • Todos os cursos"
                val recipientsCount = target?.studentCount ?: 0

                onSaveNotice(
                    Notice(
                        id = editingNotice?.id ?: "",
                        title = title.trim(),
                        message = message.trim(),
                        category = selectedCategory,
                        authorId = editingNotice?.authorId ?: currentUser.id,
                        authorName = editingNotice?.authorName ?: currentUser.name,
                        authorRoleLabel = editingNotice?.authorRoleLabel ?: currentUser.role.displayName,
                        targetTurmaId = target?.id,
                        targetLabel = targetLabel,
                        subjectName = subjectName.ifBlank { null },
                        eventDateLabel = eventDateLabel.ifBlank { null },
                        eventTimeLabel = eventTimeLabel.ifBlank { null },
                        attachmentName = attachmentName,
                        attachmentUri = attachmentUri,
                        attachmentSizeBytes = attachmentSizeBytes,
                        notifyRecipients = notifyRecipients,
                        status = status,
                        publishedAtMillis = System.currentTimeMillis(),
                        readCount = editingNotice?.readCount ?: 0,
                        totalRecipients = recipientsCount
                    )
                )
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(WifColors.Background)
    ) {
        WifTopBar(
            subtitleTag = if (editingNotice == null) "NOVO COMUNICADO" else "EDITAR COMUNICADO",
            title = if (editingNotice == null) "Publicar aviso" else "Editar aviso",
            showBack = true,
            onBackClick = onBack,
            showBell = false
        )

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(
                    text = "Informe sua comunidade",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = WifColors.TextPrimary
                )
                Text(
                    text = "O aviso ficará disponível nesta demonstração local.",
                    fontSize = 13.sp,
                    color = WifColors.TextSecondary
                )
            }

            WifDropdownField(
                label = "Categoria *",
                selectedLabel = selectedCategory.formLabel,
                options = NoticeCategory.entries.map { it to it.formLabel },
                onOptionSelected = { selectedCategory = it }
            )

            WifDropdownField(
                label = "Destinatários *",
                selectedLabel = selectedTurma?.displayAudience ?: "Campus Salto • Todos os cursos",
                options = audienceOptions,
                onOptionSelected = { selectedTurmaId = it?.id }
            )

            LabeledTextField(
                label = "Título *",
                value = title,
                onValueChange = {
                    title = it
                    formError = null
                },
                placeholder = "Ex.: Aula de Banco de Dados transferida"
            )

            LabeledTextField(
                label = "Mensagem *",
                value = message,
                onValueChange = {
                    message = it
                    formError = null
                },
                placeholder = "Descreva as orientações acadêmicas...",
                minLines = 4,
                singleLine = false
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LabeledTextField(
                    label = "Data (opcional)",
                    value = eventDateLabel,
                    onValueChange = { eventDateLabel = it },
                    placeholder = "Ex.: 25 de novembro",
                    modifier = Modifier.weight(1f)
                )
                LabeledTextField(
                    label = "Horário (opcional)",
                    value = eventTimeLabel,
                    onValueChange = { eventTimeLabel = it },
                    placeholder = "Ex.: 19h às 20h40",
                    modifier = Modifier.weight(1f)
                )
            }

            LabeledTextField(
                label = "Disciplina / Local (opcional)",
                value = subjectName,
                onValueChange = { subjectName = it },
                placeholder = "Ex.: Banco de Dados II • Laboratório 3"
            )

            // Anexo PDF até 10 MB
            Surface(
                color = WifColors.Surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, WifColors.CardBorder),
                modifier = Modifier.fillMaxWidth().clickable { pdfPicker.launch(arrayOf("application/pdf")) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = WifIcons.AttachFile,
                            contentDescription = null,
                            tint = WifColors.IfspGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = attachmentName ?: "Adicionar anexo",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = WifColors.TextPrimary
                        )
                    }
                    if (attachmentName != null) {
                        Text(
                            text = "Remover",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = WifColors.DangerText,
                            modifier = Modifier.clickable {
                                attachmentName = null
                                attachmentUri = null
                                attachmentSizeBytes = null
                            }
                        )
                    } else {
                        Text(
                            text = "PDF até 10 MB",
                            fontSize = 12.sp,
                            color = WifColors.TextMuted
                        )
                    }
                }
            }

            if (!attachmentError.isNullOrBlank()) {
                Text(
                    text = attachmentError!!,
                    color = WifColors.DangerText,
                    fontSize = 12.sp
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().clickable { notifyRecipients = !notifyRecipients }
            ) {
                Checkbox(
                    checked = notifyRecipients,
                    onCheckedChange = { notifyRecipients = it },
                    colors = CheckboxDefaults.colors(checkedColor = WifColors.IfspGreen)
                )
                Text(
                    text = "Notificar destinatários (simulação)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = WifColors.TextPrimary
                )
            }

            LgpdNoticeBanner(
                text = if (lgpdCheck.isCompliant) {
                    "Envie apenas informações acadêmicas. Não inclua dados pessoais sensíveis."
                } else {
                    lgpdCheck.summaryMessage
                },
                isWarning = !lgpdCheck.isCompliant
            )

            if (!formError.isNullOrBlank()) {
                Surface(
                    color = WifColors.DangerBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = formError!!,
                        color = WifColors.DangerText,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = { submit(NoticeStatus.PUBLICADO) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = WifColors.IfspGreen,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(
                    text = "Publicar aviso",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (editingNotice?.status != NoticeStatus.PUBLICADO) {
            OutlinedButton(
                onClick = { submit(NoticeStatus.RASCUNHO) },
                border = BorderStroke(1.dp, WifColors.CardBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(
                    text = "Salvar como rascunho",
                    color = WifColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            }

            if (editingNotice != null) {
                TextButton(
                    onClick = { confirmDelete = true },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = "Excluir comunicado",
                        color = WifColors.DangerText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
    if (confirmDelete && editingNotice != null) androidx.compose.material3.AlertDialog(onDismissRequest = { confirmDelete = false }, title = { Text("Excluir comunicado?") }, text = { Text("O aviso e suas confirmações de leitura serão removidos desta demonstração.") }, confirmButton = { TextButton(onClick = { confirmDelete = false; onDeleteNotice(editingNotice.id) }) { Text("Confirmar exclusão") } }, dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } })
}


private fun readUriMetadata(context: android.content.Context, uri: Uri): Pair<String, Long?> {
    var displayName = "documento.pdf"
    var sizeBytes: Long? = null
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (nameIdx >= 0) {
                displayName = cursor.getString(nameIdx) ?: displayName
            }
            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                sizeBytes = cursor.getLong(sizeIdx)
            }
        }
    }
    return displayName to sizeBytes
}
