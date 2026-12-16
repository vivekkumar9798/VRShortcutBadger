package io.github.vivekkumar9798.badge.xml

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.vivekkumar9798.badge.BadgeManager
import io.github.vivekkumar9798.badge.xml.test.R
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BadgeViewInLayoutTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @After
    fun tearDown() {
        BadgeManager.clear(ApplicationProvider.getApplicationContext())
    }

    @Test
    fun badgeFollowsTheSavedCountAndDrawsItself() {
        BadgeManager.setCount(ApplicationProvider.getApplicationContext(), 5)
        ActivityScenario.launch(BadgeTestActivity::class.java).use { scenario ->
            instrumentation.waitForIdleSync()
            var widthForFive = 0
            scenario.onActivity { activity ->
                val badge = activity.findViewById<BadgeView>(R.id.badge)
                val icon = activity.findViewById<View>(R.id.icon)
                assertEquals(5, badge.count)
                assertEquals(icon.right, (badge.left + badge.right) / 2)
                assertEquals(icon.top, (badge.top + badge.bottom) / 2)
                widthForFive = badge.width

                val bitmap = Bitmap.createBitmap(badge.width, badge.height, Bitmap.Config.ARGB_8888)
                badge.draw(Canvas(bitmap))
                assertEquals(0xFF00FF00.toInt(), bitmap.getPixel(2, badge.height / 2))

                BadgeManager.setCount(activity, 250)
            }
            instrumentation.waitForIdleSync()
            scenario.onActivity { activity ->
                val badge = activity.findViewById<BadgeView>(R.id.badge)
                assertTrue(badge.width > widthForFive)
                BadgeManager.clear(activity)
            }
            instrumentation.waitForIdleSync()
            scenario.onActivity { assertEquals(0, it.findViewById<View>(R.id.badge).width) }
        }
    }
}
