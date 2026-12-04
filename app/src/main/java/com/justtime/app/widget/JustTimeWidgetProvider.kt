package com.justtime.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import android.text.style.TypefaceSpan
import android.util.TypedValue
import android.os.Build
import android.widget.RemoteViews
import com.justtime.app.R
import com.justtime.app.data.JustTimePreferences
import com.justtime.app.data.JustTimeSettings
import com.justtime.app.data.TimeFormatter
import com.justtime.app.data.WidgetBackground
import com.justtime.app.data.WidgetFontWeight
import com.justtime.app.ui.WidgetMenuActivity
import kotlinx.coroutines.runBlocking

class JustTimeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgets(context, appWidgetManager, appWidgetIds)
        ensureServiceRunningIfWidgetsExist(context)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        ensureServiceRunningIfWidgetsExist(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        context.stopService(Intent(context, TimerWidgetService::class.java))
    }

    companion object {
        fun hasActiveWidgets(context: Context): Boolean {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, JustTimeWidgetProvider::class.java)
            )
            return ids.isNotEmpty()
        }

        fun ensureServiceRunningIfWidgetsExist(context: Context) {
            if (!hasActiveWidgets(context)) return
            val intent = Intent(context, TimerWidgetService::class.java)
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (_: Exception) {
                // Android 12+ may restrict background FGS starts in rare states.
            }
        }

        fun updateAllWidgetsNow(context: Context, settingsOverride: JustTimeSettings? = null) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, JustTimeWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            updateWidgets(context, manager, ids, settingsOverride)
        }

        fun updateWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray,
            settingsOverride: JustTimeSettings? = null
        ) {
            val settings = settingsOverride ?: runBlocking {
                JustTimePreferences.getSnapshot(context)
            }
            val now = System.currentTimeMillis()
            val formatted = TimeFormatter.formatElapsed(
                startTimestampMillis = settings.startTimestampMillis,
                nowTimestampMillis = now,
                format = settings.timeFormat
            )

            val styledText = SpannableString(formatted).apply {
                setSpan(
                    TypefaceSpan(settings.fontStyle.familyName),
                    0,
                    length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                val style = if (settings.fontWeight == WidgetFontWeight.BOLD) {
                    Typeface.BOLD
                } else {
                    Typeface.NORMAL
                }
                setSpan(
                    StyleSpan(style),
                    0,
                    length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }

            val menuIntent = Intent(context, WidgetMenuActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                menuIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val bgColor = when (settings.background) {
                WidgetBackground.TRANSPARENT -> Color.TRANSPARENT
                WidgetBackground.DARK -> Color.parseColor("#111111")
                WidgetBackground.LIGHT -> Color.parseColor("#F7F7F7")
            }

            for (appWidgetId in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_just_time).apply {
                    setTextViewText(R.id.widget_timer_text, styledText)
                    setTextViewTextSize(
                        R.id.widget_timer_text,
                        TypedValue.COMPLEX_UNIT_SP,
                        settings.textSizeSp
                    )
                    setTextColor(R.id.widget_timer_text, settings.textColorArgb)
                    setInt(R.id.widget_root, "setBackgroundColor", bgColor)
                    setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                }
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}
