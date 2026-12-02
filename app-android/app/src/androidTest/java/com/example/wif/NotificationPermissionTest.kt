package com.example.wif

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.core.content.ContextCompat
import androidx.test.platform.app.InstrumentationRegistry
import com.example.wif.domain.DemoData
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

class NotificationPermissionTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    // Run separately after revoking POST_NOTIFICATIONS with adb, before starting instrumentation.
    @Test fun nativePromptCanBeDeniedWithoutBlockingMuralAndEnabledLater() {
        assumeTrue(Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(compose.activity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.uiAutomation.serviceInfo = instrumentation.uiAutomation.serviceInfo.apply { flags = flags or android.accessibilityservice.AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS }
        val container = (compose.activity.application as WifApplication).container
        runBlocking { container.auth.signOut(); container.store.update { DemoData() } }
        compose.activity.getSharedPreferences("notification-settings", Context.MODE_PRIVATE).edit().clear().commit()
        container.notifications.refresh()
        compose.onNodeWithTag("login-registration").performScrollTo().performTextInput("SL3012456")
        compose.onNodeWithTag("login-password").performScrollTo().performTextInput("ifsp2026")
        compose.onNodeWithText("Entrar").performScrollTo().performClick()
        var deny: AccessibilityNodeInfo? = null
        compose.waitUntil(30000) {
            val root = instrumentation.uiAutomation.rootInActiveWindow
            deny = root?.findAccessibilityNodeInfosByViewId("${root.packageName}:id/permission_deny_button")?.firstOrNull() ?: root?.findAccessibilityNodeInfosByViewId("com.android.permissioncontroller:id/permission_deny_button")?.firstOrNull()
            deny != null
        }
        instrumentation.uiAutomation.takeScreenshot().let { bitmap -> compose.activity.getExternalFilesDir("qa")!!.resolve("notification-permission.png").outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) } }
        assertTrue(deny!!.performAction(AccessibilityNodeInfo.ACTION_CLICK))
        compose.onNodeWithText("Ativar notificações").assertIsDisplayed()
        compose.onNodeWithText("Olá, Mariana").assertIsDisplayed()
        val manager = compose.activity.getSystemService(NotificationManager::class.java)
        assertTrue(manager.activeNotifications.isEmpty())
        instrumentation.uiAutomation.grantRuntimePermission("com.example.wif", Manifest.permission.POST_NOTIFICATIONS)
        container.notifications.refresh()
        compose.waitUntil(10000) { manager.activeNotifications.any { it.tag == "student/class-change" } }
    }
}
