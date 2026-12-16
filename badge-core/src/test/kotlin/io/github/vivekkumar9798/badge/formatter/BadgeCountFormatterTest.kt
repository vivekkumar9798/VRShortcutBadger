package io.github.vivekkumar9798.badge.formatter

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Locale

class BadgeCountFormatterTest {

    private val original = Locale.getDefault()

    @Before
    fun setUp() = Locale.setDefault(Locale.US)

    @After
    fun tearDown() = Locale.setDefault(original)

    @Test
    fun formatsCounts() {
        assertEquals("0", BadgeCountFormatter.format(0))
        assertEquals("0", BadgeCountFormatter.format(-3))
        assertEquals("99", BadgeCountFormatter.format(99))
        assertEquals("99+", BadgeCountFormatter.format(100))
        assertEquals("9+", BadgeCountFormatter.format(10, 9))
        assertEquals("1500", BadgeCountFormatter.format(1500, 9999))
    }

    @Test
    fun usesTheDigitsOfTheLocale() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG-u-nu-arab"))
        assertEquals("\u0669\u0669+", BadgeCountFormatter.format(100))
    }

    @Test
    fun maximumBelowOneBecomesOne() {
        assertEquals("1", BadgeCountFormatter.format(1, 0))
        assertEquals("1+", BadgeCountFormatter.format(5, -10))
    }
}
