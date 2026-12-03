package dev.ericferguson.watertracker.widget

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class MidnightRefreshTest {
    private val zone = ZoneId.of("America/New_York")

    @Test
    fun `late evening goes to the coming midnight`() {
        val now = ZonedDateTime.of(2026, 12, 3, 23, 59, 30, 0, zone)
        assertEquals(ZonedDateTime.of(2026, 12, 4, 0, 0, 0, 0, zone), MidnightRefresh.nextMidnight(now))
    }

    @Test
    fun `exactly midnight goes to the next one`() {
        val now = ZonedDateTime.of(2026, 12, 4, 0, 0, 0, 0, zone)
        assertEquals(ZonedDateTime.of(2026, 12, 5, 0, 0, 0, 0, zone), MidnightRefresh.nextMidnight(now))
    }

    @Test
    fun `handles a DST change during the day`() {
        val now = ZonedDateTime.of(2026, 3, 8, 12, 0, 0, 0, zone)
        val next = MidnightRefresh.nextMidnight(now)
        assertEquals(ZonedDateTime.of(2026, 3, 9, 0, 0, 0, 0, zone), next)
        assertEquals(12 * 3600L, (next.toEpochSecond() - now.toEpochSecond()))
    }
}
