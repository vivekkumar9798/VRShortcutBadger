package io.github.vivekkumar9798.badge.internal.messaging

import android.content.Intent
import io.github.vivekkumar9798.badge.provider.BadgeRequest

internal object BadgeIntents {

    fun standard(request: BadgeRequest): Intent =
        Intent(ACTION_BADGE_COUNT_UPDATE)
            .putExtra("badge_count", request.count)
            .putExtra("badge_count_package_name", request.activity.packageName)
            .putExtra("badge_count_class_name", request.activity.className)

    fun sony(request: BadgeRequest): Intent =
        Intent("com.sonyericsson.home.action.UPDATE_BADGE")
            .putExtra("com.sonyericsson.home.intent.extra.badge.PACKAGE_NAME", request.activity.packageName)
            .putExtra("com.sonyericsson.home.intent.extra.badge.ACTIVITY_NAME", request.activity.className)
            .putExtra("com.sonyericsson.home.intent.extra.badge.MESSAGE", request.count.toString())
            .putExtra("com.sonyericsson.home.intent.extra.badge.SHOW_MESSAGE", request.count > 0)
}
