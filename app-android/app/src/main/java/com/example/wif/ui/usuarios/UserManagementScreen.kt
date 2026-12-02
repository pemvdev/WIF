package com.example.wif.ui.usuarios

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.wif.domain.model.UserRole
import com.example.wif.domain.model.UserStatus
import com.example.wif.domain.model.WifUser
import com.example.wif.ui.components.EmptyState
import com.example.wif.ui.components.FilterChipPill
import com.example.wif.ui.components.KpiStatCard
import com.example.wif.ui.components.LgpdNoticeBanner
import com.example.wif.ui.components.StatusPill
import com.example.wif.ui.components.WifSearchField
import com.example.wif.ui.components.WifTopBar
import com.example.wif.ui.theme.WifColors

private enum class UserFilter(val label: String) {
    TODOS("Todos"),
    ALUNOS("Alunos"),
    SERVIDORES("Servidores")
}

/**
 * Tela 9 do protótipo: Gestão de usuários ("EQUIPE CAE" / "Manter Usuários").
 */
@Composable
fun UserManagementScreen(
    currentUser: WifUser,
    users: List<WifUser>,
    onNewUserClick: () -> Unit,
    onEditUserClick: (WifUser) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf(UserFilter.TODOS) }

    val activeCount = remember(users) { users.count { it.status == UserStatus.ATIVO } }

    val filteredUsers = remember(users, searchQuery, selectedFilter) {
        users.filter { user ->
            val matchesFilter = when (selectedFilter) {
                UserFilter.TODOS -> true
                UserFilter.ALUNOS -> user.role == UserRole.ALUNO
                UserFilter.SERVIDORES -> user.role != UserRole.ALUNO
            }
            val matchesQuery = searchQuery.isBlank() ||
                    user.name.contains(searchQuery, ignoreCase = true) ||
                    user.prontuario.contains(searchQuery, ignoreCase = true) ||
                    user.role.displayName.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    Column(modifier = modifier.fillMaxSize().background(WifColors.Background)) {
        WifTopBar(
            subtitleTag = currentUser.roleAndTurmaHeader,
            title = "Gestão de usuários",
            showBell = false
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("users-list"),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiStatCard(
                        value = activeCount.toString().padStart(2, '0'),
                        label = "Usuários ativos (local)",
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        value = "0${UserRole.entries.size}",
                        label = "Perfis de acesso",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Button(
                    onClick = onNewUserClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WifColors.IfspGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Cadastrar usuário",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            item {
                WifSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Nome ou prontuário"
                )
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    UserFilter.entries.forEach { filter ->
                        FilterChipPill(
                            label = filter.label,
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter }
                        )
                    }
                }
            }

            if (filteredUsers.isEmpty()) item {
                EmptyState(
                    "Nenhum usuário encontrado",
                    "Busque por nome ou prontuário ou revise o perfil selecionado."
                ) { searchQuery = ""; selectedFilter = UserFilter.TODOS }
            }

            items(filteredUsers, key = { it.id }) { user ->
                UserListCard(
                    user = user,
                    onEdit = { onEditUserClick(user) }
                )
            }

            item {
                LgpdNoticeBanner(text = "Acesso restrito à CAE. Gerencie permissões conforme sua atribuição e a LGPD.")
            }
        }
    }
}

@Composable
private fun UserListCard(user: WifUser, onEdit: () -> Unit) {
    val isActive = user.status == UserStatus.ATIVO
    Surface(
        color = WifColors.Surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, WifColors.CardBorder),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = WifColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${user.prontuario} • ${user.role.displayName}",
                    fontSize = 13.sp,
                    color = WifColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                StatusPill(
                    text = user.status.label,
                    backgroundColor = if (isActive) WifColors.GreenBadgeBg else WifColors.DangerBg,
                    textColor = if (isActive) WifColors.GreenBadgeText else WifColors.DangerText
                )
            }

            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Editar usuário",
                    tint = WifColors.TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
