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
    initialCount: Int,
) {
    public var count: Int by mutableIntStateOf(initialCount)
        internal set

    public var lastResult: BadgeResult? by mutableStateOf(null)
        private set

    private val callback = BadgeResultCallback { lastResult = it }

    public fun setCount(count: Int): Unit = BadgeManager.setCountAsync(context, count, callback)

    public fun increment(by: Int = 1): Unit = BadgeManager.incrementAsync(context, by, callback)

    public fun decrement(by: Int = 1): Unit = BadgeManager.decrementAsync(context, by, callback)

    public fun clear(): Unit = BadgeManager.clearAsync(context, callback)
}
