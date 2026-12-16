package io.github.vivekkumar9798.badge.model

public sealed interface BadgeResult {
    public val isDelivered: Boolean
        get() = this is Applied || this is Sent

    public data class Applied(public val providerId: String) : BadgeResult

    public data class Sent(public val providerId: String) : BadgeResult

    public data class NotificationOnly(public val launcherPackage: String) : BadgeResult

    public data class Unsupported(public val reason: UnsupportedReason) : BadgeResult

    public data class Failed(public val providerId: String?, public val cause: Throwable) : BadgeResult
}
