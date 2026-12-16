package io.github.vivekkumar9798.badge.internal.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import io.github.vivekkumar9798.badge.model.BadgeBlocker

internal class BadgeBlockerFinder(private val context: Context) {

    private val manager = context.getSystemService(NotificationManager::class.java)

    fun find(channelId: String?): BadgeBlocker? = when {
        !manager.areNotificationsEnabled() ->
            if (isPermissionMissing()) BadgeBlocker.PERMISSION_MISSING else BadgeBlocker.NOTIFICATIONS_OFF
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> findInChannel(channelId)
        else -> null
    }

    private fun findInChannel(channelId: String?): BadgeBlocker? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
        val channel = channelId?.let(manager::getNotificationChannel) ?: return BadgeBlocker.CHANNEL_MISSING
        return when {
            channel.importance == NotificationManager.IMPORTANCE_NONE || isGroupBlocked(channel) ->
                BadgeBlocker.CHANNEL_OFF
            !channel.canShowBadge() -> BadgeBlocker.CHANNEL_BADGE_OFF
            else -> null
        }
    }

    private fun isGroupBlocked(channel: NotificationChannel): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
        val group = channel.group ?: return false
        return manager.getNotificationChannelGroup(group)?.isBlocked == true
    }

    private fun isPermissionMissing(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
}
