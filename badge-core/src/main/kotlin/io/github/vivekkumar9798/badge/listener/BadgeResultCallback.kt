package io.github.vivekkumar9798.badge.listener

import io.github.vivekkumar9798.badge.model.BadgeResult

public fun interface BadgeResultCallback {
    public fun onBadgeResult(result: BadgeResult)
}
