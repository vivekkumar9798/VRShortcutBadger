package io.github.vivekkumar9798.badge.internal.launcher

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import io.github.vivekkumar9798.badge.internal.messaging.BadgeIntents
import io.github.vivekkumar9798.badge.internal.messaging.hasProvider
import io.github.vivekkumar9798.badge.internal.messaging.insertForLauncher
import io.github.vivekkumar9798.badge.internal.messaging.sendToLauncher
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.provider.BadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal object SonyBadgeProvider : BadgeProvider {
    private const val AUTHORITY = "com.sonymobile.home.resourceprovider"
    private const val CONTENT_URI = "content://$AUTHORITY/badge"

    override val id = "sony"
    override val launcherPackages = setOf("com.sonyericsson.home", "com.sonymobile.home")

    override fun apply(context: Context, request: BadgeRequest): BadgeResult {
        if (!context.hasProvider(AUTHORITY)) {
            return context.sendToLauncher(id, request.launcherPackage, BadgeIntents.sony(request))
        }
        val values = ContentValues().apply {
            put("badge_count", request.count)
            put("package_name", request.activity.packageName)
            put("activity_name", request.activity.className)
        }
        return context.insertForLauncher(id, Uri.parse(CONTENT_URI), values)
    }
}
