package io.github.vivekkumar9798.badge.internal.notification

import android.app.Activity
import android.app.NotificationManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

internal class BadgeSettingsLauncher(private val context: Context) {

    fun open(channelId: String?): Boolean = intents(channelId).any { intent ->
        if (!isInActivity()) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }.isSuccess
    }

    private fun intents(channelId: String?): List<Intent> = buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (channelId != null && hasChannel(channelId)) {
                add(
                    Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        .putExtra(Settings.EXTRA_CHANNEL_ID, channelId),
                )
            }
            add(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
            )
        }
        add(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.fromParts("package", context.packageName, null)),
        )
    }

    private fun hasChannel(channelId: String): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && runCatching {
            context.getSystemService(NotificationManager::class.java).getNotificationChannel(channelId) != null
        }.getOrDefault(false)

    private fun isInActivity(): Boolean =
        generateSequence(context) { (it as? ContextWrapper)?.baseContext }.any { it is Activity }
}
