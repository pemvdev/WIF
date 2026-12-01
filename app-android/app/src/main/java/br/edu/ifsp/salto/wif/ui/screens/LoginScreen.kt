package br.edu.ifsp.salto.wif.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifsp.salto.wif.domain.java.SuapCredentialsValidator
import br.edu.ifsp.salto.wif.ui.components.LgpdNoticeBanner
import br.edu.ifsp.salto.wif.ui.components.WifIcons
import br.edu.ifsp.salto.wif.ui.theme.WifColors

@Composable
fun LoginScreen(
    errorMessage: String?,
    onLoginSubmit: (prontuario: String, password: String) -> Unit,
    onClearError: () -> Unit,
    demoContent: @Composable () -> Unit = {}
) {
    var prontuario by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var localValidationError by remember { mutableStateOf<String?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier.fillMaxSize().background(WifColors.IfspGreen).verticalScroll(scrollState)
    ) {
        // Cabeçalho institucional IFSP Campus Salto
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IfspWhiteBrandGrid()
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "IFSP",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "CAMPUS SALTO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.85f),
                        letterSpacing = 1.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Seu campus.\nMais conectado.",
                fontSize = 28.sp,
                lineHeight = 33.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Avisos, turmas e sua vida acadêmica em um só lugar.",
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
        }

        // Card de acesso branco
        Surface(
            color = WifColors.Surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp)
            ) {
                Text(
                    text = "Acesse sua conta",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = WifColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Use suas credenciais institucionais.",
                    fontSize = 14.sp,
                    color = WifColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Prontuário",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WifColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = prontuario,
                    onValueChange = {
                        prontuario = it.take(12)
                        localValidationError = null
                        onClearError()
                    },
                    placeholder = { Text("Ex.: SL1234567", color = WifColors.TextMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WifColors.IfspGreen,
                        unfocusedBorderColor = WifColors.CardBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Senha",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WifColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it.take(256)
                        localValidationError = null
                        onClearError()
                    },
                    placeholder = { Text("Digite sua senha SUAP", color = WifColors.TextMuted) },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) WifIcons.EyeOff else WifIcons.Eye,
                                contentDescription = "Alternar visibilidade da senha",
                                tint = WifColors.TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WifColors.IfspGreen,
                        unfocusedBorderColor = WifColors.CardBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "Esqueci minha senha",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WifColors.IfspGreen,
                        modifier = Modifier.clickable { showForgotDialog = true }
                    )
                }

                val activeError = localValidationError ?: errorMessage
                if (!activeError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = WifColors.DangerBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = activeError,
                            color = WifColors.DangerText,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        when {
                            !SuapCredentialsValidator.isValidProntuario(prontuario) -> {
                                localValidationError =
                                    "Informe um prontuário válido (ex.: SL3012456)."
                            }
                            !SuapCredentialsValidator.isValidPassword(password) -> {
                                localValidationError =
                                    "A senha institucional deve ter ao menos 4 caracteres."
                            }
                            else -> { val submitted = password; password = ""; onLoginSubmit(prontuario, submitted) }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WifColors.IfspGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(
                        text = "Entrar com conta institucional",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                LgpdNoticeBanner(
                    text = "Integração SUAP pendente. Não informe credenciais reais nesta demonstração."
                )
                demoContent()
            }
        }
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            title = { Text("Recuperação de senha SUAP", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "A integração com o SUAP ainda não está configurada. " +
                        "Para redefinir sua senha oficial, acesse suap.ifsp.edu.br > Esqueci minha senha, " +
                        "ou procure a Coordenadoria de Apoio ao Ensino (CAE) do Campus Salto."
                )
            },
            confirmButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    Text("Entendi", color = WifColors.IfspGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun IfspWhiteBrandGrid() {
    Column(
        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.14f)).padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Box(
                modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFEF4444))
            )
            WhiteGridCell()
            WhiteGridCell()
        }
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            WhiteGridCell()
            WhiteGridCell()
            Spacer(modifier = Modifier.size(8.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            WhiteGridCell()
            WhiteGridCell()
            WhiteGridCell()
        }
    }
}

@Composable
private fun WhiteGridCell() {
    Box(
        modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(Color.White)
    )
}
