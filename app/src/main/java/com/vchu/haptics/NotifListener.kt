package com.vchu.haptics

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotifListener : NotificationListenerService() {
    private var last = 0L
    override fun onListenerConnected() { AppLog.add(this, "listener connected") }
    override fun onNotificationPosted(s: StatusBarNotification) {
        val n = s.notification
        val why = when {
            s.packageName == packageName -> "own"
            s.isOngoing -> "ongoing"
            n.flags and Notification.FLAG_GROUP_SUMMARY != 0 -> "group summary"
            n.category == Notification.CATEGORY_CALL -> "call"
            System.currentTimeMillis() - last < 600 -> "debounce"
            else -> null
        }
        AppLog.add(this, "notif ${s.packageName}" + (why?.let { " skipped: $it" } ?: ""))
        if (why != null) return
        last = System.currentTimeMillis()
        Haptics.notify(this)
    }
}
