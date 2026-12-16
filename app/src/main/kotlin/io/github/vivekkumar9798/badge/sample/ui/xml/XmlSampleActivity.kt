package io.github.vivekkumar9798.badge.sample.ui.xml

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import io.github.vivekkumar9798.badge.BadgeManager
import io.github.vivekkumar9798.badge.listener.BadgeResultCallback
import io.github.vivekkumar9798.badge.sample.R
import io.github.vivekkumar9798.badge.sample.databinding.ActivityXmlSampleBinding
import io.github.vivekkumar9798.badge.sample.notification.BadgeNotifier
import io.github.vivekkumar9798.badge.sample.text.toMessage
import io.github.vivekkumar9798.badge.sample.ui.compose.ComposeSampleActivity

class XmlSampleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityXmlSampleBinding
    private val notifier by lazy { BadgeNotifier(this) }
    private val permissionRequest = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        postNotification()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityXmlSampleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets()
        setUpButtons()
    }

    override fun onResume() {
        super.onResume()
        binding.launcherText.text = BadgeManager.checkSupport(this).toMessage(this)
    }

    private fun setUpButtons() = with(binding) {
        val showResult = BadgeResultCallback { resultText.text = it.toMessage(this@XmlSampleActivity) }
        addOneButton.setOnClickListener { BadgeManager.incrementAsync(it.context, callback = showResult) }
        removeOneButton.setOnClickListener { BadgeManager.decrementAsync(it.context, callback = showResult) }
        addHundredButton.setOnClickListener { BadgeManager.incrementAsync(it.context, 100, showResult) }
        clearButton.setOnClickListener { BadgeManager.clearAsync(it.context, showResult) }
        notificationButton.setOnClickListener { requestPermissionAndPost() }
        composeButton.setOnClickListener { startActivity(Intent(it.context, ComposeSampleActivity::class.java)) }
    }

    private fun requestPermissionAndPost() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && notifier.needsPermission()) {
            permissionRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            postNotification()
        }
    }

    private fun postNotification() {
        if (!notifier.postCurrentCount()) {
            Toast.makeText(this, R.string.notifications_blocked, Toast.LENGTH_SHORT).show()
        }
    }

    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.updatePadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }
    }
}
