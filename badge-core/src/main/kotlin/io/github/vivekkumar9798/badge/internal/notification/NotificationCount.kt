package io.github.vivekkumar9798.badge.internal.notification

import android.app.Notification

internal fun Notification.applyCount(count: Int): Notification {
    val safeCount = count.coerceAtLeast(0)
    number = safeCount
    runCatching {
        val extra = Notification::class.java.getDeclaredField("extraNotification").get(this)
        extra?.javaClass?.getDeclaredMethod("setMessageCount", Int::class.javaPrimitiveType)?.invoke(extra, safeCount)
    }
    return this
}
