package io.github.vivekkumar9798.badge.compose.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import io.github.vivekkumar9798.badge.listener.BadgeCountListener
import io.github.vivekkumar9798.badge.BadgeManager

@Composable
public fun rememberBadgeState(): BadgeState = rememberState(source = null)

@Composable
public fun rememberBadgeState(source: String): BadgeState = rememberState(source)

@Composable
private fun rememberState(source: String?): BadgeState {
    val context = LocalContext.current.applicationContext ?: LocalContext.current
    val isPreview = LocalInspectionMode.current
    val state = remember(context, source) {
        BadgeState(context, source, if (isPreview) 0 else BadgeState.savedCount(context, source))
    }
    if (!isPreview) {
        DisposableEffect(state) {
            val listener = BadgeCountListener { state.readSavedCount() }
            BadgeManager.addCountListener(listener)
            state.readSavedCount()
            onDispose { BadgeManager.removeCountListener(listener) }
        }
    }
    return state
}
