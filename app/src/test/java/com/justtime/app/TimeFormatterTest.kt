package com.justtime.app

import com.justtime.app.data.TimeFormatOption
import com.justtime.app.data.TimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatterTest {

    @Test
    fun formatsExactExampleDuration() {
        val start = 1_700_000_000_000L
        val elapsed = ((124L * 86_400L) + (8L * 3_600L) + (32L * 60L) + 17L) * 1_000L
        assertEquals("124d 08h 32m 17s", TimeFormatter.formatElapsed(start, start + elapsed))
    }

    @Test
    fun formatsDaysAndHoursCombinations() {
        val start = 0L
        val elapsed = ((124L * 86_400L) + (8L * 3_600L) + (32L * 60L) + 17L) * 1_000L
        assertEquals("124 days", TimeFormatter.formatElapsed(start, elapsed, TimeFormatOption.DAYS_LOWER))
        assertEquals("124 DAYS", TimeFormatter.formatElapsed(start, elapsed, TimeFormatOption.DAYS_UPPER))
        assertEquals("124 days 08 hours", TimeFormatter.formatElapsed(start, elapsed, TimeFormatOption.DAYS_HOURS_LOWER))
        assertEquals("124 DAYS 08 HOURS", TimeFormatter.formatElapsed(start, elapsed, TimeFormatOption.DAYS_HOURS_UPPER))
        assertEquals("124:08:32:17", TimeFormatter.formatElapsed(start, elapsed, TimeFormatOption.COLON_DHMS))
    }

    @Test
    fun clampsFutureStartTimeToZero() {
        assertEquals("0d 00h 00m 00s", TimeFormatter.formatElapsed(2_000_000L, 1_000_000L))
    }
}
