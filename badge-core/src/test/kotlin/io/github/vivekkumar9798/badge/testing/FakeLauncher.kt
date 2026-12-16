package io.github.vivekkumar9798.badge.testing

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.ProviderInfo
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowContentResolver

internal class FakeLauncher(private val app: Application) {
    private val packages = shadowOf(app.packageManager)
    private var home: ComponentName? = null
    val activity = ComponentName(app.packageName, "com.example.EntryActivity")

    fun installAppIcon() {
        val filter = IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        packages.addActivityIfNotPresent(activity)
        packages.addIntentFilterForActivity(activity, filter)
    }

    fun setHome(packageName: String, system: Boolean = true) {
        home?.let(packages::removeActivity)
        val component = ComponentName(packageName, "$packageName.Home")
        val info = ActivityInfo().apply {
            this.packageName = packageName
            name = component.className
            exported = true
            applicationInfo = applicationInfo(packageName, system)
        }
        packages.addOrUpdateActivity(info)
        packages.addIntentFilterForActivity(
            component,
            IntentFilter(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addCategory(Intent.CATEGORY_DEFAULT)
            },
        )
        home = component
    }

    fun addReceiver(packageName: String, action: String) {
        val component = ComponentName(packageName, "$packageName.BadgeReceiver")
        val info = ActivityInfo().apply {
            this.packageName = packageName
            name = component.className
            exported = true
            applicationInfo = applicationInfo(packageName, system = true)
        }
        packages.addOrUpdateReceiver(info)
        packages.addIntentFilterForReceiver(component, IntentFilter(action))
    }

    fun addProvider(authority: String, provider: RecordingContentProvider = RecordingContentProvider()): RecordingContentProvider {
        val info = ProviderInfo().apply {
            this.authority = authority
            packageName = authority
            name = "BadgeProvider"
            applicationInfo = ApplicationInfo().apply { packageName = authority }
            exported = true
        }
        packages.addOrUpdateProvider(info)
        ShadowContentResolver.registerProviderInternal(authority, provider)
        return provider
    }

    fun broadcasts(): List<Intent> = shadowOf(app).broadcastIntents

    private fun applicationInfo(name: String, system: Boolean) = ApplicationInfo().apply {
        packageName = name
        flags = if (system) ApplicationInfo.FLAG_SYSTEM else 0
    }
}
