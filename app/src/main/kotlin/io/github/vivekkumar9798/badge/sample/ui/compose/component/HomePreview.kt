package io.github.vivekkumar9798.badge.sample.ui.compose.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import io.github.vivekkumar9798.badge.compose.component.CountBadge
import io.github.vivekkumar9798.badge.sample.R

@Composable
fun HomePreview(count: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colorResource(R.color.home_background))
            .padding(top = 32.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppPlaceholder()
            BadgedAppIcon(count)
            AppPlaceholder()
        }
        Text(
            text = stringResource(R.string.app_name),
            color = colorResource(R.color.home_label),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun BadgedAppIcon(count: Int) {
    val context = LocalContext.current
    val icon = remember(context) {
        context.packageManager.getApplicationIcon(context.applicationInfo).toBitmap().asImageBitmap()
    }
    Box {
        Image(bitmap = icon, contentDescription = null, modifier = Modifier.size(96.dp))
        CountBadge(
            count = count,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 8.dp, y = (-8).dp),
            textStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
        )
    }
}

@Composable
private fun AppPlaceholder() {
    Box(
        Modifier
            .size(56.dp)
            .background(colorResource(R.color.home_placeholder), RoundedCornerShape(18.dp)),
    )
}
