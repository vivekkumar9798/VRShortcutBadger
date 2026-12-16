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
import io.github.vivekkumar9798.badge.model.BadgeNotification
import io.github.vivekkumar9798.badge.sample.R
import io.github.vivekkumar9798.badge.sample.text.toSendMessage
import io.github.vivekkumar9798.badge.sample.ui.xml.XmlSampleActivity

class BadgeNotifier(private val context: Context) {

    fun createChannel() {
        NotificationManagerCompat.from(context).createNotificationChannel(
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

    fun send(onMessage: (String) -> Unit) {
        val count = BadgeManager.getCount(context)
        BadgeManager.setCountAsync(context, count, fallbackNotification = createNotification()) { result ->
            val blocker = if (result.isDelivered) null else BadgeManager.findBlocker(context, CHANNEL_ID)
            onMessage(result.toSendMessage(context, count, blocker))
        }
    }

    private fun createNotification(): BadgeNotification {
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, XmlSampleActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(context.getString(R.string.notification_text))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        return BadgeNotification(NOTIFICATION_ID, notification)
    }

    companion object {
        const val CHANNEL_ID = "messages"
        private const val NOTIFICATION_ID = 1
    }
}
