package com.flowos17.launcher.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.flowos17.launcher.engine.LaminarFlowEngine
import com.flowos17.launcher.model.NotificationCardItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object NotificationHub {
    private val _notifications = MutableStateFlow<List<NotificationCardItem>>(emptyList())
    val notifications: StateFlow<List<NotificationCardItem>> = _notifications.asStateFlow()

    private val _badgeCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val badgeCounts: StateFlow<Map<String, Int>> = _badgeCounts.asStateFlow()

    fun updateFromListener(items: List<NotificationCardItem>) {
        _notifications.value = items
        _badgeCounts.value = items.groupingBy { it.packageName }.eachCount()
    }

    fun clearAllBadges() {
        _badgeCounts.value = emptyMap()
    }
}

class FlowNotificationListener : NotificationListenerService() {

    private val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())

    override fun onListenerConnected() {
        super.onListenerConnected()
        publishActiveNotifications()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        publishActiveNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        publishActiveNotifications()
    }

    private fun publishActiveNotifications() {
        val active = try {
            activeNotifications ?: emptyArray()
        } catch (_: Throwable) {
            emptyArray()
        }

        val items = active
            .filter { !it.isOngoing && it.packageName != packageName }
            .sortedByDescending { it.postTime }
            .take(16)
            .map { sbn ->
                val extras = sbn.notification.extras
                val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
                val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
                val appLabel = try {
                    val info = packageManager.getApplicationInfo(sbn.packageName, 0)
                    packageManager.getApplicationLabel(info).toString()
                } catch (_: Throwable) {
                    sbn.packageName.substringAfterLast('.')
                }
                NotificationCardItem(
                    id = sbn.key,
                    packageName = sbn.packageName,
                    appName = appLabel,
                    title = title.ifBlank { appLabel },
                    body = text.ifBlank { "New notification" },
                    timeText = timeFmt.format(Date(sbn.postTime)),
                    accentColor = LaminarFlowEngine.accentForPackage(sbn.packageName)
                )
            }
        NotificationHub.updateFromListener(items)
    }
}
