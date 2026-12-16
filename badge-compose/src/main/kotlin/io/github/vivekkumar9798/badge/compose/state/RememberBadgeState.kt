package io.github.vivekkumar9798.badge.compose.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import io.github.vivekkumar9798.badge.listener.BadgeCountListener
import io.github.vivekkumar9798.badge.BadgeManager

@Composable
public fun rememberBadgeState(): BadgeState {
    val context = LocalContext.current.applicationContext ?: LocalContext.current
    val isPreview = LocalInspectionMode.current
    val state = remember(context) {
        BadgeState(context, if (isPreview) 0 else BadgeManager.getCount(context))
    }
    if (!isPreview) {
        DisposableEffect(state) {
            val listener = BadgeCountListener { state.count = it }
            BadgeManager.addCountListener(listener)
            state.count = BadgeManager.getCount(context)
            onDispose { BadgeManager.removeCountListener(listener) }
        }
    }
    return state
}
