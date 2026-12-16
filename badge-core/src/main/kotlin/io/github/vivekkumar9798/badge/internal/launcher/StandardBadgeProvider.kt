package io.github.vivekkumar9798.badge.internal.launcher

import android.content.Context
import io.github.vivekkumar9798.badge.internal.messaging.ACTION_BADGE_COUNT_UPDATE
import io.github.vivekkumar9798.badge.internal.messaging.BadgeIntents
import io.github.vivekkumar9798.badge.internal.messaging.hasReceiver
import io.github.vivekkumar9798.badge.internal.messaging.sendToLauncher
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.provider.BadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal object StandardBadgeProvider : BadgeProvider {
    override val id = "standard"
    override val launcherPackages = setOf(
        "fr.neamar.kiss",
        "com.quaap.launchtime",
        "com.quaap.launchtime_official",
        "com.lge.launcher",
        "com.lge.launcher2",
        "com.lge.launcher3",
    )

    override fun isAvailable(context: Context, launcherPackage: String): Boolean =
        context.hasReceiver(ACTION_BADGE_COUNT_UPDATE, launcherPackage)

    override fun apply(context: Context, request: BadgeRequest): BadgeResult =
        context.sendToLauncher(id, request.launcherPackage, BadgeIntents.standard(request))
}
