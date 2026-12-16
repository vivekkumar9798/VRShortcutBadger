package io.github.vivekkumar9798.badge.sample.notification

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import io.github.vivekkumar9798.badge.BadgeManager
import io.github.vivekkumar9798.badge.sample.R
import io.github.vivekkumar9798.badge.sample.ui.xml.XmlSampleActivity

class BadgeNotifier(private val context: Context) {

    private val notifications = NotificationManagerCompat.from(context)

    fun createChannel() {
        notifications.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.channel_name))
                .setShowBadge(true)
                .build(),
        )
    }

    fun needsPermission(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED

    fun postCurrentCount(): NotificationOutcome {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return NotificationOutcome.BLOCKED
        }
        if (!notifications.areNotificationsEnabled()) return NotificationOutcome.BLOCKED
        val count = BadgeManager.getCount(context)
        if (count == 0) {
            notifications.cancel(NOTIFICATION_ID)
            return NotificationOutcome.REMOVED
        }
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, XmlSampleActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(context.resources.getQuantityString(R.plurals.notification_text, count, count))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        notifications.notify(NOTIFICATION_ID, BadgeManager.applyToNotification(context, notification))
        return NotificationOutcome.SENT
    }

    private companion object {
        const val CHANNEL_ID = "messages"
        const val NOTIFICATION_ID = 1
    }
}
