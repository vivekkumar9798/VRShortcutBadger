package io.github.vivekkumar9798.badge.sample.ui.compose.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.vivekkumar9798.badge.compose.state.BadgeState
import io.github.vivekkumar9798.badge.sample.R
import java.text.NumberFormat

@Composable
fun CountControls(badge: BadgeState, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(
                onClick = { badge.decrement() },
                enabled = badge.count > 0,
                modifier = Modifier.size(72.dp),
            ) {
                Icon(painterResource(R.drawable.ic_remove), stringResource(R.string.remove_one), Modifier.size(28.dp))
            }
            Text(
                text = NumberFormat.getIntegerInstance().format(badge.count),
                modifier = Modifier
                    .weight(1f)
                    .clearAndSetSemantics { },
                maxLines = 1,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.displayMedium,
            )
            FilledIconButton(onClick = { badge.increment() }, modifier = Modifier.size(72.dp)) {
                Icon(painterResource(R.drawable.ic_add), stringResource(R.string.add_one), Modifier.size(28.dp))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val button = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
            FilledTonalButton(onClick = { badge.clear() }, enabled = badge.count > 0, modifier = button) {
                Text(stringResource(R.string.clear))
            }
            FilledTonalButton(onClick = { badge.increment(100) }, modifier = button) {
                Text(stringResource(R.string.add_hundred))
            }
        }
    }
}
