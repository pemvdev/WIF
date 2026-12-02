package com.example.wif.ui.usuarios

import com.example.wif.ui.AppViewModel
import com.example.wif.ui.components.FeaturePage
import com.example.wif.ui.components.IconTile
import com.example.wif.ui.components.Page
import com.example.wif.ui.components.PersonCard
import com.example.wif.ui.components.QuietState
import com.example.wif.ui.components.RecordCard
import com.example.wif.ui.components.SectionTitle
import com.example.wif.ui.turmas.withClassInfo

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.wif.ui.components.WifIcons
import com.example.wif.ui.components.StatusPill
import com.example.wif.ui.theme.WifColors
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wif.domain.Role
import com.example.wif.domain.User
import com.example.wif.domain.turmas.courses
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UserScreen(actor: User, viewModel: AppViewModel) {
    if (actor.role != Role.CAE) {
        Page { Text("Acesso restrito à CAE.") }; return
    }
    val data by viewModel.data.collectAsStateWithLifecycle()
    var editingId by rememberSaveable(actor.id) { mutableStateOf<String?>(null) }
    var showLinks by rememberSaveable { mutableStateOf(false) }
    var pending by remember { mutableStateOf<Pair<User, String?>?>(null) }
    val editing = data.users.firstOrNull { it.id == editingId }
    fun save(value: User, password: String?) {
        viewModel.execute("Usuário salvo.") {
            viewModel.container.users.save(
                value,
                password
            ); editingId = null
        }
    }
    BackHandler(editingId != null || showLinks) {
        if (showLinks) showLinks = false else editingId = null
    }
    if (showLinks && editing != null) FeaturePage(
        "Histórico de vínculos",
        "GESTÃO DE PESSOAS",
        { showLinks = false }) {
        PersonCard(editing.name, "${editing.registration} • ${editing.role.label}", editing.active)
        val changes = data.membershipChanges.filter { it.userId == editing.id }
            .sortedByDescending { it.changedAt }
        SectionTitle("Linha do tempo", changes.size)
        if (changes.isEmpty()) QuietState(
            "Nenhuma alteração registrada",
            "As próximas transferências e mudanças de vínculo aparecerão aqui.",
            WifIcons.Sync
        )
        changes.forEach { change ->
            RecordCard {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconTile(WifIcons.Sync)
                    Column(Modifier.weight(1f)) {
                        Text(
                            change.reason,
                            style = MaterialTheme.typography.titleMedium
                        ); Text(
                        SimpleDateFormat(
                            "dd/MM/yyyy • HH:mm",
                            Locale.forLanguageTag("pt-BR")
                        ).format(Date(change.changedAt)),
                        style = MaterialTheme.typography.labelSmall,
                        color = WifColors.TextSecondary
                    )
                    }
                }
                fun labels(ids: Set<String>) =
                    ids.map { id -> data.classes.firstOrNull { it.id == id }?.name ?: id }
                        .joinToString().ifBlank { "Sem turma" }
                SectionTitle("Vínculo anterior")
                Text(change.before?.let { labels(it.classIds) } ?: "Sem cadastro",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WifColors.TextSecondary)
                HorizontalDivider(color = WifColors.CardBorder)
                SectionTitle("Novo vínculo")
                Text(labels(change.after.classIds), style = MaterialTheme.typography.bodyLarge)
                Text(
                    change.after.courseIds.mapNotNull { courses[it] }.joinToString()
                        .ifBlank { "Abrangência de campus" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = WifColors.TextSecondary
                )
                StatusPill(
                    if (change.after.active) "Ativo" else "Inativo",
                    if (change.after.active) WifColors.IfspGreenSoft else WifColors.SurfaceMuted,
                    if (change.after.active) WifColors.IfspGreen else WifColors.TextSecondary
                )
                HorizontalDivider(color = WifColors.CardBorder)
                Text(
                    "Por ${data.users.firstOrNull { it.id == change.actorId }?.name ?: change.actorId}",
                    style = MaterialTheme.typography.labelMedium,
                    color = WifColors.TextSecondary
                )
            }
        }
    } else if (editingId != null) UserEditor(
        editing,
        data.classes,
        { editingId = null },
        passwordEnabled = true,
        onHistoryClick = if (editing != null) ({ showLinks = true }) else null,
        onResetPassword = editing?.let { target ->
            { password ->
                viewModel.execute("Senha alterada com sucesso.") {
                    viewModel.container.users.resetPassword(
                        target.id,
                        password
                    ); editingId = null
                }
            }
        }) { value, password ->
        if (editing?.active == true && !value.active) pending = value to password else save(
            value,
            password
        )
    }
    else UserManagementScreen(
        actor.withClassInfo(data.classes),
        data.users.map { it.withClassInfo(data.classes) },
        { editingId = "new" },
        { editingId = it.id })
    if (pending != null) AlertDialog(
        onDismissRequest = { pending = null },
        title = { Text("Inativar usuário?") },
        text = { Text("O acesso será bloqueado e os vínculos anteriores serão preservados.") },
        confirmButton = {
            TextButton(onClick = {
                val value = pending!!; pending = null; save(value.first, value.second)
            }) { Text("Confirmar inativação") }
        },
        dismissButton = { TextButton(onClick = { pending = null }) { Text("Cancelar") } })
}
