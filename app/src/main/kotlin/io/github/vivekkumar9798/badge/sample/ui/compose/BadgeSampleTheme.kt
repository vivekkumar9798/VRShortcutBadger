package io.github.vivekkumar9798.badge.sample.ui.compose

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import io.github.vivekkumar9798.badge.sample.R

@Composable
fun BadgeSampleTheme(content: @Composable () -> Unit) {
    val base = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    MaterialTheme(
        colorScheme = base.copy(
            primary = colorResource(R.color.primary),
            onPrimary = colorResource(R.color.on_primary),
            secondaryContainer = colorResource(R.color.secondary_container),
            onSecondaryContainer = colorResource(R.color.on_secondary_container),
            background = colorResource(R.color.background),
            onBackground = colorResource(R.color.on_background),
            surface = colorResource(R.color.background),
            onSurface = colorResource(R.color.on_background),
            onSurfaceVariant = colorResource(R.color.on_surface_variant),
            outline = colorResource(R.color.outline),
        ),
        content = content,
    )
}
