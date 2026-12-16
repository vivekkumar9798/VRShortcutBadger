package io.github.vivekkumar9798.badge.sample.ui.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class ComposeSampleActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BadgeSampleTheme {
                BadgeSampleScreen(onBack = onBackPressedDispatcher::onBackPressed)
            }
        }
    }
}
