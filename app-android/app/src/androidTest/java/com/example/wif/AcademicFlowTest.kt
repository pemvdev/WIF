package com.example.wif

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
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
        compose.onNodeWithText("Nova turma", substring = true).performClick()
        compose.onNodeWithTag("Nome da turma *").performScrollTo().performTextInput("ADS Teste")
        compose.onNodeWithText("Salvar alterações").performScrollTo().performClick()
        dismissResult()
        compose.onNodeWithText("Buscar turma").performTextInput("ADS Teste")
        compose.onNodeWithTag("classes-list").performScrollToNode(hasText("ADS Teste"))
        compose.onNode(hasText("ADS Teste") and !hasSetTextAction()).performClick()
        compose.onNodeWithText("Ativa").performScrollTo().performClick()
        compose.onNodeWithText("Inativa").performClick()
        compose.onNodeWithText("Salvar alterações").performScrollTo().performClick()
        compose.onNodeWithText("Confirmar inativação").performClick()
        dismissResult()
        compose.onNodeWithTag("classes-list").performScrollToNode(hasText("Inativa"))
        compose.onNodeWithText("Inativa").assertIsDisplayed()
    }

    @Test fun caeCreatesStudentAndFindsRegistration() {
        login("Equipe CAE")
        screenshot("usuarios")
        compose.onNode(hasText("Cadastrar usuário") and hasClickAction()).performClick()
        compose.onNodeWithTag("Nome completo *").performScrollTo().performTextInput("Estudante de Teste")
        compose.onNodeWithTag("Prontuário SUAP *").performScrollTo().performTextInput("SL7654321")
        compose.onNodeWithText("ADS 2024").performScrollTo().performClick()
        compose.onNode(hasText("Cadastrar usuário") and hasClickAction()).performScrollTo().performClick()
        dismissResult()
        compose.onNodeWithText("Nome ou prontuário").performTextInput("SL7654321")
        compose.onNodeWithTag("users-list").performScrollToNode(hasText("Estudante de Teste"))
        compose.onNodeWithText("Estudante de Teste").assertIsDisplayed()
    }

    @Test fun studentConsultsCurrentAndCompleteHistory() {
        screenshot("login")
        login("Aluno")
        screenshot("avisos")
        compose.onNodeWithText("Histórico").performClick()
        compose.onNodeWithText("Meu histórico").assertIsDisplayed()
        screenshot("historico")
        compose.onNodeWithTag("history-list").performScrollToNode(hasText("Banco de Dados II"))
        compose.onNodeWithText("Banco de Dados II").assertIsDisplayed()
        compose.onNodeWithText("Nota 8,5 • Freq. 94%").assertIsDisplayed()
        compose.onNodeWithTag("history-list").performScrollToNode(hasText("Consultar histórico completo"))
        compose.onNodeWithText("Consultar histórico completo").performClick()
        compose.onNodeWithText("Programação Orientada a Objetos").performScrollTo().assertIsDisplayed()
    }
    @Test fun studentWithoutHistoryDoesNotReceiveAnotherStudentsGrades() {
        val container = (compose.activity.application as WifApplication).container
        runBlocking { container.store.update { data -> data.copy(histories = data.histories.filterNot { it.studentId == "student" }) } }
        login("Aluno")
        compose.onNodeWithText("Histórico").performClick()
        compose.onNodeWithText("Não há histórico disponível para este estudante no seu escopo de acesso.").assertIsDisplayed()
        compose.onNodeWithText("Banco de Dados II").assertDoesNotExist()
        compose.onNodeWithText("Programação").assertDoesNotExist()
    }

}
