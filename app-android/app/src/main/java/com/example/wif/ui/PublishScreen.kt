package com.example.wif.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wif.domain.Notice
import com.example.wif.domain.NoticeCategory
import com.example.wif.domain.NoticeInput
import com.example.wif.domain.PdfAttachment
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.canPublishTo

@Composable
fun PublishScreen(user: User, viewModel: AppViewModel) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    if (user.role == Role.STUDENT) { Page { Text("Alunos não podem publicar avisos.") }; return }
    if (editingId != null) {
        NoticeForm(user, data.notices.firstOrNull { it.id == editingId }, viewModel) { editingId = null }
        return
    }
    val authored = data.notices.filter { it.authorId == user.id }.sortedByDescending { it.publishedAt ?: Long.MAX_VALUE }
    Page {
        Heading("Meus avisos", "${authored.count { it.publishedAt != null }} publicados • ${authored.count { it.publishedAt == null }} rascunhos")
        Button(onClick = { editingId = "new" }) { Text("Publicar novo aviso") }
        if (authored.isEmpty()) Text("Você ainda não cadastrou avisos.")
        authored.forEach { notice ->
            Panel {
                Text(if (notice.publishedAt == null) "RASCUNHO" else "PUBLICADO • ${notice.category.label}")
                Heading(notice.title, compact = true)
                Text(notice.targetClassId?.let { id -> data.classes.firstOrNull { it.id == id }?.name } ?: "Campus")
                if (notice.publishedAt != null) {
                    val eligible = data.users.filter { it.active && it.role == Role.STUDENT && (notice.targetClassId == null || notice.targetClassId in it.classIds) }
                    Text("${eligible.count { it.id in notice.readBy }} de ${eligible.size} estudantes leram")
                }
                TextButton(onClick = { editingId = notice.id }) { Text("Editar ${notice.title}") }
            }
        }
    }
}

@Composable
private fun NoticeForm(user: User, notice: Notice?, viewModel: AppViewModel, onClose: () -> Unit) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    val available = data.classes.filter { canPublishTo(user, it.id, data.classes) }
    val options = (if (user.role == Role.CAE) listOf("campus") else emptyList()) + available.map { it.id }
    var category by rememberSaveable { mutableStateOf(notice?.category?.name ?: NoticeCategory.CLASS_CHANGE.name) }
    var target by rememberSaveable { mutableStateOf(notice?.targetClassId ?: if (notice != null) "campus" else options.firstOrNull().orEmpty()) }
    var title by rememberSaveable { mutableStateOf(notice?.title ?: "") }
    var message by rememberSaveable { mutableStateOf(notice?.message ?: "") }
    var attachmentId by rememberSaveable { mutableStateOf(notice?.attachment?.id) }
    var attachmentName by rememberSaveable { mutableStateOf(notice?.attachment?.name) }
    var attachmentSize by rememberSaveable { mutableStateOf(notice?.attachment?.size ?: 0L) }
    var notify by rememberSaveable { mutableStateOf(notice?.notifyRecipients ?: true) }
    var importing by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.execute {
            importing = true
            try {
                viewModel.container.auth.requireUser()
                val imported = viewModel.container.pdfStorage.importPdf(uri.toString())
                attachmentId = imported.id; attachmentName = imported.name; attachmentSize = imported.size
            } finally { importing = false }
        }
    }
    fun save(publish: Boolean) {
        viewModel.execute(if (publish) "Aviso publicado na demonstração. Não houve envio de notificação remota." else "Rascunho salvo.") {
            val attachment = attachmentId?.let { PdfAttachment(it, attachmentName ?: "documento.pdf", attachmentSize) }
            viewModel.container.notices.save(NoticeInput(notice?.id ?: "", NoticeCategory.valueOf(category), target.takeUnless { it == "campus" }, title, message, attachment, notify, publish))
            onClose()
        }
    }
    BackHandler { onClose() }
    Page {
        Heading(if (notice == null) "Publicar aviso" else "Editar aviso", "Informe sua comunidade. Nesta demonstração, o aviso fica apenas neste dispositivo.")
        if (options.isEmpty()) Text("Não há turmas ativas disponíveis para publicação.")
        SelectField("Categoria *", category, NoticeCategory.entries.map { it.name }, { NoticeCategory.valueOf(it).label }) { category = it }
        SelectField("Destinatários *", target, options, { id -> if (id == "campus") "Campus" else data.classes.firstOrNull { it.id == id }?.name ?: "Selecione" }) { target = it }
        Field("Título *", title, 120) { title = it }
        OutlinedTextField(value = message, onValueChange = { if (it.length <= 5000) message = it }, label = { Text("Mensagem *") }, minLines = 4, modifier = Modifier.fillMaxWidth())
        Text("${message.length}/5000 caracteres")
        TextButton(onClick = { picker.launch(arrayOf("application/pdf")) }, enabled = !importing) { Text(if (importing) "Validando PDF…" else "Adicionar anexo PDF • até 10 MB") }
        if (attachmentId != null) {
            Text("${attachmentName ?: "PDF"} • ${attachmentSize / 1024} KB")
            TextButton(onClick = { attachmentId = null; attachmentName = null; attachmentSize = 0 }) { Text("Remover anexo") }
        }
        Row { Checkbox(checked = notify, onCheckedChange = { notify = it }); Text("Notificar destinatários (simulação)") }
        Text("Envie apenas informações acadêmicas. Não inclua dados pessoais sensíveis.")
        Button(onClick = { save(true) }, enabled = !importing && options.isNotEmpty()) { Text("Publicar aviso") }
        if (notice?.publishedAt == null) TextButton(onClick = { save(false) }, enabled = !importing && options.isNotEmpty()) { Text("Salvar como rascunho") }
        TextButton(onClick = onClose) { Text("Cancelar") }
    }
}
