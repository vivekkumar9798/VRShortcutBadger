package io.github.vivekkumar9798.badge.compose

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.vivekkumar9798.badge.BadgeManager
import io.github.vivekkumar9798.badge.compose.component.CountBadge
import io.github.vivekkumar9798.badge.compose.state.BadgeState
import io.github.vivekkumar9798.badge.compose.state.rememberBadgeState
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CountBadgeTest {

    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    @After
    fun resetCount() {
        BadgeManager.clear(context)
    }

    @Test
    fun showsCountAndCapsIt() {
        compose.setContent {
            Box {
                CountBadge(count = 7)
                CountBadge(count = 100)
                CountBadge(count = 10, maxCount = 9)
            }
        }
        compose.onNodeWithContentDescription("7 unread").assertIsDisplayed()
        compose.onNodeWithContentDescription("99+ unread").assertIsDisplayed()
        compose.onNodeWithContentDescription("9+ unread").assertIsDisplayed()
    }

    @Test
    fun zeroIsHiddenUnlessAskedFor() {
        compose.setContent {
            Box {
                CountBadge(count = 0, modifier = Modifier.testTag("hidden"))
                CountBadge(count = 0, modifier = Modifier.testTag("shown"), hideWhenZero = false)
            }
        }
        compose.onNodeWithTag("hidden").assertDoesNotExist()
        compose.onNodeWithContentDescription("0 unread").assertIsDisplayed()
    }

    @Test
    fun dotHasNoNumber() {
        compose.setContent { CountBadge(count = 7, dotOnly = true) }
        compose.onNodeWithContentDescription("New items").assertWidthIsEqualTo(8.dp)
    }

    @Test
    fun stateFollowsChangesMadeElsewhere() {
        compose.setContent { CountBadge(count = rememberBadgeState().count) }
        BadgeManager.setCount(context, 3)
        compose.waitForIdle()
        compose.onNodeWithContentDescription("3 unread").assertIsDisplayed()
    }

    @Test
    fun stateUpdatesTheSavedCountAndReportsAResult() {
        lateinit var state: BadgeState
        compose.setContent {
            state = rememberBadgeState()
            BasicText("Add", Modifier.clickable { state.increment(2) })
            CountBadge(count = state.count)
        }
        compose.onNodeWithText("Add").performClick()
        compose.onNodeWithContentDescription("2 unread").assertIsDisplayed()
        compose.waitUntil(5_000) { state.lastResult != null }
        check(BadgeManager.getCount(context) == 2)
        compose.runOnIdle { state.clear() }
        compose.onNodeWithContentDescription("2 unread").assertDoesNotExist()
    }

    @Test
    fun stateCanFollowOneSource() {
        lateinit var chat: BadgeState
        lateinit var total: BadgeState
        compose.setContent {
            chat = rememberBadgeState("chat")
            total = rememberBadgeState()
        }
        BadgeManager.setCount(context, 2, "orders")
        compose.runOnIdle { chat.increment(3) }
        compose.runOnIdle {
            check(chat.count == 3)
            check(total.count == 5)
            chat.decrement()
            check(BadgeManager.getCount(context, "chat") == 2)
            chat.clear()
        }
        compose.runOnIdle {
            check(chat.count == 0)
            check(total.count == 2)
        }
    }
}
