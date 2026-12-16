package io.github.vivekkumar9798.badge.internal.launcher.base

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import io.github.vivekkumar9798.badge.internal.messaging.hasProvider
import io.github.vivekkumar9798.badge.internal.messaging.insertForLauncher
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.provider.BadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal abstract class ProviderInsertBadgeProvider(
    final override val id: String,
    final override val launcherPackages: Set<String>,
    private val authority: String,
    private val path: String,
) : BadgeProvider {

    protected abstract fun createValues(request: BadgeRequest): ContentValues

    override fun isAvailable(context: Context, launcherPackage: String): Boolean = context.hasProvider(authority)

    override fun apply(context: Context, request: BadgeRequest): BadgeResult =
        context.insertForLauncher(id, Uri.parse("content://$authority$path"), createValues(request))
}
