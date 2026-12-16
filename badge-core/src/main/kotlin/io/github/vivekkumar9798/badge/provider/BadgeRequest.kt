package io.github.vivekkumar9798.badge.provider

import android.content.ComponentName

public data class BadgeRequest(
    public val activity: ComponentName,
    public val count: Int,
    public val launcherPackage: String,
)
