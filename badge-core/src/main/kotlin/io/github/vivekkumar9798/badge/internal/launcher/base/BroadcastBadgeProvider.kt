package io.github.vivekkumar9798.badge.internal.launcher.base

import android.content.Context
import android.content.Intent
import io.github.vivekkumar9798.badge.internal.messaging.sendToLauncher
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.provider.BadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal abstract class BroadcastBadgeProvider(
    final override val id: String,
    final override val launcherPackages: Set<String>,
) : BadgeProvider {

    protected abstract fun createIntents(request: BadgeRequest): List<Intent>

    override fun apply(context: Context, request: BadgeRequest): BadgeResult {
        createIntents(request).forEach { context.sendToLauncher(id, request.launcherPackage, it) }
        return BadgeResult.Sent(id)
    }
}
