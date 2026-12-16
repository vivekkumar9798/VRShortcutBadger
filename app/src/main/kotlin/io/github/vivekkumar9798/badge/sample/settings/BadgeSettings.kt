package io.github.vivekkumar9798.badge.sample.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

object BadgeSettings {

    fun open(context: Context) {
        val appDetails = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            .setData(Uri.fromParts("package", context.packageName, null))
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            context.startActivity(appDetails)
            return
        }
        val notificationSettings = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        try {
            context.startActivity(notificationSettings)
        } catch (_: ActivityNotFoundException) {
            context.startActivity(appDetails)
        }
    }
}
