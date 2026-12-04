package com.justtime.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "justtime_prefs")

enum class WidgetBackground(val key: String, val label: String) {
    TRANSPARENT("transparent", "Transparent"),
    DARK("dark", "Dark"),
    LIGHT("light", "Light");

    companion object {
        fun fromKey(key: String?): WidgetBackground =
            entries.firstOrNull { it.key == key } ?: DARK
    }
}

data class JustTimeSettings(
    val startTimestampMillis: Long,
    val textSizeSp: Float,
    val textColorArgb: Int,
    val background: WidgetBackground
)

object JustTimePreferences {
    private val KEY_START_TIMESTAMP = longPreferencesKey("start_timestamp_millis")
    private val KEY_TEXT_SIZE_SP = floatPreferencesKey("widget_text_size_sp")
    private val KEY_TEXT_COLOR_ARGB = intPreferencesKey("widget_text_color_argb")
    private val KEY_BACKGROUND = stringPreferencesKey("widget_background")

    const val DEFAULT_TEXT_SIZE_SP = 22f
    const val DEFAULT_TEXT_COLOR_ARGB = 0xFFFFFFFF.toInt()

    fun observe(context: Context): Flow<JustTimeSettings> =
        context.dataStore.data.map { prefs ->
            JustTimeSettings(
                startTimestampMillis = prefs[KEY_START_TIMESTAMP] ?: System.currentTimeMillis(),
                textSizeSp = prefs[KEY_TEXT_SIZE_SP] ?: DEFAULT_TEXT_SIZE_SP,
                textColorArgb = prefs[KEY_TEXT_COLOR_ARGB] ?: DEFAULT_TEXT_COLOR_ARGB,
                background = WidgetBackground.fromKey(prefs[KEY_BACKGROUND])
            )
        }

    suspend fun getSnapshot(context: Context): JustTimeSettings {
        val prefs = context.dataStore.data.first()
        val storedStart = prefs[KEY_START_TIMESTAMP]
        val start = if (storedStart != null) {
            storedStart
        } else {
            val now = System.currentTimeMillis()
            context.dataStore.edit { it[KEY_START_TIMESTAMP] = now }
            now
        }
        return JustTimeSettings(
            startTimestampMillis = start,
            textSizeSp = prefs[KEY_TEXT_SIZE_SP] ?: DEFAULT_TEXT_SIZE_SP,
            textColorArgb = prefs[KEY_TEXT_COLOR_ARGB] ?: DEFAULT_TEXT_COLOR_ARGB,
            background = WidgetBackground.fromKey(prefs[KEY_BACKGROUND])
        )
    }

    suspend fun saveSettings(context: Context, settings: JustTimeSettings) {
        context.dataStore.edit { prefs ->
            prefs[KEY_START_TIMESTAMP] = settings.startTimestampMillis
            prefs[KEY_TEXT_SIZE_SP] = settings.textSizeSp.coerceIn(12f, 48f)
            prefs[KEY_TEXT_COLOR_ARGB] = settings.textColorArgb
            prefs[KEY_BACKGROUND] = settings.background.key
        }
    }

    suspend fun resetStartToNow(context: Context): Long {
        val now = System.currentTimeMillis()
        context.dataStore.edit { prefs ->
            prefs[KEY_START_TIMESTAMP] = now
        }
        return now
    }
}
