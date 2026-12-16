package io.github.vivekkumar9798.badge.xml

import android.app.Activity
import android.view.View.MeasureSpec
import android.view.View.VISIBLE
import android.view.accessibility.AccessibilityNodeInfo
import io.github.vivekkumar9798.badge.BadgeManager
import io.github.vivekkumar9798.badge.xml.test.R as TestR
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BadgeViewTest {

    private lateinit var activity: Activity
    private lateinit var badge: BadgeView

    @Before
    fun setUp() {
        activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        badge = BadgeView(activity)
    }

    private fun measured(): Pair<Int, Int> {
        val any = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        badge.measure(any, any)
        return badge.measuredWidth to badge.measuredHeight
    }

    private fun spokenText(): CharSequence? =
        AccessibilityNodeInfo().also(badge::onInitializeAccessibilityNodeInfo).text

    @Test
    fun readsXmlAttributes() {
        val view = activity.layoutInflater.inflate(TestR.layout.test_attributes, null) as BadgeView
        assertEquals(12, view.count)
        assertEquals(9, view.maxCount)
        assertEquals(0xFF00FF00.toInt(), view.badgeColor)
        assertEquals(0xFF000000.toInt(), view.badgeTextColor)
        assertTrue(view.isDotOnly)
        assertFalse(view.isHiddenWhenZero)
        assertTrue(view.isFollowingSavedCount)
        assertEquals("chat", view.savedCountSource)
    }

    @Test
    fun zeroTakesNoSpaceUnlessAskedTo() {
        assertEquals(0 to 0, measured())
        assertEquals(VISIBLE, badge.visibility)
        badge.isHiddenWhenZero = false
        assertTrue(measured().first > 0)
    }

    @Test
    fun widthGrowsWithTheTextButIsNeverNarrowerThanTall() {
        badge.count = 5
        val (single, height) = measured()
        assertTrue(single >= height)
        badge.count = 100
        assertTrue(measured().first > single)
    }

    @Test
    fun dotIsSmallerThanANumber() {
        badge.count = 5
        val number = measured().first
        badge.isDotOnly = true
        assertTrue(measured().first in 1 until number)
    }

    @Test
    fun invalidValues() {
        badge.count = -4
        assertEquals(0, badge.count)
        badge.maxCount = 0
        assertEquals(1, badge.maxCount)
    }

    @Test
    fun drawsWithoutErrorWhenSqueezed() {
        badge.count = 5
        badge.setPadding(20, 20, 20, 20)
        badge.layout(0, 0, 10, 10)
        badge.draw(android.graphics.Canvas(android.graphics.Bitmap.createBitmap(10, 10, android.graphics.Bitmap.Config.ARGB_8888)))
    }

    @Test
    fun announcesTheCount() {
        assertNull(spokenText())
        badge.count = 120
        assertEquals("99+ unread", spokenText().toString())
        badge.isDotOnly = true
        assertEquals("New items", spokenText().toString())
        badge.contentDescription = "Messages"
        assertNull(spokenText())
    }

    @Test
    fun followsTheSavedCountOnlyWhileAttached() {
        BadgeManager.setCount(activity, 3)
        badge.isFollowingSavedCount = true
        assertEquals(0, badge.count)
        activity.setContentView(badge)
        assertEquals(3, badge.count)
        BadgeManager.setCount(activity, 8)
        assertEquals(8, badge.count)
        activity.setContentView(android.view.View(activity))
        BadgeManager.setCount(activity, 1)
        assertEquals(8, badge.count)
    }

    @Test
    fun updatesTheLauncherCountToo() {
        badge.setCountAndUpdateLauncher(6)
        assertEquals(6, badge.count)
        assertEquals(6, BadgeManager.getCount(activity))
    }

    @Test
    fun followsOneSource() {
        BadgeManager.setCount(activity, 3, "chat")
        BadgeManager.setCount(activity, 2, "orders")
        badge.savedCountSource = "chat"
        badge.isFollowingSavedCount = true
        activity.setContentView(badge)
        assertEquals(3, badge.count)
        BadgeManager.increment(activity, source = "orders")
        assertEquals(3, badge.count)
        badge.setCountAndUpdateLauncher(1)
        assertEquals(1, BadgeManager.getCount(activity, "chat"))
        assertEquals(4, BadgeManager.getCount(activity))
        badge.savedCountSource = null
        assertEquals(4, badge.count)
    }
}
