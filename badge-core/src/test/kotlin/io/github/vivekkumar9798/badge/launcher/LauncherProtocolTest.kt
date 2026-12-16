package io.github.vivekkumar9798.badge.launcher

import android.app.Application
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import io.github.vivekkumar9798.badge.BadgeManager
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.testing.FakeLauncher
import io.github.vivekkumar9798.badge.testing.RecordingContentProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
class LauncherProtocolTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val launcher = FakeLauncher(app)
    private val entry = launcher.activity.className

    @Before
    fun setUp() = launcher.installAppIcon()

    private fun sendBroadcastCount(home: String, id: String, count: Int = 7): List<Intent> {
        launcher.setHome(home)
        val alreadySent = launcher.broadcasts().size
        assertEquals(BadgeResult.Sent(id), BadgeManager.setCount(app, count))
        return launcher.broadcasts().drop(alreadySent).onEach { assertEquals(home, it.`package`) }
    }

    private fun assertStandard(intent: Intent) {
        assertEquals("android.intent.action.BADGE_COUNT_UPDATE", intent.action)
        assertEquals(7, intent.getIntExtra("badge_count", -1))
        assertEquals(app.packageName, intent.getStringExtra("badge_count_package_name"))
        assertEquals(entry, intent.getStringExtra("badge_count_class_name"))
    }

    private fun assertSony(intent: Intent) {
        val prefix = "com.sonyericsson.home.intent.extra.badge."
        assertEquals("com.sonyericsson.home.action.UPDATE_BADGE", intent.action)
        assertEquals(app.packageName, intent.getStringExtra(prefix + "PACKAGE_NAME"))
        assertEquals(entry, intent.getStringExtra(prefix + "ACTIVITY_NAME"))
        assertEquals("7", intent.getStringExtra(prefix + "MESSAGE"))
        assertTrue(intent.getBooleanExtra(prefix + "SHOW_MESSAGE", false))
    }

    @Test
    fun standardLaunchers() {
        for (home in listOf("fr.neamar.kiss", "com.quaap.launchtime", "com.lge.launcher2")) {
            launcher.addReceiver(home, "android.intent.action.BADGE_COUNT_UPDATE")
            assertStandard(sendBroadcastCount(home, "standard").single())
        }
    }

    @Test
    fun unknownLauncherWithStandardReceiver() {
        launcher.addReceiver("com.example.home", "android.intent.action.BADGE_COUNT_UPDATE")
        assertStandard(sendBroadcastCount("com.example.home", "standard").single())
    }

    @Test
    fun adw() {
        val intent = sendBroadcastCount("org.adw.launcher", "adw").single()
        assertEquals("org.adw.launcher.counter.SEND", intent.action)
        assertEquals(app.packageName, intent.getStringExtra("PNAME"))
        assertEquals(entry, intent.getStringExtra("CNAME"))
        assertEquals(7, intent.getIntExtra("COUNT", -1))
    }

    @Test
    fun apex() {
        val intent = sendBroadcastCount("com.anddoes.launcher", "apex").single()
        assertEquals("com.anddoes.launcher.COUNTER_CHANGED", intent.action)
        assertEquals(app.packageName, intent.getStringExtra("package"))
        assertEquals(entry, intent.getStringExtra("class"))
        assertEquals(7, intent.getIntExtra("count", -1))
    }

    @Test
    fun asus() = assertSony(sendBroadcastCount("com.asus.launcher", "asus").single())

    @Test
    fun htcGetsBothBroadcasts() {
        val (notification, shortcut) = sendBroadcastCount("com.htc.launcher", "htc")
        assertEquals("com.htc.launcher.action.SET_NOTIFICATION", notification.action)
        assertEquals(launcher.activity.flattenToShortString(), notification.getStringExtra("com.htc.launcher.extra.COMPONENT"))
        assertEquals(7, notification.getIntExtra("com.htc.launcher.extra.COUNT", -1))
        assertEquals("com.htc.launcher.action.UPDATE_SHORTCUT", shortcut.action)
        assertEquals(app.packageName, shortcut.getStringExtra("packagename"))
        assertEquals(7, shortcut.getIntExtra("count", -1))
    }

    @Test
    fun vivo() {
        val intent = sendBroadcastCount("com.bbk.launcher2", "vivo").single()
        assertEquals("launcher.action.CHANGE_APPLICATION_NOTIFICATION_NUM", intent.action)
        assertEquals(app.packageName, intent.getStringExtra("packageName"))
        assertEquals(entry, intent.getStringExtra("className"))
        assertEquals(7, intent.getIntExtra("notificationNum", -1))
    }

    @Test
    fun sonyWithoutProviderUsesBroadcast() =
        assertSony(sendBroadcastCount("com.sonyericsson.home", "sony").single())

    @Test
    fun sonyWithProviderInsertsRow() {
        val provider = launcher.addProvider("com.sonymobile.home.resourceprovider")
        launcher.setHome("com.sonymobile.home")
        assertEquals(BadgeResult.Applied("sony"), BadgeManager.setCount(app, 7))
        val (uri, row) = provider.inserts.single()
        assertEquals("content://com.sonymobile.home.resourceprovider/badge", uri.toString())
        assertEquals(7, row.getAsInteger("badge_count"))
        assertEquals(app.packageName, row.getAsString("package_name"))
        assertEquals(entry, row.getAsString("activity_name"))
    }

    @Test
    fun samsungPrefersBroadcast() {
        val provider = launcher.addProvider("com.sec.badge")
        launcher.addReceiver("com.sec.android.app.launcher", "android.intent.action.BADGE_COUNT_UPDATE")
        assertStandard(sendBroadcastCount("com.sec.android.app.launcher", "samsung").single())
        assertTrue(provider.inserts.isEmpty())
    }

    @Test
    fun samsungInsertsFirstRow() {
        val provider = launcher.addProvider("com.sec.badge")
        launcher.setHome("com.sec.android.app.launcher")
        assertEquals(BadgeResult.Applied("samsung"), BadgeManager.setCount(app, 7))
        val (uri, row) = provider.inserts.single()
        assertEquals("content://com.sec.badge/apps?notify=true", uri.toString())
        assertEquals(7, row.getAsInteger("badgecount"))
        assertEquals(app.packageName, row.getAsString("package"))
        assertEquals(entry, row.getAsString("class"))
    }

    @Test
    fun samsungUpdatesExistingRow() {
        val provider = launcher.addProvider("com.sec.badge", RecordingContentProvider(existingRows = 1))
        launcher.setHome("com.sec.android.app.launcher")
        assertEquals(BadgeResult.Applied("samsung"), BadgeManager.setCount(app, 7))
        assertEquals(7, provider.updates.single().second.getAsInteger("badgecount"))
        assertTrue(provider.inserts.isEmpty())
    }

    private fun callCount(home: String, authority: String, id: String): RecordingContentProvider.Call {
        val provider = launcher.addProvider(authority)
        launcher.setHome(home)
        assertEquals(BadgeResult.Applied(id), BadgeManager.setCount(app, 7))
        return provider.calls.single()
    }

    @Test
    fun huawei() = assertHuaweiCall(
        callCount("com.huawei.android.launcher", "com.huawei.android.launcher.settings", "huawei"),
    )

    @Test
    fun honor() = assertHuaweiCall(
        callCount("com.hihonor.android.launcher", "com.hihonor.android.launcher.settings", "honor"),
    )

    private fun assertHuaweiCall(call: RecordingContentProvider.Call) {
        assertEquals("change_badge", call.method)
        assertEquals(app.packageName, call.extras?.getString("package"))
        assertEquals(entry, call.extras?.getString("class"))
        assertEquals(7, call.extras?.getInt("badgenumber"))
    }

    @Test
    fun oppo() = assertAppBadgeCount(callCount("com.oppo.launcher", "com.android.badge", "oppo"))

    @Test
    fun zuk() = assertAppBadgeCount(callCount("com.zui.launcher", "com.android.badge", "zuk"))

    private fun assertAppBadgeCount(call: RecordingContentProvider.Call) {
        assertEquals("setAppBadgeCount", call.method)
        assertEquals(7, call.extras?.getInt("app_badge_count"))
    }

    @Test
    fun zteIsFoundByManufacturer() {
        ReflectionHelpers.setStaticField(android.os.Build::class.java, "MANUFACTURER", "ZTE")
        val call = callCount("com.android.launcher3", "com.android.launcher3.cornermark.unreadbadge", "zte")
        assertEquals("setAppUnreadCount", call.method)
        assertEquals(7, call.extras?.getInt("app_badge_count"))
        assertEquals(launcher.activity.flattenToString(), call.extras?.getString("app_badge_component_name"))
    }

    @Test
    fun yandex() {
        val call = callCount("com.yandex.launcher", "com.yandex.launcher.badges_external", "yandex")
        assertEquals("setBadgeNumber", call.method)
        assertEquals(app.packageName, call.extras?.getString("package"))
        assertEquals(entry, call.extras?.getString("class"))
        assertEquals("7", call.extras?.getString("badges_count"))
    }

    @Test
    fun nova() {
        val provider = launcher.addProvider("com.teslacoilsw.notifier")
        launcher.setHome("com.teslacoilsw.launcher")
        assertEquals(BadgeResult.Applied("nova"), BadgeManager.setCount(app, 7))
        val (uri, row) = provider.inserts.single()
        assertEquals("content://com.teslacoilsw.notifier/unread_count", uri.toString())
        assertEquals("${app.packageName}/$entry", row.getAsString("tag"))
        assertEquals(7, row.getAsInteger("count"))
    }

    @Test
    fun everythingMe() {
        val provider = launcher.addProvider("me.everything.badger")
        launcher.setHome("me.everything.launcher")
        assertEquals(BadgeResult.Applied("everythingme"), BadgeManager.setCount(app, 7))
        val (uri, row) = provider.inserts.single()
        assertEquals("content://me.everything.badger/apps", uri.toString())
        assertEquals(app.packageName, row.getAsString("package_name"))
        assertEquals(entry, row.getAsString("activity_name"))
        assertEquals(7, row.getAsInteger("count"))
    }
}
