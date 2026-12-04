package com.justtime.app.data

enum class TimeFormatOption(val key: String, val label: String, val example: String) {
    COMPACT_DHMS("compact_dhms", "Compact (d h m s)", "124d 08h 32m 17s"),
    COMPACT_DHM("compact_dhm", "Compact (d h m)", "124d 08h 32m"),
    COMPACT_DH("compact_dh", "Compact (d h)", "124d 08h"),
    DAYS_LOWER("days_lower", "Days (lowercase)", "124 days"),
    DAYS_UPPER("days_upper", "DAYS (uppercase)", "124 DAYS"),
    DAYS_HOURS_LOWER("days_hours_lower", "Days Hours (lowercase)", "124 days 08 hours"),
    DAYS_HOURS_UPPER("days_hours_upper", "DAYS HOURS (uppercase)", "124 DAYS 08 HOURS"),
    DAYS_HOURS_MIN_LOWER("days_hours_min_lower", "Days Hours Min (lowercase)", "124 days 08 hours 32 min"),
    DAYS_HOURS_MIN_UPPER("days_hours_min_upper", "DAYS HOURS MIN (uppercase)", "124 DAYS 08 HOURS 32 MIN"),
    FULL_LOWER("full_lower", "Full (lowercase)", "124 days 08 hours 32 min 17 sec"),
    FULL_UPPER("full_upper", "FULL (uppercase)", "124 DAYS 08 HOURS 32 MIN 17 SEC"),
    COLON_DHMS("colon_dhms", "Digital (DD:HH:MM:SS)", "124:08:32:17"),
    HOURS_HMS("hours_hms", "Total Hours (h m s)", "2984h 32m 17s");

    companion object {
        fun fromKey(key: String?): TimeFormatOption =
            entries.firstOrNull { it.key == key } ?: COMPACT_DHMS
    }
}

object TimeFormatter {
    private const val SECONDS_PER_MINUTE = 60L
    private const val SECONDS_PER_HOUR = 3_600L
    private const val SECONDS_PER_DAY = 86_400L

    fun formatElapsed(
        startTimestampMillis: Long,
        nowTimestampMillis: Long,
        format: TimeFormatOption = TimeFormatOption.COMPACT_DHMS
    ): String {
        val elapsedMillis = (nowTimestampMillis - startTimestampMillis).coerceAtLeast(0L)
        val totalSeconds = elapsedMillis / 1_000L

        val days = totalSeconds / SECONDS_PER_DAY
        val hours = (totalSeconds % SECONDS_PER_DAY) / SECONDS_PER_HOUR
        val minutes = (totalSeconds % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE
        val seconds = totalSeconds % SECONDS_PER_MINUTE
        val totalHours = totalSeconds / SECONDS_PER_HOUR

        val dayWordLower = if (days == 1L) "day" else "days"
        val dayWordUpper = if (days == 1L) "DAY" else "DAYS"
        val hourWordLower = if (hours == 1L) "hour" else "hours"
        val hourWordUpper = if (hours == 1L) "HOUR" else "HOURS"

        return when (format) {
            TimeFormatOption.COMPACT_DHMS ->
                String.format("%dd %02dh %02dm %02ds", days, hours, minutes, seconds)
            TimeFormatOption.COMPACT_DHM ->
                String.format("%dd %02dh %02dm", days, hours, minutes)
            TimeFormatOption.COMPACT_DH ->
                String.format("%dd %02dh", days, hours)
            TimeFormatOption.DAYS_LOWER ->
                "$days $dayWordLower"
            TimeFormatOption.DAYS_UPPER ->
                "$days $dayWordUpper"
            TimeFormatOption.DAYS_HOURS_LOWER ->
                String.format("%d %s %02d %s", days, dayWordLower, hours, hourWordLower)
            TimeFormatOption.DAYS_HOURS_UPPER ->
                String.format("%d %s %02d %s", days, dayWordUpper, hours, hourWordUpper)
            TimeFormatOption.DAYS_HOURS_MIN_LOWER ->
                String.format("%d %s %02d %s %02d min", days, dayWordLower, hours, hourWordLower, minutes)
            TimeFormatOption.DAYS_HOURS_MIN_UPPER ->
                String.format("%d %s %02d %s %02d MIN", days, dayWordUpper, hours, hourWordUpper, minutes)
            TimeFormatOption.FULL_LOWER ->
                String.format("%d %s %02d %s %02d min %02d sec", days, dayWordLower, hours, hourWordLower, minutes, seconds)
            TimeFormatOption.FULL_UPPER ->
                String.format("%d %s %02d %s %02d MIN %02d SEC", days, dayWordUpper, hours, hourWordUpper, minutes, seconds)
            TimeFormatOption.COLON_DHMS ->
                String.format("%d:%02d:%02d:%02d", days, hours, minutes, seconds)
            TimeFormatOption.HOURS_HMS ->
                String.format("%dh %02dm %02ds", totalHours, minutes, seconds)
        }
    }
}
