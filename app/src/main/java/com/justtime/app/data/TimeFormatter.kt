package com.justtime.app.data

object TimeFormatter {
    private const val SECONDS_PER_MINUTE = 60L
    private const val SECONDS_PER_HOUR = 3_600L
    private const val SECONDS_PER_DAY = 86_400L

    /**
     * Formats elapsed time between [startTimestampMillis] and [nowTimestampMillis]
     * as `Xd XXh XXm XXs`, e.g. `124d 08h 32m 17s`.
     *
     * Uses wall-clock difference so elapsed time remains accurate across app kills,
     * screen-off intervals, and device restarts.
     */
    fun formatElapsed(startTimestampMillis: Long, nowTimestampMillis: Long): String {
        val elapsedMillis = (nowTimestampMillis - startTimestampMillis).coerceAtLeast(0L)
        val totalSeconds = elapsedMillis / 1_000L

        val days = totalSeconds / SECONDS_PER_DAY
        val hours = (totalSeconds % SECONDS_PER_DAY) / SECONDS_PER_HOUR
        val minutes = (totalSeconds % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE
        val seconds = totalSeconds % SECONDS_PER_MINUTE

        return String.format("%dd %02dh %02dm %02ds", days, hours, minutes, seconds)
    }
}
