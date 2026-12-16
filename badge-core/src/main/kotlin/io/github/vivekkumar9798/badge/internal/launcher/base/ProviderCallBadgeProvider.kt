package io.github.vivekkumar9798.badge.internal.launcher.base

import android.content.Context
import android.net.Uri
import android.os.Bundle
import io.github.vivekkumar9798.badge.internal.messaging.callLauncher
import io.github.vivekkumar9798.badge.internal.messaging.hasProvider
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.provider.BadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal abstract class ProviderCallBadgeProvider(
    final override val id: String,
    final override val launcherPackages: Set<String>,
    private val authority: String,
    private val method: String,
    private val path: String = "",
) : BadgeProvider {

    protected abstract fun createExtras(request: BadgeRequest): Bundle

    override fun isAvailable(context: Context, launcherPackage: String): Boolean = context.hasProvider(authority)

    override fun apply(context: Context, request: BadgeRequest): BadgeResult =
        context.callLauncher(id, Uri.parse("content://$authority$path"), method, createExtras(request))
}
