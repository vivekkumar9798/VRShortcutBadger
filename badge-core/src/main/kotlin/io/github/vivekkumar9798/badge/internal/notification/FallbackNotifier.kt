package io.github.vivekkumar9798.badge.internal.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import io.github.vivekkumar9798.badge.internal.storage.PostedNotificationStore
import io.github.vivekkumar9798.badge.model.BadgeNotification
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.model.UnsupportedReason

internal class FallbackNotifier(private val context: Context) {

    private val manager = context.getSystemService(NotificationManager::class.java)
    private val posted = PostedNotificationStore(context)

    fun complete(result: BadgeResult, count: Int, fallback: BadgeNotification?): BadgeResult {
        if (result.isDelivered) {
            posted.key?.let(::remove)
            return result
        }
        if (!result.canUseNotification()) return result
        val isShown = if (fallback != null) show(fallback, count) else sync(count)
        return if (isShown) BadgeResult.Sent(PROVIDER_ID) else result
    }

    private fun BadgeResult.canUseNotification(): Boolean = when (this) {
        is BadgeResult.NotificationOnly -> true
        is BadgeResult.Unsupported -> reason == UnsupportedReason.LAUNCHER_NOT_SUPPORTED
        is BadgeResult.Failed -> providerId != null
        is BadgeResult.Applied, is BadgeResult.Sent -> false
    }

    private fun show(fallback: BadgeNotification, count: Int): Boolean {
        val key = NotificationKey(fallback.id, fallback.tag)
        if (count == 0) {
            posted.key?.let(::remove)
            remove(key)
            return true
        }
        if (!post(key, fallback.notification, count)) return false
        posted.key?.takeIf { it != key }?.let(::remove)
        posted.key = key
        return true
    }

    private fun sync(count: Int): Boolean {
        val key = posted.key ?: return false
        if (count == 0) {
            remove(key)
            return true
        }
        val notification = findShown(key) ?: return false
        notification.flags = notification.flags or Notification.FLAG_ONLY_ALERT_ONCE
        return post(key, notification, count)
    }

    private fun findShown(key: NotificationKey): Notification? =
        manager.activeNotifications.firstOrNull { it.id == key.id && it.tag == key.tag }?.notification
            ?: latest?.takeIf { it.key == key && SystemClock.elapsedRealtime() - it.time < POSTING_TIME_MS }?.notification

    private fun post(key: NotificationKey, notification: Notification, count: Int): Boolean {
        val channelId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) notification.channelId else null
        if (BadgeBlockerFinder(context).find(channelId) != null) return false
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        manager.notify(key.tag, key.id, notification.applyCount(count))
        latest = Latest(key, notification, SystemClock.elapsedRealtime())
        return true
    }

    private fun remove(key: NotificationKey) {
        manager.cancel(key.tag, key.id)
        latest = null
        if (posted.key == key) posted.key = null
    }

    private class Latest(val key: NotificationKey, val notification: Notification, val time: Long)

    private companion object {
        const val PROVIDER_ID = "notification"
        const val POSTING_TIME_MS = 1_000L

        @Volatile
        var latest: Latest? = null
    }
}
