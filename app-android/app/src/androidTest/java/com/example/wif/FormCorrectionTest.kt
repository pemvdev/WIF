package com.example.wif

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.wif.domain.DemoData
import com.example.wif.ui.usuarios.UserEditor
import com.example.wif.ui.components.DateTimeField
import com.example.wif.ui.theme.WIFTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FormCorrectionTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun caeCanResetPasswordWithoutSubmittingOtherFields() {
        val data = DemoData()
        var submitted: String? = null
        compose.setContent {
            WIFTheme {
                UserEditor(
                    data.users.first { it.id == "teacher" },
                    data.classes,
                    {},
                    passwordEnabled = true,
                    onResetPassword = {
                        submitted = it
                    }) { _, _ -> error("O cadastro não deve ser enviado pela ação de senha") }
            }
        }
        compose.onNodeWithText("Alterar senha").performScrollTo().performClick()
        compose.onNodeWithText("A senha deve ter de 8 a 128 caracteres.").assertExists()
        compose.onNodeWithTag("user-password").performScrollTo().performTextInput("SenhaNova2026")
        compose.onNodeWithText("Alterar senha").performScrollTo().performClick()
        compose.runOnIdle { assertEquals("SenhaNova2026", submitted) }
    }

    @Test
    fun dateInsertsBrazilianSeparatorsWhileTypingOnlyDigits() {
        compose.setContent {
            var value by remember { mutableStateOf("") }
            WIFTheme {
                DateTimeField(
                    value,
                    { value = it },
                    "Data",
                    Modifier.testTag("masked-date")
                )
            }
        }
        compose.onNodeWithTag("masked-date").performTextInput("02122026")
        compose.onNodeWithTag("masked-date").assertTextContains("02/12/2026")
    }

    @Test
    fun timeInsertsColonWhileTypingOnlyDigits() {
        compose.setContent {
            var value by remember { mutableStateOf("") }
            WIFTheme {
                DateTimeField(
                    value,
                    { value = it },
                    "Horário",
                    Modifier.testTag("masked-time"),
                    date = false
                )
            }
        }
        compose.onNodeWithTag("masked-time").performTextInput("1430")
        compose.onNodeWithTag("masked-time").assertTextContains("14:30")
    }
}
