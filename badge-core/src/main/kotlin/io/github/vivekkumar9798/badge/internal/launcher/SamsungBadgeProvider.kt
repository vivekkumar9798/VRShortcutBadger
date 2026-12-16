package io.github.vivekkumar9798.badge.internal.launcher

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import io.github.vivekkumar9798.badge.internal.messaging.ACTION_BADGE_COUNT_UPDATE
import io.github.vivekkumar9798.badge.internal.messaging.BadgeIntents
import io.github.vivekkumar9798.badge.internal.messaging.hasProvider
import io.github.vivekkumar9798.badge.internal.messaging.hasReceiver
import io.github.vivekkumar9798.badge.internal.messaging.insertForLauncher
import io.github.vivekkumar9798.badge.internal.messaging.sendToLauncher
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.provider.BadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal object SamsungBadgeProvider : BadgeProvider {
    private const val AUTHORITY = "com.sec.badge"
    private const val CONTENT_URI = "content://$AUTHORITY/apps?notify=true"

    override val id = "samsung"
    override val launcherPackages = setOf(
        "com.sec.android.app.launcher",
        "com.sec.android.app.twlauncher",
        "com.samsung.android.app.launcher",
    )

    override fun isAvailable(context: Context, launcherPackage: String): Boolean =
        context.hasReceiver(ACTION_BADGE_COUNT_UPDATE, launcherPackage) || context.hasProvider(AUTHORITY)

    override fun apply(context: Context, request: BadgeRequest): BadgeResult =
        if (context.hasReceiver(ACTION_BADGE_COUNT_UPDATE, request.launcherPackage)) {
            context.sendToLauncher(id, request.launcherPackage, BadgeIntents.standard(request))
        } else {
            writeRow(context, request)
        }

    private fun writeRow(context: Context, request: BadgeRequest): BadgeResult {
        val uri = Uri.parse(CONTENT_URI)
        val values = ContentValues().apply { put("badgecount", request.count) }
        val updatedRows = context.contentResolver.update(
            uri,
            values,
            "package=? AND class=?",
            arrayOf(request.activity.packageName, request.activity.className),
        )
        if (updatedRows > 0) return BadgeResult.Applied(id)
        values.put("package", request.activity.packageName)
        values.put("class", request.activity.className)
        return context.insertForLauncher(id, uri, values)
    }
}
