package io.github.vivekkumar9798.badge.sample.text

import android.content.Context
import io.github.vivekkumar9798.badge.model.BadgeBlocker
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.model.BadgeSupport
import io.github.vivekkumar9798.badge.model.SupportLevel
import io.github.vivekkumar9798.badge.sample.R

fun BadgeSupport.toMessage(context: Context): String {
    val launcher = launcherPackage ?: return context.getString(R.string.launcher_missing)
    val message = when (level) {
        SupportLevel.DIRECT -> R.string.launcher_direct
        SupportLevel.NOTIFICATION_ONLY -> R.string.launcher_notification_only
        SupportLevel.UNSUPPORTED -> R.string.launcher_unsupported
    }
    return context.getString(message, context.appLabel(launcher))
}

fun BadgeResult?.toMessage(context: Context): String = when (this) {
    null -> context.getString(R.string.result_none)
    is BadgeResult.Applied -> context.getString(R.string.result_applied)
    is BadgeResult.Sent -> context.getString(
        if (providerId == "notification") R.string.result_on_notification else R.string.result_sent,
    )
    is BadgeResult.NotificationOnly -> context.getString(R.string.result_notification_only)
    is BadgeResult.Unsupported -> context.getString(R.string.result_unsupported)
    is BadgeResult.Failed -> context.getString(R.string.result_failed, cause.message ?: cause.javaClass.simpleName)
}

fun BadgeResult.toSendMessage(context: Context, count: Int, blocker: BadgeBlocker?): String = when {
    blocker != null -> context.getString(blocker.message)
    this != BadgeResult.Sent("notification") -> toMessage(context)
    count == 0 -> context.getString(R.string.notification_removed)
    else -> context.getString(R.string.notification_sent)
}

private val BadgeBlocker.message: Int
    get() = when (this) {
        BadgeBlocker.PERMISSION_MISSING, BadgeBlocker.NOTIFICATIONS_OFF -> R.string.blocker_notifications
        BadgeBlocker.CHANNEL_MISSING, BadgeBlocker.CHANNEL_OFF -> R.string.blocker_channel
        BadgeBlocker.CHANNEL_BADGE_OFF -> R.string.blocker_badge
    }

private fun Context.appLabel(packageName: String): String = runCatching {
    packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0)).toString()
}.getOrDefault(packageName)
