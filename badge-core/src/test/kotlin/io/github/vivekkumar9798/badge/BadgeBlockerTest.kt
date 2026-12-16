package io.github.vivekkumar9798.badge

import android.Manifest
import android.app.Activity
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.ContextWrapper
import android.content.Intent
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import io.github.vivekkumar9798.badge.model.BadgeBlocker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class BadgeBlockerTest {

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val manager = app.getSystemService(NotificationManager::class.java)

    private fun channel(
        importance: Int = NotificationManager.IMPORTANCE_DEFAULT,
        change: NotificationChannel.() -> Unit = {},
    ) = manager.createNotificationChannel(NotificationChannel("messages", "Messages", importance).apply(change))

    private fun blocker() = BadgeManager.findBlocker(app, "messages")

    @Test
    fun nothingBlocksAHealthyChannel() {
        channel()
        assertNull(blocker())
    }

    @Test
    fun missingPermissionAndDisabledNotificationsAreToldApart() {
        channel()
        shadowOf(manager).setNotificationsEnabled(false)
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertEquals(BadgeBlocker.PERMISSION_MISSING, blocker())
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertEquals(BadgeBlocker.NOTIFICATIONS_OFF, blocker())
    }

    @Test
    fun channelProblemsAreFound() {
        assertEquals(BadgeBlocker.CHANNEL_MISSING, blocker())
        channel(NotificationManager.IMPORTANCE_NONE)
        assertEquals(BadgeBlocker.CHANNEL_OFF, blocker())
    }

    @Test
    fun channelWithoutBadgesIsFound() {
        channel { setShowBadge(false) }
        assertEquals(BadgeBlocker.CHANNEL_BADGE_OFF, blocker())
    }

    @Test
    fun channelInAnOpenGroupIsFine() {
        manager.createNotificationChannelGroup(NotificationChannelGroup("group", "Group"))
        channel { group = "group" }
        assertNull(blocker())
    }

    @Test
    @Config(sdk = [24])
    fun channelsAreIgnoredOnOldAndroid() = assertNull(blocker())

    @Test
    fun settingsOpenForTheChannelOrTheApp() {
        channel()
        assertTrue(BadgeManager.openSettings(app, "messages"))
        val first = shadowOf(app).nextStartedActivity
        assertEquals(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS, first.action)
        assertTrue(first.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
        BadgeManager.openSettings(app, "missing")
        assertEquals(Settings.ACTION_APP_NOTIFICATION_SETTINGS, shadowOf(app).nextStartedActivity.action)
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        BadgeManager.openSettings(activity)
        assertEquals(0, shadowOf(activity).nextStartedActivity.flags and Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    @Test
    @Config(sdk = [24])
    fun oldAndroidOpensTheAppDetails() {
        BadgeManager.openSettings(app)
        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, shadowOf(app).nextStartedActivity.action)
    }

    @Test
    fun missingSettingsScreensFallBackWithoutCrashing() {
        val opened = mutableListOf<String?>()
        val limited = object : ContextWrapper(app) {
            override fun startActivity(intent: Intent) {
                opened += intent.action
                throw ActivityNotFoundException()
            }
        }
        assertFalse(BadgeManager.openSettings(limited))
        assertEquals(
            listOf(Settings.ACTION_APP_NOTIFICATION_SETTINGS, Settings.ACTION_APPLICATION_DETAILS_SETTINGS),
            opened,
        )
    }
}
