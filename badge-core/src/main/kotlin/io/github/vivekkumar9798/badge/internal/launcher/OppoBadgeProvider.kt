package io.github.vivekkumar9798.badge.internal.launcher

import android.content.Context
import android.os.Bundle
import io.github.vivekkumar9798.badge.internal.launcher.base.ProviderCallBadgeProvider
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal object OppoBadgeProvider : ProviderCallBadgeProvider(
    id = "oppo",
    launcherPackages = setOf("com.oppo.launcher"),
    authority = "com.android.badge",
    method = "setAppBadgeCount",
    path = "/badge",
) {
    override fun createExtras(request: BadgeRequest): Bundle = Bundle().apply {
        putInt("app_badge_count", request.count)
    }

    override fun apply(context: Context, request: BadgeRequest): BadgeResult {
        val result = super.apply(context, request)
        return if (result is BadgeResult.Sent) BadgeResult.NotificationOnly(request.launcherPackage) else result
    }
}
