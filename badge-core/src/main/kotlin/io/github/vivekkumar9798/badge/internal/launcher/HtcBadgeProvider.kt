package io.github.vivekkumar9798.badge.internal.launcher

import android.content.Intent
import io.github.vivekkumar9798.badge.internal.launcher.base.BroadcastBadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal object HtcBadgeProvider : BroadcastBadgeProvider(
    id = "htc",
    launcherPackages = setOf("com.htc.launcher"),
) {
    override fun createIntents(request: BadgeRequest): List<Intent> = listOf(
        Intent("com.htc.launcher.action.SET_NOTIFICATION")
            .putExtra("com.htc.launcher.extra.COMPONENT", request.activity.flattenToShortString())
            .putExtra("com.htc.launcher.extra.COUNT", request.count),
        Intent("com.htc.launcher.action.UPDATE_SHORTCUT")
            .putExtra("packagename", request.activity.packageName)
            .putExtra("count", request.count),
    )
}
