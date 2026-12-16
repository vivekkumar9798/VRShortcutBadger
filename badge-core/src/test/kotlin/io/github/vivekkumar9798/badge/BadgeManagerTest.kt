package io.github.vivekkumar9798.badge

import android.app.Application
import android.app.Notification
import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import io.github.vivekkumar9798.badge.listener.BadgeCountListener
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.model.BadgeSupport
import io.github.vivekkumar9798.badge.model.SupportLevel
import io.github.vivekkumar9798.badge.model.UnsupportedReason
import io.github.vivekkumar9798.badge.provider.BadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest
import io.github.vivekkumar9798.badge.testing.FakeLauncher
import io.github.vivekkumar9798.badge.testing.RecordingContentProvider
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
class BadgeManagerTest {

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val launcher = FakeLauncher(app)
    private val custom = RecordingBadgeProvider()

    private class RecordingBadgeProvider(
        override val launcherPackages: Set<String> = setOf("com.example.home"),
    ) : BadgeProvider {
        val requests = mutableListOf<BadgeRequest>()
        var answer: () -> BadgeResult = { BadgeResult.Applied("custom") }
        override val id = "custom"
        override fun apply(context: Context, request: BadgeRequest): BadgeResult {
            requests += request
            return answer()
        }
    }

    @Before
    fun setUp() {
        launcher.installAppIcon()
        launcher.setHome("com.example.home")
        BadgeManager.registerProvider(custom)
    }

    @After
    fun tearDown() = BadgeManager.unregisterProvider(custom)

    @Test
    fun countIsSavedAndDelivered() {
        assertEquals(BadgeResult.Applied("custom"), BadgeManager.setCount(app, 4))
        assertEquals(4, BadgeManager.getCount(app))
        assertEquals(BadgeRequest(launcher.activity, 4, "com.example.home"), custom.requests.single())
    }

    @Test
    fun incrementDecrementAndClear() {
        BadgeManager.setCount(app, 4)
        BadgeManager.increment(app)
        BadgeManager.increment(app, 5)
        BadgeManager.decrement(app, 3)
        BadgeManager.clear(app)
        assertEquals(listOf(4, 5, 10, 7, 0), custom.requests.map { it.count })
    }

    @Test
    fun countNeverLeavesItsRange() {
        BadgeManager.setCount(app, -5)
        assertEquals(0, BadgeManager.getCount(app))
        BadgeManager.decrement(app)
        assertEquals(0, BadgeManager.getCount(app))
        BadgeManager.setCount(app, Int.MAX_VALUE)
        BadgeManager.increment(app)
        assertEquals(Int.MAX_VALUE, BadgeManager.getCount(app))
    }

    @Test
    fun refreshSendsTheSavedCountAgain() {
        BadgeManager.setCount(app, 4)
        BadgeManager.refresh(app)
        assertEquals(listOf(4, 4), custom.requests.map { it.count })
    }

    @Test
    fun supportCheckDoesNotTouchTheBadge() {
        BadgeManager.setCount(app, 4)
        assertEquals(BadgeSupport(SupportLevel.DIRECT, "com.example.home", "custom"), BadgeManager.checkSupport(app))
        assertEquals(1, custom.requests.size)
        assertEquals(4, BadgeManager.getCount(app))
    }

    @Test
    fun launcherErrorsAreReturned() {
        val error = SecurityException("denied")
        custom.answer = { throw error }
        val result = BadgeManager.setCount(app, 4)
        assertEquals(BadgeResult.Failed("custom", error), result)
        assertFalse(result.isDelivered)
        assertEquals(4, BadgeManager.getCount(app))
    }

    @Test
    fun contentProviderErrorsAreReturned() {
        val error = SecurityException("denied")
        launcher.setHome("com.huawei.android.launcher")
        launcher.addProvider("com.huawei.android.launcher.settings", RecordingContentProvider(failure = error))
        assertEquals(BadgeResult.Failed("huawei", error), BadgeManager.setCount(app, 4))
    }

    @Test
    fun silentLauncherIsNotReportedAsApplied() {
        launcher.setHome("com.huawei.android.launcher")
        launcher.addProvider("com.huawei.android.launcher.settings", RecordingContentProvider(accepts = false))
        val result = BadgeManager.setCount(app, 4)
        assertEquals(BadgeResult.Sent("huawei"), result)
        assertTrue(result.isDelivered)
    }

    @Test
    fun unknownLauncherIsUnsupported() {
        launcher.setHome("com.unknown.home")
        assertEquals(BadgeResult.Unsupported(UnsupportedReason.LAUNCHER_NOT_SUPPORTED), BadgeManager.setCount(app, 1))
        assertEquals(BadgeSupport(SupportLevel.UNSUPPORTED, "com.unknown.home", null), BadgeManager.checkSupport(app))
        assertTrue(launcher.broadcasts().isEmpty())
    }

    @Test
    fun pixelLauncherIsNotificationOnly() {
        val pixel = "com.google.android.apps.nexuslauncher"
        launcher.setHome(pixel)
        assertEquals(BadgeResult.NotificationOnly(pixel), BadgeManager.setCount(app, 1))
        assertEquals(SupportLevel.NOTIFICATION_ONLY, BadgeManager.checkSupport(app).level)
    }

    @Test
    fun samsungWithoutBadgeServiceFallsBackToNotifications() {
        launcher.setHome("com.sec.android.app.launcher")
        assertEquals(BadgeResult.NotificationOnly("com.sec.android.app.launcher"), BadgeManager.setCount(app, 1))
    }

    @Test
    fun systemChooserMeansNoDefaultLauncher() {
        launcher.setHome("android")
        assertEquals(BadgeResult.Unsupported(UnsupportedReason.NO_DEFAULT_LAUNCHER), BadgeManager.setCount(app, 1))
    }

    @Test
    fun homeAppChangeIsNoticed() {
        BadgeManager.setCount(app, 1)
        launcher.setHome("com.asus.launcher")
        assertEquals(BadgeResult.Sent("asus"), BadgeManager.refresh(app))
    }

    @Test
    fun manufacturerServiceIsNotUsedForAnInstalledLauncher() {
        ReflectionHelpers.setStaticField(android.os.Build::class.java, "MANUFACTURER", "OPPO")
        val service = launcher.addProvider("com.android.badge")
        launcher.setHome("com.unknown.home", system = false)
        assertEquals(BadgeResult.Unsupported(UnsupportedReason.LAUNCHER_NOT_SUPPORTED), BadgeManager.setCount(app, 1))
        assertTrue(service.calls.isEmpty())
        launcher.setHome("com.android.launcher", system = true)
        assertEquals(BadgeResult.Applied("oppo"), BadgeManager.setCount(app, 1))
    }

    @Test
    fun realmeAndOnePlusUseTheOppoService() {
        launcher.addProvider("com.android.badge")
        launcher.setHome("com.android.launcher")
        for (manufacturer in listOf("realme", "OnePlus")) {
            ReflectionHelpers.setStaticField(android.os.Build::class.java, "MANUFACTURER", manufacturer)
            assertEquals(BadgeResult.Applied("oppo"), BadgeManager.setCount(app, 1))
        }
    }

    @Test
    fun oppoFamilyWithoutConfirmationAsksForANotification() {
        ReflectionHelpers.setStaticField(android.os.Build::class.java, "MANUFACTURER", "realme")
        launcher.addProvider("com.android.badge", RecordingContentProvider(accepts = false))
        launcher.setHome("com.android.launcher")
        assertEquals(BadgeResult.NotificationOnly("com.android.launcher"), BadgeManager.setCount(app, 1))
    }

    @Test
    fun customProviderWinsOverBuiltIn() {
        val override = RecordingBadgeProvider(setOf("com.asus.launcher"))
        launcher.setHome("com.asus.launcher")
        BadgeManager.registerProvider(override)
        try {
            assertEquals(BadgeResult.Applied("custom"), BadgeManager.setCount(app, 1))
        } finally {
            BadgeManager.unregisterProvider(override)
        }
    }

    @Test
    fun listenersHearOnlyRealChanges() {
        val heard = mutableListOf<Int>()
        val listener = BadgeCountListener { heard += it }
        BadgeManager.addCountListener(listener)
        BadgeManager.setCount(app, 2)
        BadgeManager.setCount(app, 2)
        BadgeManager.increment(app)
        BadgeManager.removeCountListener(listener)
        BadgeManager.clear(app)
        assertEquals(listOf(2, 3), heard)
    }

    @Test
    fun asyncUpdateSavesNowAndReportsOnTheMainThread() {
        val done = CountDownLatch(1)
        custom.answer = {
            assertFalse(Looper.myLooper() == Looper.getMainLooper())
            done.countDown()
            BadgeResult.Applied("custom")
        }
        var result: BadgeResult? = null
        BadgeManager.setCountAsync(app, 6) {
            assertSame(Looper.getMainLooper(), Looper.myLooper())
            result = it
        }
        assertEquals(6, BadgeManager.getCount(app))
        assertTrue(done.await(5, TimeUnit.SECONDS))
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
        while (result == null && System.nanoTime() < deadline) shadowOf(Looper.getMainLooper()).idle()
        assertEquals(BadgeResult.Applied("custom"), result)
    }

    @Test
    fun concurrentIncrementsAreNotLost() {
        val threads = List(8) { Thread { repeat(50) { BadgeManager.increment(app) } }.apply { start() } }
        threads.forEach(Thread::join)
        assertEquals(400, BadgeManager.getCount(app))
        assertEquals(400, custom.requests.last().count)
    }

    @Test
    fun lockedStorageIsReportedInsteadOfCrashing() {
        val locked = object : android.content.ContextWrapper(app) {
            override fun getApplicationContext(): Context = this
            override fun getSharedPreferences(name: String, mode: Int) =
                throw IllegalStateException("storage is locked")
        }
        assertEquals(0, BadgeManager.getCount(locked))
        val result = BadgeManager.setCount(locked, 3) as BadgeResult.Failed
        assertEquals(null, result.providerId)
        assertTrue(BadgeManager.refresh(locked) is BadgeResult.Failed)
        assertEquals(0, BadgeManager.applyToNotification(locked, Notification()).number)
        BadgeManager.setCountAsync(locked, 3)
        assertTrue(custom.requests.isEmpty())
    }

    @Test
    fun brokenPackageManagerIsReportedInsteadOfCrashing() {
        val broken = object : android.content.ContextWrapper(app) {
            override fun getPackageManager() = throw IllegalStateException("system server died")
        }
        assertTrue(BadgeManager.setCount(broken, 3) is BadgeResult.Failed)
        assertEquals(BadgeSupport(SupportLevel.UNSUPPORTED, null, null), BadgeManager.checkSupport(broken))
    }

    @Test
    fun faultyCustomProviderDoesNotBlockTheBuiltInOnes() {
        val faulty = object : BadgeProvider {
            override val id = "faulty"
            override val launcherPackages = setOf("com.asus.launcher")
            override fun isAvailable(context: Context, launcherPackage: String): Boolean = error("broken")
            override fun apply(context: Context, request: BadgeRequest): BadgeResult = error("broken")
        }
        launcher.setHome("com.asus.launcher")
        BadgeManager.registerProvider(faulty)
        try {
            assertEquals(BadgeResult.Sent("asus"), BadgeManager.setCount(app, 1))
        } finally {
            BadgeManager.unregisterProvider(faulty)
        }
    }

    @Test
    fun clearReachesTheLauncherEvenWhenTheSavedCountIsAlreadyZero() {
        BadgeManager.clear(app)
        assertEquals(listOf(0), custom.requests.map { it.count })
    }

    @Test
    fun negativeStepsDoNotOverflow() {
        BadgeManager.setCount(app, 5)
        BadgeManager.increment(app, Int.MIN_VALUE)
        assertEquals(0, BadgeManager.getCount(app))
        BadgeManager.decrement(app, Int.MIN_VALUE)
        assertEquals(Int.MAX_VALUE, BadgeManager.getCount(app))
    }

    @Test
    fun listenerMayChangeTheCountAndRemoveItself() {
        val heard = mutableListOf<Int>()
        lateinit var listener: BadgeCountListener
        listener = BadgeCountListener {
            heard += it
            BadgeManager.removeCountListener(listener)
            BadgeManager.setCount(app, 1)
        }
        BadgeManager.addCountListener(listener)
        BadgeManager.setCount(app, 9)
        assertEquals(listOf(9), heard)
        assertEquals(1, BadgeManager.getCount(app))
        assertEquals(1, custom.requests.last().count)
    }

    @Test
    fun rapidAsyncUpdatesEndOnTheLatestCount() {
        val done = CountDownLatch(50)
        custom.answer = { done.countDown(); BadgeResult.Applied("custom") }
        (1..50).forEach { BadgeManager.setCountAsync(app, it) }
        assertTrue(done.await(5, TimeUnit.SECONDS))
        assertEquals(50, custom.requests.last().count)
    }

    @Test
    fun notificationCarriesTheCount() {
        BadgeManager.setCount(app, 9)
        assertEquals(9, BadgeManager.applyToNotification(app, Notification()).number)
        assertEquals(0, BadgeManager.applyToNotification(app, Notification(), -1).number)
    }

    @Test
    @Config(sdk = [24])
    fun worksOnTheOldestSupportedAndroid() {
        assertEquals(BadgeResult.Applied("custom"), BadgeManager.setCount(app, 4))
        launcher.setHome("com.huawei.android.launcher")
        launcher.addProvider("com.huawei.android.launcher.settings")
        assertEquals(BadgeResult.Applied("huawei"), BadgeManager.refresh(app))
    }
}
