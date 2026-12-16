package io.github.vivekkumar9798.badge.internal.launcher

import android.content.Intent
import io.github.vivekkumar9798.badge.internal.launcher.base.BroadcastBadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal object AdwBadgeProvider : BroadcastBadgeProvider(
    id = "adw",
    launcherPackages = setOf("org.adw.launcher", "org.adwfreak.launcher"),
) {
    override fun createIntents(request: BadgeRequest): List<Intent> = listOf(
        Intent("org.adw.launcher.counter.SEND")
            .putExtra("PNAME", request.activity.packageName)
            .putExtra("CNAME", request.activity.className)
            .putExtra("COUNT", request.count),
    )
}
