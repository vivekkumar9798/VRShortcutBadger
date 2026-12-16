package io.github.vivekkumar9798.badge.sample.text

import android.content.Context
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.model.BadgeSupport
import io.github.vivekkumar9798.badge.model.SupportLevel
import io.github.vivekkumar9798.badge.sample.R

fun BadgeSupport.toMessage(context: Context): String {
    val launcher = launcherPackage ?: context.getString(R.string.launcher_none)
    return when (level) {
        SupportLevel.DIRECT -> context.getString(R.string.launcher_direct, launcher, providerId)
        SupportLevel.NOTIFICATION_ONLY -> context.getString(R.string.launcher_notification_only, launcher)
        SupportLevel.UNSUPPORTED -> context.getString(R.string.launcher_unsupported, launcher)
    }
}

fun BadgeResult?.toMessage(context: Context): String = when (this) {
    null -> context.getString(R.string.result_none)
    is BadgeResult.Applied -> context.getString(R.string.result_applied)
    is BadgeResult.Sent -> context.getString(R.string.result_sent)
    is BadgeResult.NotificationOnly -> context.getString(R.string.result_notification_only)
    is BadgeResult.Unsupported -> context.getString(R.string.result_unsupported, reason.name)
    is BadgeResult.Failed -> context.getString(R.string.result_failed, cause.message ?: cause.javaClass.simpleName)
}
