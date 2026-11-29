package com.manh.squareclock

import android.appwidget.AppWidgetManager
import android.content.*

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val ids = AppWidgetManager.getInstance(context)
                .getAppWidgetIds(ComponentName(context, SquareClockWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                SquareClockWidgetProvider.startServiceSafely(context)
            }
        }
    }
}
