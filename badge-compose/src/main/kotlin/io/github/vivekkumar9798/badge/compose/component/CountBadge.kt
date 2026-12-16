package io.github.vivekkumar9798.badge.compose.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import io.github.vivekkumar9798.badge.compose.R
import io.github.vivekkumar9798.badge.formatter.BadgeCountFormatter

@Composable
public fun CountBadge(
    count: Int,
    modifier: Modifier = Modifier,
    maxCount: Int = BadgeCountFormatter.DEFAULT_MAX_COUNT,
    dotOnly: Boolean = false,
    hideWhenZero: Boolean = true,
    containerColor: Color = CountBadgeDefaults.ContainerColor,
    contentColor: Color = CountBadgeDefaults.ContentColor,
    textStyle: TextStyle = CountBadgeDefaults.TextStyle,
) {
    if (count <= 0 && hideWhenZero) return
    val label = BadgeCountFormatter.format(count, maxCount)
    val description = if (dotOnly) {
        stringResource(R.string.badge_compose_unread_dot)
    } else {
        stringResource(R.string.badge_compose_unread_count, label)
    }
    val badge = modifier
        .clearAndSetSemantics { contentDescription = description }
        .background(containerColor, CircleShape)

    if (dotOnly) {
        Box(badge.size(8.dp))
    } else {
        Box(
            modifier = badge
                .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                .padding(horizontal = 5.dp, vertical = 1.dp),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(text = label, style = textStyle.merge(color = contentColor), maxLines = 1)
        }
    }
}
