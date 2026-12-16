package io.github.vivekkumar9798.badge

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.github.vivekkumar9798.badge.listener.BadgeCountListener
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BadgeSourceTest {

    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun totalIsTheSumOfAllSources() {
        BadgeManager.setCount(app, 3, "chat")
        BadgeManager.setCount(app, 2, "orders")
        BadgeManager.increment(app)
        assertEquals(6, BadgeManager.getCount(app))
        assertEquals(3, BadgeManager.getCount(app, "chat"))
        BadgeManager.clear(app, "chat")
        assertEquals(3, BadgeManager.getCount(app))
        assertEquals(0, BadgeManager.getCount(app, "chat"))
        assertEquals(2, BadgeManager.getCount(app, "orders"))
    }

    @Test
    fun sourcesChangeOnTheirOwn() {
        BadgeManager.increment(app, source = "chat")
        BadgeManager.increment(app, by = 4, source = "chat")
        BadgeManager.decrement(app, by = 2, source = "chat")
        BadgeManager.decrement(app, by = 9, source = "orders")
        assertEquals(3, BadgeManager.getCount(app, "chat"))
        assertEquals(0, BadgeManager.getCount(app, "orders"))
        assertEquals(3, BadgeManager.getCount(app))
    }

    @Test
    fun settingTheWholeBadgeReplacesTheSources() {
        BadgeManager.setCount(app, 3, "chat")
        BadgeManager.setCount(app, 5)
        assertEquals(5, BadgeManager.getCount(app))
        assertEquals(0, BadgeManager.getCount(app, "chat"))
        BadgeManager.setCount(app, 3, "chat")
        BadgeManager.clear(app)
        assertEquals(0, BadgeManager.getCount(app))
    }

    @Test
    fun decrementWithoutASourceLeavesSourcesAlone() {
        BadgeManager.setCount(app, 3, "chat")
        BadgeManager.increment(app)
        BadgeManager.decrement(app, 5)
        assertEquals(3, BadgeManager.getCount(app))
    }

    @Test
    fun hugeSourcesDoNotOverflow() {
        BadgeManager.setCount(app, Int.MAX_VALUE, "chat")
        BadgeManager.setCount(app, Int.MAX_VALUE, "orders")
        assertEquals(Int.MAX_VALUE, BadgeManager.getCount(app))
        BadgeManager.setCount(app, -4, "chat")
        assertEquals(0, BadgeManager.getCount(app, "chat"))
    }

    @Test
    fun anyNameWorks() {
        for (name in listOf("", "count", "source:chat", "चैट")) BadgeManager.setCount(app, 1, name)
        assertEquals(4, BadgeManager.getCount(app))
    }

    @Test
    fun countSavedByVersionOneIsKept() {
        app.getSharedPreferences("io.github.vivekkumar9798.badge", Context.MODE_PRIVATE).edit().putInt("count", 7).commit()
        assertEquals(7, BadgeManager.getCount(app))
        BadgeManager.increment(app, source = "chat")
        assertEquals(8, BadgeManager.getCount(app))
    }

    @Test
    fun listenersHearTheTotal() {
        val heard = mutableListOf<Int>()
        val listener = BadgeCountListener { heard += it }
        BadgeManager.addCountListener(listener)
        BadgeManager.setCount(app, 3, "chat")
        BadgeManager.setCount(app, 3, "chat")
        BadgeManager.setCount(app, 2, "orders")
        BadgeManager.removeCountListener(listener)
        assertEquals(listOf(3, 5), heard)
    }
}
