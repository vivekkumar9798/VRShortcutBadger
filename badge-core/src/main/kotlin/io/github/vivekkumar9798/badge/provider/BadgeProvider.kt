package io.github.vivekkumar9798.badge.provider

import android.content.Context
import io.github.vivekkumar9798.badge.model.BadgeResult

public interface BadgeProvider {
    public val id: String

    public val launcherPackages: Set<String>

    public fun isAvailable(context: Context, launcherPackage: String): Boolean = true

    public fun apply(context: Context, request: BadgeRequest): BadgeResult
}
