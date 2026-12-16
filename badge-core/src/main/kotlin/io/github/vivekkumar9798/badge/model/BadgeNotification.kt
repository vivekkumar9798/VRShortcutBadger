package io.github.vivekkumar9798.badge.model

import android.app.Notification

public class BadgeNotification(
    public val id: Int,
    public val notification: Notification,
    public val tag: String? = null,
)
