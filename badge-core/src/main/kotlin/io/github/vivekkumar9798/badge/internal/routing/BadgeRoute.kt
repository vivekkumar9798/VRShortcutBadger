package io.github.vivekkumar9798.badge.internal.routing

import android.content.ComponentName
import io.github.vivekkumar9798.badge.model.UnsupportedReason
import io.github.vivekkumar9798.badge.provider.BadgeProvider

internal sealed interface BadgeRoute {
    val launcherPackage: String?

    data class Direct(
        val provider: BadgeProvider,
        val activity: ComponentName,
        override val launcherPackage: String,
    ) : BadgeRoute

    data class NotificationOnly(override val launcherPackage: String) : BadgeRoute

    data class Unsupported(val reason: UnsupportedReason, override val launcherPackage: String?) : BadgeRoute
}
