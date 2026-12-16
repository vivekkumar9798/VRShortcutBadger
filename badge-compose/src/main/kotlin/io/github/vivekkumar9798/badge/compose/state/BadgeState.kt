package io.github.vivekkumar9798.badge.compose.state

import android.content.Context
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.listener.BadgeResultCallback
import io.github.vivekkumar9798.badge.BadgeManager

@Stable
public class BadgeState internal constructor(
    private val context: Context,
    public val source: String?,
    initialCount: Int,
) {
    public var count: Int by mutableIntStateOf(initialCount)
        internal set

    public var lastResult: BadgeResult? by mutableStateOf(null)
        private set

    private val callback = BadgeResultCallback { lastResult = it }

    public fun setCount(count: Int) {
        if (source == null) {
            BadgeManager.setCountAsync(context, count, callback)
        } else {
            BadgeManager.setCountAsync(context, count, source, callback)
        }
    }

    public fun increment(by: Int = 1) {
        if (source == null) {
            BadgeManager.incrementAsync(context, by, callback)
        } else {
            BadgeManager.incrementAsync(context, by, source, callback)
        }
    }

    public fun decrement(by: Int = 1) {
        if (source == null) {
            BadgeManager.decrementAsync(context, by, callback)
        } else {
            BadgeManager.decrementAsync(context, by, source, callback)
        }
    }

    public fun clear(): Unit = setCount(0)

    internal fun readSavedCount() {
        count = savedCount(context, source)
    }

    internal companion object {
        fun savedCount(context: Context, source: String?): Int =
            if (source == null) BadgeManager.getCount(context) else BadgeManager.getCount(context, source)
    }
}
