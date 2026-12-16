package io.github.vivekkumar9798.badge.internal.launcher

import android.os.Bundle
import io.github.vivekkumar9798.badge.internal.launcher.base.ProviderCallBadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal object ZteBadgeProvider : ProviderCallBadgeProvider(
    id = "zte",
    launcherPackages = emptySet(),
    authority = "com.android.launcher3.cornermark.unreadbadge",
    method = "setAppUnreadCount",
) {
    override fun createExtras(request: BadgeRequest): Bundle = Bundle().apply {
        putInt("app_badge_count", request.count)
        putString("app_badge_component_name", request.activity.flattenToString())
    }
}
