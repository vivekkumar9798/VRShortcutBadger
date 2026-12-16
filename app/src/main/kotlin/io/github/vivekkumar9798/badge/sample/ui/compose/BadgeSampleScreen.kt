package io.github.vivekkumar9798.badge.sample.ui.compose

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.vivekkumar9798.badge.BadgeManager
import io.github.vivekkumar9798.badge.compose.state.rememberBadgeState
import io.github.vivekkumar9798.badge.sample.R
import io.github.vivekkumar9798.badge.sample.notification.BadgeNotifier
import io.github.vivekkumar9798.badge.sample.settings.BadgeSettings
import io.github.vivekkumar9798.badge.sample.text.toMessage
import io.github.vivekkumar9798.badge.sample.ui.compose.component.CountControls
import io.github.vivekkumar9798.badge.sample.ui.compose.component.HomePreview
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BadgeSampleScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val badge = rememberBadgeState()
    val support = remember(context) { BadgeManager.checkSupport(context) }
    val notifier = remember(context) { BadgeNotifier(context) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun postNotification() {
        val message = notifier.postCurrentCount().toMessage(context)
        scope.launch { snackbar.showSnackbar(message) }
    }

    val permissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        postNotification()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_compose)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorResource(R.color.home_background),
                    scrolledContainerColor = colorResource(R.color.home_background),
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HomePreview(count = badge.count)
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 28.dp, end = 24.dp, bottom = 24.dp),
            ) {
                CountControls(badge)
                Text(
                    text = badge.lastResult.toMessage(context),
                    modifier = Modifier
                        .padding(top = 28.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = support.toMessage(context),
                    modifier = Modifier.padding(top = 4.dp, bottom = 24.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val wide = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && notifier.needsPermission()) {
                                permissionRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                postNotification()
                            }
                        },
                        modifier = wide,
                    ) {
                        Text(stringResource(R.string.post_notification))
                    }
                    OutlinedButton(
                        onClick = { BadgeSettings.open(context) },
                        modifier = wide,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Text(stringResource(R.string.badge_settings))
                    }
                }
            }
        }
    }
}
