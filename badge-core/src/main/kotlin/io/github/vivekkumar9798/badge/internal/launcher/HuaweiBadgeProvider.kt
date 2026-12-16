package io.github.vivekkumar9798.badge.internal.launcher

import android.os.Bundle
import io.github.vivekkumar9798.badge.internal.launcher.base.ProviderCallBadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal object HuaweiBadgeProvider : ProviderCallBadgeProvider(
    id = "huawei",
    launcherPackages = setOf("com.huawei.android.launcher"),
    authority = "com.huawei.android.launcher.settings",
    method = "change_badge",
    path = "/badge/",
) {
    override fun createExtras(request: BadgeRequest): Bundle = Bundle().apply {
        putString("package", request.activity.packageName)
        putString("class", request.activity.className)
        putInt("badgenumber", request.count)
    }
}
