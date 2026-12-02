package com.example.wif

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry

fun ComposeContentTestRule.loginAs(profile: String) {
    val instrumentation = InstrumentationRegistry.getInstrumentation()
    if (Build.VERSION.SDK_INT >= 33) instrumentation.uiAutomation.grantRuntimePermission(
        "com.example.wif",
        Manifest.permission.POST_NOTIFICATIONS
    )
    (instrumentation.targetContext.applicationContext as WifApplication).container.notifications.refresh()
    val registration = when (profile) {
        "Aluno" -> "SL3012456"; "Professor" -> "SL1023871"; "Coordenador" -> "SL1021456"; "Equipe CAE" -> "SL1000100"; else -> error(
            "Perfil de teste inválido"
        )
    }
    submitDemoLogin(registration)
    waitUntil(30000) { onAllNodesWithText("Sair").fetchSemanticsNodes().isNotEmpty() }
}

internal fun ComposeContentTestRule.submitDemoLogin(registration: String) {
    onNodeWithTag("login-registration").performScrollTo().performTextInput(registration)
    onNodeWithTag("login-password").performScrollTo().performTextInput("ifsp2026")
    onNodeWithTag("login-password").performImeAction()
    androidx.test.espresso.Espresso.closeSoftKeyboard()
    waitForIdle()
    onNodeWithText("Entrar").performScrollTo()
        .performSemanticsAction(SemanticsActions.OnClick) { it() }
}
