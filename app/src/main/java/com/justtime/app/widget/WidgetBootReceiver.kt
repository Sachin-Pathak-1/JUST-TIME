package com.justtime.app.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class WidgetBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            JustTimeWidgetProvider.updateAllWidgetsNow(context)
            JustTimeWidgetProvider.ensureServiceRunningIfWidgetsExist(context)
        }
    }
}
