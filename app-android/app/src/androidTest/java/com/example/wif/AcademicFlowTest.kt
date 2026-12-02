package com.example.wif

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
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
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun reset() = runBlocking<Unit> {
        val container = (compose.activity.application as WifApplication).container
        container.auth.signOut()
        container.store.update { DemoData() }
    }

    private fun login(profile: String) {
        compose.loginAs(profile)
    }

    private fun dismissResult() {
        compose.waitUntil(10000) {
            compose.onAllNodesWithText("Entendi").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Entendi").performClick()
    }

    private fun screenshot(name: String) {
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val directory = compose.activity.getExternalFilesDir("qa")!!
        directory.resolve("$name.png").outputStream()
            .use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun caeCreatesAndDeactivatesClass() {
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
        compose.onNodeWithText("Editar turma").performScrollTo().performClick()
        screenshot("formulario-turma")
        compose.onNodeWithText("Ativa").performScrollTo().performClick()
        compose.onNodeWithText("Inativa").performClick()
        compose.onNodeWithText("Salvar alterações").performScrollTo().performClick()
        dismissResult()
        compose.onNodeWithContentDescription("Voltar").performClick()
        compose.onNodeWithTag("classes-list").performScrollToNode(hasText("Inativa"))
        compose.onNodeWithText("Inativa").assertIsDisplayed()
    }

    @Test
    fun caeCreatesStudentAndFindsRegistration() {
        login("Equipe CAE")
        screenshot("usuarios")
        compose.onNode(hasText("Cadastrar usuário") and hasClickAction()).performClick()
        screenshot("formulario-usuario")
        compose.onNodeWithTag("Nome completo *").performScrollTo()
            .performTextInput("Estudante de Teste")
        compose.onNodeWithTag("Prontuário SUAP *").performScrollTo().performTextInput("SL7654321")
        compose.onNodeWithTag("user-password").performScrollTo().performTextInput("SenhaTeste2026")
        compose.onNodeWithText("ADS 2024", substring = true).performScrollTo().performClick()
        compose.onNode(hasText("Cadastrar usuário") and hasClickAction()).performScrollTo()
            .performClick()
        dismissResult()
        compose.onNodeWithText("Nome ou prontuário").performTextInput("SL7654321")
        compose.onNodeWithTag("users-list").performScrollToNode(hasText("Estudante de Teste"))
        compose.onNodeWithText("Estudante de Teste").assertIsDisplayed()
    }

    @Test
    fun studentHasOnlyReceivedNoticesAndProfile() {
        login("Aluno")
        compose.onNodeWithText("Histórico").assertDoesNotExist()
        compose.onNodeWithText("Turmas").assertDoesNotExist()
        compose.onNodeWithTag("notices-list")
            .performScrollToNode(hasText("Aula de Banco de Dados transferida"))
        compose.onNodeWithText("Aula de Banco de Dados transferida").assertIsDisplayed()
        compose.onNodeWithText("Renovação de auxílio estudantil").assertDoesNotExist()
    }

    @Test
    fun coordinatorOpensClassRosterAndTeacherNoticeHistory() {
        login("Coordenador")
        compose.onNodeWithTag("classes-list").performScrollToNode(hasText("ADS 2024"))
        compose.onNodeWithText("ADS 2024").performClick()
        compose.onNodeWithText("Editar turma").assertDoesNotExist()
        compose.onNodeWithText("Ricardo Almeida").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Mariana Oliveira").performScrollTo().assertIsDisplayed()
        screenshot("participantes-turma")
        compose.onNodeWithText("Ver professor").performScrollTo().performClick()
        compose.onNodeWithTag("teacher-attendance").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Sem registros").assertIsDisplayed()
        screenshot("historico-docente")
        compose.onNodeWithText("Como é calculado?").performScrollTo().performClick()
        compose.onNodeWithText("Sobre o indicador").assertIsDisplayed()
        compose.onNodeWithText("Entendi").performClick()
        compose.onNodeWithText("Filtros").performScrollTo().performClick()
        compose.onNodeWithText("Aplicar período").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Recolher").performScrollTo().performClick()
        compose.onNodeWithText("Aula de Banco de Dados transferida").performScrollTo()
            .assertIsDisplayed()
    }
}
