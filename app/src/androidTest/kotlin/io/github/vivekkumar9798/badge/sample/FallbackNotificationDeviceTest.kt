package io.github.vivekkumar9798.badge.sample

import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.vivekkumar9798.badge.BadgeManager
import io.github.vivekkumar9798.badge.model.BadgeNotification
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.model.SupportLevel
import io.github.vivekkumar9798.badge.sample.notification.BadgeNotifier
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FallbackNotificationDeviceTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val manager = context.getSystemService(NotificationManager::class.java)
    private val sent = BadgeResult.Sent("notification")

    @Before
    fun setUp() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            InstrumentationRegistry.getInstrumentation().uiAutomation
                .grantRuntimePermission(context.packageName, "android.permission.POST_NOTIFICATIONS")
        }
        assumeTrue(BadgeManager.checkSupport(context).level == SupportLevel.NOTIFICATION_ONLY)
        BadgeManager.clear(context)
    }

    @After
    fun tearDown() {
        BadgeManager.clear(context)
    }

    private fun fallback() = BadgeNotification(
        id = 41,
        notification = NotificationCompat.Builder(context, BadgeNotifier.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Test")
            .build(),
        tag = "test",
    )

    private fun shownNumber(): Int? =
        manager.activeNotifications.firstOrNull { it.id == 41 && it.tag == "test" }?.notification?.number

    private fun waitForNumber(expected: Int?) {
        val end = SystemClock.elapsedRealtime() + 5_000
        while (shownNumber() != expected && SystemClock.elapsedRealtime() < end) SystemClock.sleep(50)
        assertEquals(expected, shownNumber())
    }

    @Test
    fun numberFollowsTheSources() {
        assertNull(BadgeManager.findBlocker(context, BadgeNotifier.CHANNEL_ID))
        BadgeManager.setCount(context, 2, "orders")
        assertEquals(sent, BadgeManager.setCount(context, 3, fallback(), "chat"))
        assertEquals(sent, BadgeManager.decrement(context, source = "chat"))
        waitForNumber(4)
        BadgeManager.clear(context, "chat")
        waitForNumber(2)
        BadgeManager.clear(context)
        waitForNumber(null)
    }

    @Test
    fun dismissedNotificationDoesNotComeBack() {
        BadgeManager.setCount(context, 3, fallback())
        waitForNumber(3)
        manager.cancel("test", 41)
        waitForNumber(null)
        SystemClock.sleep(1_100)
        BadgeManager.setCount(context, 2)
        SystemClock.sleep(500)
        assertNull(shownNumber())
    }
}
