package io.github.vivekkumar9798.badge.formatter

import java.text.NumberFormat

public object BadgeCountFormatter {
    public const val DEFAULT_MAX_COUNT: Int = 99

    public fun format(count: Int, maxCount: Int = DEFAULT_MAX_COUNT): String {
        val limit = maxCount.coerceAtLeast(1)
        val numbers = NumberFormat.getIntegerInstance().apply { isGroupingUsed = false }
        return if (count > limit) numbers.format(limit) + "+" else numbers.format(count.coerceAtLeast(0))
    }
}
