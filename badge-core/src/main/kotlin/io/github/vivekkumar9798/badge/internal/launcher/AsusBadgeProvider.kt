package io.github.vivekkumar9798.badge.internal.launcher

import android.content.Intent
import io.github.vivekkumar9798.badge.internal.launcher.base.BroadcastBadgeProvider
import io.github.vivekkumar9798.badge.internal.messaging.BadgeIntents
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal object AsusBadgeProvider : BroadcastBadgeProvider(
    id = "asus",
    launcherPackages = setOf("com.asus.launcher"),
) {
    override fun createIntents(request: BadgeRequest): List<Intent> = listOf(
        BadgeIntents.sony(request),
    )
}
