package io.github.vivekkumar9798.badge.sample.ui.xml

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.google.android.material.snackbar.Snackbar
import io.github.vivekkumar9798.badge.BadgeManager
import io.github.vivekkumar9798.badge.listener.BadgeCountListener
import io.github.vivekkumar9798.badge.listener.BadgeResultCallback
import io.github.vivekkumar9798.badge.sample.databinding.ActivityXmlSampleBinding
import io.github.vivekkumar9798.badge.sample.notification.BadgeNotifier
import io.github.vivekkumar9798.badge.sample.settings.BadgeSettings
import io.github.vivekkumar9798.badge.sample.text.toMessage
import io.github.vivekkumar9798.badge.sample.ui.compose.ComposeSampleActivity
import java.text.NumberFormat

class XmlSampleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityXmlSampleBinding
    private val notifier by lazy { BadgeNotifier(this) }
    private val countListener = BadgeCountListener(::showCount)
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

    override fun onStart() {
        super.onStart()
        BadgeManager.addCountListener(countListener)
        showCount(BadgeManager.getCount(this))
        binding.launcherText.text = BadgeManager.checkSupport(this).toMessage(this)
    }

    override fun onStop() {
        BadgeManager.removeCountListener(countListener)
        super.onStop()
    }

    private fun showCount(count: Int) = with(binding) {
        countText.text = NumberFormat.getIntegerInstance().format(count)
        removeOneButton.isEnabled = count > 0
        clearButton.isEnabled = count > 0
    }

    private fun setUpButtons() = with(binding) {
        val showResult = BadgeResultCallback { resultText.text = it.toMessage(this@XmlSampleActivity) }
        addOneButton.setOnClickListener { BadgeManager.incrementAsync(it.context, callback = showResult) }
        removeOneButton.setOnClickListener { BadgeManager.decrementAsync(it.context, callback = showResult) }
        addHundredButton.setOnClickListener { BadgeManager.incrementAsync(it.context, 100, showResult) }
        clearButton.setOnClickListener { BadgeManager.clearAsync(it.context, showResult) }
        notificationButton.setOnClickListener { requestPermissionAndPost() }
        settingsButton.setOnClickListener { BadgeSettings.open(it.context) }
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
        Snackbar.make(binding.root, notifier.postCurrentCount().toMessage(this), Snackbar.LENGTH_LONG).show()
    }

    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            binding.toolbar.updatePadding(left = bars.left, top = bars.top, right = bars.right)
            val sideInset = controlsPadding + maxOf(bars.left, bars.right)
            binding.controls.updatePadding(left = sideInset, right = sideInset)
            binding.scroll.updatePadding(bottom = bars.bottom)
            insets
        }
    }

    private val controlsPadding by lazy { binding.controls.paddingLeft }
}
