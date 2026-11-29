package com.manh.squareclock

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import java.util.Calendar

class SquareClockWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_RESTART_TICK = "com.manh.squareclock.ACTION_RESTART_TICK"

        fun startServiceSafely(context: Context, refreshConfig: Boolean = false) {
            runCatching {
                val intent = Intent(context, ClockTickService::class.java).apply {
                    if (refreshConfig) action = ClockTickService.ACTION_REFRESH_CONFIG
                }
                ContextCompat.startForegroundService(context, intent)
            }
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        startServiceSafely(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val second = Calendar.getInstance().get(Calendar.SECOND)
        val showTicks = WidgetPrefs.showTrackTicks(context)
        val dotColor = WidgetPrefs.getDotColorInt(context)

        val tapIntent = Intent(context, SquareClockWidgetProvider::class.java).apply {
            action = ACTION_RESTART_TICK
        }
        val pendingTap = PendingIntent.getBroadcast(
            context,
            0,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        for (id in appWidgetIds) {
            val options = appWidgetManager.getAppWidgetOptions(id)
            val wDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180)
            val hDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 180)

            val initialBitmap = BorderDotRenderer(
                widthDp = wDp,
                heightDp = hDp,
                showTrackTicks = showTicks,
                dotColor = dotColor
            ).renderTick(second)

            val views = RemoteViews(context.packageName, R.layout.widget_square_clock).apply {
                setImageViewBitmap(R.id.iv_second_orbit, initialBitmap)
                setOnClickPendingIntent(R.id.widget_root, pendingTap)
            }
            appWidgetManager.updateAppWidget(id, views)
        }

        startServiceSafely(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        onUpdate(context, appWidgetManager, intArrayOf(appWidgetId))
        startServiceSafely(context, refreshConfig = true)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_RESTART_TICK) {
            startServiceSafely(context, refreshConfig = true)
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        context.stopService(Intent(context, ClockTickService::class.java))
    }
}
