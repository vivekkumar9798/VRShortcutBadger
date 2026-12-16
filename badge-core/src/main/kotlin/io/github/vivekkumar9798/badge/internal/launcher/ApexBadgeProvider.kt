package io.github.vivekkumar9798.badge.internal.launcher

import android.content.Intent
import io.github.vivekkumar9798.badge.internal.launcher.base.BroadcastBadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal object ApexBadgeProvider : BroadcastBadgeProvider(
    id = "apex",
    launcherPackages = setOf("com.anddoes.launcher"),
) {
    override fun createIntents(request: BadgeRequest): List<Intent> = listOf(
        Intent("com.anddoes.launcher.COUNTER_CHANGED")
            .putExtra("package", request.activity.packageName)
            .putExtra("class", request.activity.className)
            .putExtra("count", request.count),
    )
}
