package io.github.vivekkumar9798.badge

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import io.github.vivekkumar9798.badge.model.BadgeNotification
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.model.UnsupportedReason
import io.github.vivekkumar9798.badge.testing.FakeLauncher
import io.github.vivekkumar9798.badge.testing.RecordingContentProvider
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock

@RunWith(RobolectricTestRunner::class)
class FallbackNotificationTest {

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val manager = app.getSystemService(NotificationManager::class.java)
    private val launcher = FakeLauncher(app)
    private val pixel = "com.google.android.apps.nexuslauncher"

    @Before
    fun setUp() {
        launcher.installAppIcon()
        launcher.setHome(pixel)
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        manager.createNotificationChannel(NotificationChannel("messages", "Messages", NotificationManager.IMPORTANCE_DEFAULT))
    }

    @After
    fun tearDown() {
        BadgeManager.clear(app)
    }

    private fun fallback(id: Int = 1, tag: String? = null, channel: String = "messages") = BadgeNotification(
        id,
        Notification.Builder(app, channel).setSmallIcon(android.R.drawable.ic_dialog_email).build(),
        tag,
    )

    private fun shown(id: Int = 1, tag: String? = null): Notification? = shadowOf(manager).getNotification(tag, id)

    private val sent = BadgeResult.Sent("notification")

    @Test
    fun isPostedWithTheTotalWhenTheLauncherNeedsIt() {
        BadgeManager.setCount(app, 2, "orders")
        assertEquals(sent, BadgeManager.increment(app, 3, fallback(), "chat"))
        assertEquals(5, shown()?.number)
    }

    @Test
    fun isNotPostedWhenTheLauncherTakesTheCount() {
        launcher.setHome("com.asus.launcher")
        assertEquals(BadgeResult.Sent("asus"), BadgeManager.setCount(app, 5, fallback()))
        assertNull(shown())
    }

    @Test
    fun coversUnknownAndFailingLaunchers() {
        launcher.setHome("com.unknown.home")
        assertEquals(sent, BadgeManager.setCount(app, 5, fallback()))
        launcher.setHome("com.huawei.android.launcher")
        launcher.addProvider("com.huawei.android.launcher.settings", RecordingContentProvider(failure = SecurityException()))
        assertEquals(sent, BadgeManager.setCount(app, 6, fallback()))
        assertEquals(6, shown()?.number)
    }

    @Test
    fun isNotPostedWithoutADefaultLauncher() {
        launcher.setHome("android")
        assertEquals(
            BadgeResult.Unsupported(UnsupportedReason.NO_DEFAULT_LAUNCHER),
            BadgeManager.setCount(app, 5, fallback()),
        )
        assertNull(shown())
    }

    @Test
    fun laterUpdatesChangeTheNumberWithoutAlertingAgain() {
        BadgeManager.setCount(app, 5, fallback())
        ShadowSystemClock.advanceBy(1, TimeUnit.MINUTES)
        assertEquals(sent, BadgeManager.decrement(app))
        assertEquals(4, shown()?.number)
        assertTrue(shown()!!.flags and Notification.FLAG_ONLY_ALERT_ONCE != 0)
    }

    @Test
    fun aDismissedNotificationStaysAway() {
        BadgeManager.setCount(app, 5, fallback())
        manager.cancel(1)
        ShadowSystemClock.advanceBy(1, TimeUnit.MINUTES)
        assertEquals(BadgeResult.NotificationOnly(pixel), BadgeManager.setCount(app, 4))
        assertNull(shown())
    }

    @Test
    fun zeroRemovesIt() {
        BadgeManager.setCount(app, 5, fallback(tag = "inbox"))
        assertNotNull(shown(tag = "inbox"))
        BadgeManager.clear(app)
        assertNull(shown(tag = "inbox"))
        BadgeManager.setCount(app, 5, fallback())
        BadgeManager.setCount(app, 0, fallback())
        assertNull(shown())
    }

    @Test
    fun onlyOneNotificationCarriesTheCount() {
        BadgeManager.setCount(app, 5, fallback(id = 1))
        BadgeManager.setCount(app, 6, fallback(id = 2))
        assertNull(shown(1))
        assertEquals(6, shown(2)?.number)
    }

    @Test
    fun isRemovedWhenANewLauncherTakesTheCount() {
        BadgeManager.setCount(app, 5, fallback())
        launcher.setHome("com.asus.launcher")
        BadgeManager.refresh(app)
        assertNull(shown())
    }

    @Test
    fun otherNotificationsAreLeftAlone() {
        manager.notify(7, fallback().notification)
        BadgeManager.setCount(app, 5)
        BadgeManager.clear(app)
        assertNotNull(shown(7))
    }

    @Test
    fun nothingIsPostedWhileSomethingBlocksTheBadge() {
        shadowOf(manager).setNotificationsEnabled(false)
        assertEquals(BadgeResult.NotificationOnly(pixel), BadgeManager.setCount(app, 5, fallback()))
        shadowOf(manager).setNotificationsEnabled(true)
        assertEquals(BadgeResult.NotificationOnly(pixel), BadgeManager.setCount(app, 5, fallback(channel = "missing")))
        assertNull(shown())
        assertEquals(5, BadgeManager.getCount(app))
    }

    @Test
    fun notificationErrorsDoNotReachTheApp() {
        val broken = object : android.content.ContextWrapper(app) {
            override fun getSystemService(name: String): Any? =
                if (name == Context.NOTIFICATION_SERVICE) error("broken") else super.getSystemService(name)
        }
        assertEquals(BadgeResult.NotificationOnly(pixel), BadgeManager.setCount(broken, 5, fallback()))
        assertNull(BadgeManager.findBlocker(broken, "messages"))
    }

    @Test
    fun asyncVersionPostsToo() {
        var result: BadgeResult? = null
        BadgeManager.incrementAsync(app, fallbackNotification = fallback(), source = "chat") { result = it }
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
        while (result == null && System.nanoTime() < deadline) shadowOf(Looper.getMainLooper()).idle()
        assertEquals(sent, result)
        assertEquals(1, shown()?.number)
    }

    @Test
    @Suppress("DEPRECATION")
    @Config(sdk = [24])
    fun worksWithoutChannelsOnOldAndroid() {
        val old = BadgeNotification(1, Notification.Builder(app).setSmallIcon(android.R.drawable.ic_dialog_email).build())
        assertEquals(sent, BadgeManager.setCount(app, 5, old))
        assertEquals(5, shown()?.number)
    }
}
