package com.pacer.app

import com.pacer.app.data.model.PacerQuotes
import com.pacer.app.data.model.QuoteAuthorFilter
import com.pacer.app.widget.currentStreak
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PacerUpdatesTest {
    @Test fun streakIncludesYesterdayUntilTodayEnds() {
        assertEquals(0, currentStreak(emptySet(), 10))
        assertEquals(0, currentStreak(setOf(8L), 10))
        assertEquals(9, currentStreak((1L..9L).toSet(), 10))
        assertEquals(2, currentStreak(setOf(7L, 9L, 10L), 10))
    }

    @Test fun quotesAreUniqueAndStayInFilter() {
        assertTrue(PacerQuotes.all.size >= 40)
        assertEquals(PacerQuotes.all.size, PacerQuotes.all.distinctBy { it.text }.size)
        for (filter in QuoteAuthorFilter.entries) {
            val pool = PacerQuotes.forFilter(filter)
            assertTrue(pool.size > 1)
            for (quote in pool) {
                val next = PacerQuotes.pickRandom(filter, quote)
                assertTrue(next in pool)
                assertNotEquals(quote, next)
            }
        }
        assertEquals(QuoteAuthorFilter.MUSIC, QuoteAuthorFilter.fromStorageKey("hendrix"))
        assertEquals(QuoteAuthorFilter.ALL, QuoteAuthorFilter.fromStorageKey("both"))
    }
}
