package com.example.wif

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.wif.domain.DemoData
import com.example.wif.domain.Role
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NoticeFlowTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Before fun reset() = runBlocking<Unit> {
        val container = (compose.activity.application as WifApplication).container
        container.auth.signOut()
        container.store.update { DemoData() }
    }

    @Test fun teacherPublishesAndStudentReadsTheSameNotice() {
        compose.onNodeWithText("Explorar demonstração").performScrollTo().performClick()
        compose.onNodeWithText("Professor").performClick()
        compose.onNodeWithText("Publicar novo aviso").performScrollTo().performClick()
        compose.onNodeWithTag("Título *").performScrollTo().performTextInput("Reposição no laboratório")
        compose.onNodeWithTag("Mensagem *").performScrollTo().performTextInput("Encontro no laboratório às 19h.")
        compose.activityRule.scenario.onActivity { activity ->
            val manager = activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            manager.hideSoftInputFromWindow(activity.window.decorView.windowToken, 0)
        }
        compose.onNode(hasText("Publicar aviso") and hasClickAction()).performScrollTo().performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithText("Entendi").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Entendi").performClick()
        compose.onNodeWithTag("professor-list").performScrollToNode(hasText("Reposição no laboratório"))
        compose.onNodeWithText("Reposição no laboratório").assertIsDisplayed()
        compose.onNodeWithText("Sair").performClick()
        compose.onNodeWithText("Explorar demonstração").performScrollTo().performClick()
        compose.onNodeWithText("Aluno").performClick()
        compose.onNodeWithTag("notices-list").performScrollToNode(hasText("Reposição no laboratório"))
        compose.onNodeWithText("Reposição no laboratório").performClick()
        compose.onNodeWithText("Marcar como lido").performScrollTo().performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithText("Marcado como lido").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Marcado como lido").assertIsDisplayed()
        val container = (compose.activity.application as WifApplication).container
        runBlocking {
            container.auth.enterDemo(Role.TEACHER)
            val published = container.notices.authored().first { it.title == "Reposição no laboratório" }
            org.junit.Assert.assertEquals(setOf("student"), published.readBy)
        }
    }
    @Test fun editFromDetailKeepsTheSelectedNotice() {
        compose.onNodeWithText("Explorar demonstração").performScrollTo().performClick()
        compose.onNodeWithText("Professor").performClick()
        compose.onNodeWithText("Avisos").performClick()
        compose.onNodeWithTag("notices-list").performScrollToNode(hasText("Aula de Banco de Dados transferida"))
        compose.onNodeWithText("Aula de Banco de Dados transferida").performClick()
        compose.onNodeWithText("Editar comunicado").performScrollTo().performClick()
        compose.onNodeWithTag("Título *").performScrollTo().assertTextContains("Aula de Banco de Dados transferida")
        compose.onNodeWithTag("Mensagem *").performScrollTo().assertTextContains("Olá, turma!", substring = true)
    }

}
