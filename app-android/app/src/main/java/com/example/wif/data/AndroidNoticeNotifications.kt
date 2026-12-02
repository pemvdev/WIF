package com.example.wif.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.wif.MainActivity
import com.example.wif.R
import com.example.wif.domain.avisos.NoticeNotifications
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// Intents carry identifiers only; the reader checks the logged-in user's scope again.
data class NoticeRoute(val userId: String, val noticeId: String)

class AndroidNoticeNotifications(private val context: Context) : NoticeNotifications {
    private val manager = context.getSystemService(NotificationManager::class.java)
    private val preferences =
        context.getSharedPreferences("notification-settings", Context.MODE_PRIVATE)
    private val mutableAvailability = MutableStateFlow(false)
    override val availability = mutableAvailability.asStateFlow()
    private val mutableRoute = MutableStateFlow<NoticeRoute?>(null)
    val route = mutableRoute.asStateFlow()

    init {
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "Avisos acadêmicos",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Alertas locais dos avisos destinados à sua conta." })
        refresh()
    }

    fun refresh() {
        mutableAvailability.value = canPost()
    }

    fun shouldRequestPermission(): Boolean =
        Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED && !preferences.getBoolean(
            "permission-requested",
            false
        )

    fun markPermissionRequested() {
        preferences.edit().putBoolean("permission-requested", true).apply()
    }

    fun openSettings() {
        val intent =
            if (Build.VERSION.SDK_INT >= 26) Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(
                Settings.EXTRA_APP_PACKAGE,
                context.packageName
            ) else Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:${context.packageName}")
            )
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun canPost(): Boolean {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return false
        if (Build.VERSION.SDK_INT >= 26 && manager.getNotificationChannel(CHANNEL_ID)?.importance == NotificationManager.IMPORTANCE_NONE) return false
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    override fun post(userId: String, noticeId: String): Boolean {
        if (!canPost()) {
            refresh(); return false
        }
        val tag = "$userId/$noticeId"
        val intent =
            Intent(context, MainActivity::class.java).setAction("com.example.wif.OPEN_NOTICE")
                .setData(android.net.Uri.parse("warnif://notice/$userId/$noticeId"))
                .putExtra("notice-user-id", userId).putExtra("notice-id", noticeId)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pending = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notice_notification).setContentTitle("Novo aviso no WarnIF")
            .setContentText("Toque para consultar o comunicado na sua conta.")
            .setContentIntent(pending).setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true).build()
        return try {
            manager.notify(tag, 0, notification); true
        } catch (_: SecurityException) {
            refresh(); false
        }
    }

    override fun cancelExcept(userId: String?, noticeIds: Set<String>) {
        val allowed = noticeIds.map { "$userId/$it" }.toSet()
        manager.activeNotifications.filter { it.tag !in allowed }
            .forEach { manager.cancel(it.tag, it.id) }
    }

    fun acceptIntent(intent: Intent?) {
        if (intent?.action != "com.example.wif.OPEN_NOTICE") return
        val userId = intent.getStringExtra("notice-user-id") ?: return
        val noticeId = intent.getStringExtra("notice-id") ?: return
        if (userId.matches(Regex("[A-Za-z0-9-]{1,80}")) && noticeId.matches(Regex("[A-Za-z0-9-]{1,80}"))) mutableRoute.value =
            NoticeRoute(userId, noticeId)
    }

    fun consumeRoute() {
        mutableRoute.value = null
    }

    companion object {
        const val CHANNEL_ID = "academic-notices"
    }
}
