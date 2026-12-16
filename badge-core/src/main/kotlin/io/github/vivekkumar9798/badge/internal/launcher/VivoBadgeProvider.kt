package io.github.vivekkumar9798.badge.internal.launcher

import android.content.Intent
import io.github.vivekkumar9798.badge.internal.launcher.base.BroadcastBadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal object VivoBadgeProvider : BroadcastBadgeProvider(
    id = "vivo",
    launcherPackages = setOf("com.vivo.launcher", "com.bbk.launcher2"),
) {
    override fun createIntents(request: BadgeRequest): List<Intent> = listOf(
        Intent("launcher.action.CHANGE_APPLICATION_NOTIFICATION_NUM")
            .putExtra("packageName", request.activity.packageName)
            .putExtra("className", request.activity.className)
            .putExtra("notificationNum", request.count),
    )
}
