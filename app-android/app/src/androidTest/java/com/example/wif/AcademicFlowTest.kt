package com.example.wif

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.wif.domain.DemoData
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AcademicFlowTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Before fun reset() = runBlocking<Unit> {
        val container = (compose.activity.application as WifApplication).container
        container.auth.signOut()
        container.store.update { DemoData() }
    }

    private fun login(profile: String) {
        compose.onNodeWithText("Explorar demonstração").performScrollTo().performClick()
        compose.onNodeWithText(profile).performClick()
    }

    private fun dismissResult() {
        compose.waitUntil(10000) { compose.onAllNodesWithText("Entendi").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Entendi").performClick()
    }

    private fun screenshot(name: String) {
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val directory = compose.activity.getExternalFilesDir("qa")!!
        directory.resolve("$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun caeCreatesAndDeactivatesClass() {
        login("Equipe CAE")
        compose.onNodeWithText("Turmas").performClick()
        screenshot("turmas")
        compose.onNodeWithText("Nova turma").performClick()
        compose.onNodeWithText("Nome da turma *").performTextInput("ADS Teste")
        compose.onNodeWithText("Salvar turma").performScrollTo().performClick()
        dismissResult()
        compose.onNodeWithText("Buscar turma").performTextInput("ADS Teste")
        compose.onNodeWithText("Gerenciar ADS Teste").performScrollTo().performClick()
        compose.onNodeWithText("Situação *: Ativa").performScrollTo().performClick()
        compose.onNodeWithText("Inativa").performClick()
        compose.onNodeWithText("Salvar turma").performScrollTo().performClick()
        compose.onNodeWithText("Confirmar inativação").performClick()
        dismissResult()
        compose.onNodeWithText("Análise e Desenvolvimento de Sistemas • Inativa").performScrollTo().assertIsDisplayed()
    }

    @Test fun caeCreatesStudentAndFindsRegistration() {
        login("Equipe CAE")
        screenshot("usuarios")
        compose.onNodeWithText("Cadastrar usuário").performClick()
        compose.onNodeWithText("Nome completo *").performTextInput("Estudante de Teste")
        compose.onNodeWithText("Prontuário *").performTextInput("SL7654321")
        compose.onNodeWithText("ADS 2024").performScrollTo().performClick()
        compose.onNodeWithText("Salvar usuário").performScrollTo().performClick()
        dismissResult()
        compose.onNodeWithText("Nome ou prontuário").performTextInput("SL7654321")
        compose.onNodeWithText("Estudante de Teste").performScrollTo().assertIsDisplayed()
    }

    @Test fun studentConsultsCurrentAndCompleteHistory() {
        screenshot("login")
        login("Aluno")
        screenshot("avisos")
        compose.onNodeWithText("Histórico").performClick()
        compose.onNodeWithText("Meu histórico").assertIsDisplayed()
        screenshot("historico")
        compose.onNodeWithText("Banco de Dados II").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Nota: 8,5 • Frequência: 94%").assertIsDisplayed()
        compose.onNodeWithText("Consultar histórico completo").performScrollTo().performClick()
        compose.onNodeWithText("Programação Orientada a Objetos").performScrollTo().assertIsDisplayed()
    }
}
