package com.example.wif

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.wif.domain.DemoData
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginFlowTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun reset() = runBlocking<Unit> {
        val container = (compose.activity.application as WifApplication).container
        container.auth.signOut()
        container.store.update { DemoData() }
    }

    @Test
    fun allProfilesCanEnterAndSignOut() {
        listOf("Aluno", "Professor", "Coordenador", "Equipe CAE").forEach { profile ->
            compose.loginAs(profile)
            compose.onNodeWithText("Sair").assertIsDisplayed().performClick()
        }
        compose.onNodeWithText("Acesse sua conta").assertIsDisplayed()
    }
}
