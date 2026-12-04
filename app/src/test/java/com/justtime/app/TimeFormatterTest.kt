package com.justtime.app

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
    fun clampsFutureStartTimeToZero() {
        assertEquals("0d 00h 00m 00s", TimeFormatter.formatElapsed(2_000_000L, 1_000_000L))
    }

    @Test
    fun formatsMultiYearDurationInTotalDays() {
        val start = 0L
        val elapsed = (400L * 86_400L + 5L * 3_600L + 9L * 60L + 3L) * 1_000L
        assertEquals("400d 05h 09m 03s", TimeFormatter.formatElapsed(start, elapsed))
    }
}
