package br.edu.ifsp.salto.wif.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifsp.salto.wif.domain.model.WifUser
import br.edu.ifsp.salto.wif.ui.components.LgpdNoticeBanner
import br.edu.ifsp.salto.wif.ui.components.StatusPill
import br.edu.ifsp.salto.wif.ui.components.WifIcons
import br.edu.ifsp.salto.wif.ui.components.WifTopBar
import br.edu.ifsp.salto.wif.ui.theme.WifColors

@Composable
fun ProfileScreen(
    currentUser: WifUser,
    onSyncClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pushEnabled by remember { mutableStateOf(true) }
    var syncStatus by remember { mutableStateOf("Demonstração local • SUAP não conectado") }

    val initials = remember(currentUser.name) {
        currentUser.name
            .split(" ").filter { it.isNotBlank() }
            .take(2).joinToString("") { it.first().uppercase() }
            .ifBlank { "IF" }
    }

    Column(
        modifier = modifier
            .fillMaxSize().background(WifColors.Background)
    ) {
        WifTopBar(
            subtitleTag = currentUser.roleAndTurmaHeader,
            title = "Perfil",
            showBell = false
        )

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = WifColors.Surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, WifColors.CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(WifColors.IfspGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentUser.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = WifColors.TextPrimary
                        )
                        Text(
                            text = "${currentUser.prontuario} • ${currentUser.email}",
                            fontSize = 12.sp,
                            color = WifColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(
                                text = currentUser.role.displayName,
                                backgroundColor = WifColors.IfspGreenSoft,
                                textColor = WifColors.IfspGreen
                            )
                            if (!currentUser.turmaName.isNullOrBlank()) {
                                StatusPill(
                                    text = currentUser.turmaName,
                                    backgroundColor = WifColors.SurfaceMuted,
                                    textColor = WifColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                color = WifColors.Surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, WifColors.CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Notificações de avisos",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WifColors.TextPrimary
                            )
                            Text(
                                text = "Receber alertas de alterações de aula e prazos",
                                fontSize = 12.sp,
                                color = WifColors.TextSecondary
                            )
                        }
                        Switch(
                            checked = pushEnabled,
                            onCheckedChange = { pushEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = WifColors.IfspGreen
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(WifColors.SurfaceMuted).clickable {
                                onSyncClick()
                                syncStatus = "Integração SUAP pendente"
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = WifIcons.Sync,
                            contentDescription = null,
                            tint = WifColors.IfspGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sincronização institucional",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WifColors.TextPrimary
                            )
                            Text(
                                text = syncStatus,
                                fontSize = 12.sp,
                                color = WifColors.TextSecondary
                            )
                        }
                    }
                }
            }

            LgpdNoticeBanner(
                text = "WIF - WarnIF • IFSP Campus Salto. Demonstração com dados fictícios, sem integração SUAP ou web."
            )

            Button(
                onClick = onLogoutClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WifColors.DangerBg,
                    contentColor = WifColors.DangerText
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(
                    imageVector = WifIcons.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sair da conta",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
