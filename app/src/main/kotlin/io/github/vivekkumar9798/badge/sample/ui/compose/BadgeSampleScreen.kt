package io.github.vivekkumar9798.badge.sample.ui.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.vivekkumar9798.badge.BadgeManager
import io.github.vivekkumar9798.badge.compose.component.CountBadge
import io.github.vivekkumar9798.badge.compose.state.rememberBadgeState
import io.github.vivekkumar9798.badge.sample.R
import io.github.vivekkumar9798.badge.sample.text.toMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BadgeSampleScreen() {
    val context = LocalContext.current
    val badge = rememberBadgeState()
    val support = remember(context) { BadgeManager.checkSupport(context) }

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.title_compose)) }) }) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(insets)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BadgedBox(badge = { CountBadge(count = badge.count) }, modifier = Modifier.padding(24.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_inbox),
                    contentDescription = stringResource(R.string.inbox),
                    modifier = Modifier.size(72.dp),
                )
            }
            Text(support.toMessage(context), textAlign = TextAlign.Center)
            Text(badge.lastResult.toMessage(context), textAlign = TextAlign.Center)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledTonalButton(onClick = { badge.decrement() }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.remove_one))
                }
                Button(onClick = { badge.increment() }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.add_one))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledTonalButton(onClick = { badge.clear() }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.clear))
                }
                FilledTonalButton(onClick = { badge.increment(100) }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.add_hundred))
                }
            }
        }
    }
}
