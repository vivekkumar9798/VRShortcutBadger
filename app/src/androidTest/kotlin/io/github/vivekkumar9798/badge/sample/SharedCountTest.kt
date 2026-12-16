package io.github.vivekkumar9798.badge.sample

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.vivekkumar9798.badge.BadgeManager
import io.github.vivekkumar9798.badge.sample.ui.xml.XmlSampleActivity
import io.github.vivekkumar9798.badge.xml.BadgeView
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedCountTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    @After
    fun resetCount() {
        BadgeManager.clear(context)
    }

    @Test
    fun xmlAndComposeScreensShareOneCount() {
        ActivityScenario.launch(XmlSampleActivity::class.java).use { scenario ->
            onView(withId(R.id.addOneButton)).perform(scrollTo(), click())
            onView(withId(R.id.addOneButton)).perform(scrollTo(), click())
            scenario.onActivity { assertEquals(2, it.findViewById<BadgeView>(R.id.inboxBadge).count) }

            onView(withId(R.id.composeButton)).perform(scrollTo(), click())
            compose.onNodeWithContentDescription("2 unread").assertIsDisplayed()
            compose.onNodeWithText("Add 100").performClick()
            compose.onNodeWithContentDescription("99+ unread").assertIsDisplayed()
            assertEquals(102, BadgeManager.getCount(context))

            pressBack()
            onView(withId(R.id.clearButton)).perform(scrollTo(), click())
            scenario.onActivity { assertEquals(0, it.findViewById<BadgeView>(R.id.inboxBadge).count) }
            assertEquals(0, BadgeManager.getCount(context))
        }
    }

    @Test
    fun countSurvivesScreenRecreation() {
        BadgeManager.setCount(context, 5)
        ActivityScenario.launch(XmlSampleActivity::class.java).use { scenario ->
            scenario.recreate()
            scenario.onActivity { assertEquals(5, it.findViewById<BadgeView>(R.id.inboxBadge).count) }
        }
    }
}
