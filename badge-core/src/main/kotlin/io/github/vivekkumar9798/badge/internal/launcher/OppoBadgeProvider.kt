package io.github.vivekkumar9798.badge.internal.launcher

import android.os.Bundle
import io.github.vivekkumar9798.badge.internal.launcher.base.ProviderCallBadgeProvider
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
}
