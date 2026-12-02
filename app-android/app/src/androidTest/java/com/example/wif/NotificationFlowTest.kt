package com.example.wif

import android.app.NotificationManager
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.wif.domain.DemoData
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class NotificationFlowTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun reset() = runBlocking<Unit> {
        val container = (compose.activity.application as WifApplication).container
        container.auth.signOut()
        container.notifications.consumeRoute()
        container.store.update { DemoData() }
        compose.activity.getSystemService(NotificationManager::class.java).cancelAll()
    }

    @Test
    fun studentReceivesNativeAlertAndTapOpensAuthorizedNotice() {
        compose.loginAs("Aluno")
        val manager = compose.activity.getSystemService(NotificationManager::class.java)
        compose.waitUntil(30000) { manager.activeNotifications.any { it.tag == "student/class-change" } }
        assertFalse(manager.activeNotifications.any { it.tag?.contains("other-course") == true })
        val alert = manager.activeNotifications.first { it.tag == "student/class-change" }
        assertEquals("Novo aviso no WarnIF", alert.notification.extras.getString("android.title"))
        alert.notification.contentIntent.send()
        compose.waitUntil(10000) {
            compose.onAllNodesWithText("Marcar como lido").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Marcar como lido").performScrollTo().assertIsDisplayed()
            .performClick()
        compose.waitUntil(10000) { manager.activeNotifications.none { it.tag == "student/class-change" } }
        compose.onNodeWithText("Sair").performClick()
        compose.waitUntil(10000) { manager.activeNotifications.isEmpty() }
    }

    @Test
    fun externalNotificationIntentDoesNotBypassClassScope() {
        compose.loginAs("Aluno")
        compose.activityRule.scenario.onActivity { activity ->
            activity.startActivity(
                Intent(
                    activity,
                    MainActivity::class.java
                ).setAction("com.example.wif.OPEN_NOTICE").putExtra("notice-user-id", "student")
                    .putExtra("notice-id", "other-course").addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            )
        }
        compose.waitUntil(10000) {
            compose.onAllNodesWithText("Aviso não encontrado ou acesso não permitido.")
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Aviso não encontrado ou acesso não permitido.").assertIsDisplayed()
        compose.onNodeWithText("Atividade de Informática").assertDoesNotExist()
    }
}
