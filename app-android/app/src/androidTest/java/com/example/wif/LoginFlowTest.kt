package com.example.wif

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginFlowTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun allProfilesCanEnterAndSignOut() {
        listOf("Aluno", "Professor", "Coordenador", "Equipe CAE").forEach { profile ->
            compose.onNodeWithText("Explorar demonstração").performScrollTo().performClick()
            compose.onNodeWithText(profile).performScrollTo().performClick()
            compose.onNodeWithText("Sair").assertIsDisplayed().performClick()
        }
        compose.onNodeWithText("Acesse sua conta").assertIsDisplayed()
    }
}
