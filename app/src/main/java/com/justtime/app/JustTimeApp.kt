package com.justtime.app

import android.app.Application
import com.justtime.app.widget.JustTimeWidgetProvider

class JustTimeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        JustTimeWidgetProvider.ensureServiceRunningIfWidgetsExist(this)
    }
}
