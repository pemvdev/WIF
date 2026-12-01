package com.example.wif

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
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
import com.example.wif.domain.DemoData
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class DesignExperienceTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Before fun reset() = runBlocking<Unit> {
        val container = (compose.activity.application as WifApplication).container
        container.auth.signOut()
        container.store.update { DemoData() }
    }

    private fun screenshot(name: String) {
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        compose.activity.getExternalFilesDir("qa")!!.resolve("$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun unreadFilterSurvivesRotationAndClearRestoresFeed() {
        screenshot("login-refinado")
        compose.onNodeWithText("Explorar demonstração").performScrollTo().performClick()
        screenshot("perfis-refinados")
        compose.onNodeWithText("Aluno").performClick()
        screenshot("mural-refinado")
        compose.onNodeWithTag("notices-list").performScrollToNode(hasText("Aula de Banco de Dados transferida"))
        compose.onNodeWithText("Aula de Banco de Dados transferida").performClick()
        screenshot("aviso-refinado")
        compose.onNodeWithText("Marcar como lido").performScrollTo().performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithText("Marcado como lido").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Voltar").performClick()
        compose.onNodeWithTag("notices-list").performScrollToNode(hasText("Não lidos"))
        compose.onNodeWithText("Não lidos").performClick()
        compose.onNodeWithTag("notices-list").performScrollToNode(hasText("Buscar nos avisos"))
        compose.onNodeWithText("Buscar nos avisos").performTextInput("Aula de Banco de Dados transferida")
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Não lidos").assertIsSelected()
        compose.onNodeWithTag("notices-list").performScrollToNode(hasText("Nenhum aviso encontrado"))
        screenshot("busca-vazia")
        compose.onNodeWithText("Limpar busca e filtros").performClick()
        compose.onNodeWithTag("notices-list").performScrollToNode(hasText("Todos"))
        compose.onNodeWithText("Todos").assertIsSelected()
        compose.onNodeWithTag("notices-list").performScrollToNode(hasText("Aula de Banco de Dados transferida"))
        compose.onNodeWithText("Aula de Banco de Dados transferida").assertIsDisplayed()
        compose.onNodeWithText("Perfil").performClick()
        compose.onNodeWithText("ADS 2024").assertIsDisplayed()
        screenshot("perfil-refinado")
    }

    @Test fun emptyClassSearchOffersRecovery() {
        compose.onNodeWithText("Explorar demonstração").performScrollTo().performClick()
        compose.onNodeWithText("Coordenador").performClick()
        compose.onNodeWithTag("classes-list").performScrollToNode(hasText("Buscar turma"))
        compose.onNodeWithText("Buscar turma").performTextInput("turma inexistente")
        compose.onNodeWithTag("classes-list").performScrollToNode(hasText("Nenhuma turma encontrada"))
        compose.onNodeWithText("Limpar busca e filtros").performClick()
        compose.onNodeWithTag("classes-list").performScrollToNode(hasText("ADS 2024"))
        compose.onNodeWithText("ADS 2024").assertIsDisplayed()
    }
}
