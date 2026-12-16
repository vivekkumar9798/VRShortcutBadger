package io.github.vivekkumar9798.badge.internal.messaging

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import io.github.vivekkumar9798.badge.model.BadgeResult

internal const val ACTION_BADGE_COUNT_UPDATE = "android.intent.action.BADGE_COUNT_UPDATE"

internal fun Context.hasReceiver(action: String, launcherPackage: String): Boolean =
    packageManager.queryBroadcastReceivers(Intent(action).setPackage(launcherPackage), 0).isNotEmpty()

internal fun Context.hasProvider(authority: String): Boolean =
    packageManager.resolveContentProvider(authority, 0) != null

internal fun Context.sendToLauncher(providerId: String, launcherPackage: String, intent: Intent): BadgeResult {
    sendBroadcast(intent.setPackage(launcherPackage))
    return BadgeResult.Sent(providerId)
}

internal fun Context.callLauncher(providerId: String, uri: Uri, method: String, extras: Bundle): BadgeResult =
    resultFor(providerId, contentResolver.call(uri, method, null, extras))

internal fun Context.insertForLauncher(providerId: String, uri: Uri, values: ContentValues): BadgeResult =
    resultFor(providerId, contentResolver.insert(uri, values))

private fun resultFor(providerId: String, answer: Any?): BadgeResult =
    if (answer != null) BadgeResult.Applied(providerId) else BadgeResult.Sent(providerId)
