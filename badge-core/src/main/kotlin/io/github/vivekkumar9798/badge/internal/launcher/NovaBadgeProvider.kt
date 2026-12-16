package io.github.vivekkumar9798.badge.internal.launcher

import android.content.ContentValues
import io.github.vivekkumar9798.badge.internal.launcher.base.ProviderInsertBadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal object NovaBadgeProvider : ProviderInsertBadgeProvider(
    id = "nova",
    launcherPackages = setOf("com.teslacoilsw.launcher"),
    authority = "com.teslacoilsw.notifier",
    path = "/unread_count",
) {
    override fun createValues(request: BadgeRequest): ContentValues = ContentValues().apply {
        put("tag", "${request.activity.packageName}/${request.activity.className}")
        put("count", request.count)
    }
}
