package io.github.vivekkumar9798.badge.internal.launcher

import android.content.ContentValues
import io.github.vivekkumar9798.badge.internal.launcher.base.ProviderInsertBadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal object EverythingMeBadgeProvider : ProviderInsertBadgeProvider(
    id = "everythingme",
    launcherPackages = setOf("me.everything.launcher"),
    authority = "me.everything.badger",
    path = "/apps",
) {
    override fun createValues(request: BadgeRequest): ContentValues = ContentValues().apply {
        put("package_name", request.activity.packageName)
        put("activity_name", request.activity.className)
        put("count", request.count)
    }
}
