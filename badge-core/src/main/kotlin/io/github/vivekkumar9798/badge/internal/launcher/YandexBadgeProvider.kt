package io.github.vivekkumar9798.badge.internal.launcher

import android.os.Bundle
import io.github.vivekkumar9798.badge.internal.launcher.base.ProviderCallBadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal object YandexBadgeProvider : ProviderCallBadgeProvider(
    id = "yandex",
    launcherPackages = setOf("com.yandex.launcher"),
    authority = "com.yandex.launcher.badges_external",
    method = "setBadgeNumber",
) {
    override fun createExtras(request: BadgeRequest): Bundle = Bundle().apply {
        putString("package", request.activity.packageName)
        putString("class", request.activity.className)
        putString("badges_count", request.count.toString())
    }
}
