package io.github.vivekkumar9798.badge

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.model.UnsupportedReason
import io.github.vivekkumar9798.badge.testing.FakeLauncher
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BadgeManagerNoIconTest {

    @Test
    fun appWithoutLauncherActivityIsUnsupported() {
        val app: Application = ApplicationProvider.getApplicationContext()
        FakeLauncher(app).setHome("com.asus.launcher")
        assertEquals(BadgeResult.Unsupported(UnsupportedReason.NO_LAUNCHER_ACTIVITY), BadgeManager.setCount(app, 1))
        assertEquals(1, BadgeManager.getCount(app))
    }
}
