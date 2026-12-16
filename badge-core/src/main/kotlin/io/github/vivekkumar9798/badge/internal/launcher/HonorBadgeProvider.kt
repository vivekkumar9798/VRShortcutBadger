package io.github.vivekkumar9798.badge.internal.launcher

import android.os.Bundle
import io.github.vivekkumar9798.badge.internal.launcher.base.ProviderCallBadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal object HonorBadgeProvider : ProviderCallBadgeProvider(
    id = "honor",
    launcherPackages = setOf("com.hihonor.android.launcher"),
    authority = "com.hihonor.android.launcher.settings",
    method = "change_badge",
    path = "/badge/",
) {
    override fun createExtras(request: BadgeRequest): Bundle = Bundle().apply {
        putString("package", request.activity.packageName)
        putString("class", request.activity.className)
        putInt("badgenumber", request.count)
    }
}
