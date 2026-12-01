package com.manh.squareclock

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.AlarmClock
import android.text.format.DateFormat
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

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

        fun refreshAlarmOnly(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, SquareClockWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return

            val partialViews = RemoteViews(context.packageName, R.layout.widget_square_clock)
            bindAlarmInfo(context, partialViews)
            manager.partiallyUpdateAppWidget(ids, partialViews)
        }

        fun bindAlarmInfo(context: Context, views: RemoteViews) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val nextAlarm = alarmManager.nextAlarmClock

            if (nextAlarm != null) {
                views.setViewVisibility(R.id.layout_alarm_badge, View.VISIBLE)
                views.setTextViewText(R.id.tv_next_alarm, formatAlarmTime(context, nextAlarm.triggerTime))
            } else {
                views.setViewVisibility(R.id.layout_alarm_badge, View.GONE)
            }

            val openAlarmPending = createOpenAlarmsPendingIntent(context, nextAlarm)
            views.setOnClickPendingIntent(R.id.box_digital_clock, openAlarmPending)
            views.setOnClickPendingIntent(R.id.layout_alarm_badge, openAlarmPending)
        }

        private fun createOpenAlarmsPendingIntent(
            context: Context,
            alarmInfo: AlarmManager.AlarmClockInfo?
        ): PendingIntent {
            alarmInfo?.showIntent?.let { return it }

            val openAlarmIntent = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            return PendingIntent.getActivity(
                context,
                101,
                openAlarmIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun formatAlarmTime(context: Context, triggerTimeMillis: Long): String {
            val pattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a"
            val timeStr = SimpleDateFormat(pattern, Locale.getDefault())
                .format(Date(triggerTimeMillis))

            val diffMs = triggerTimeMillis - System.currentTimeMillis()
            if (diffMs < 24L * 60 * 60 * 1000) {
                return timeStr
            }

            val cal = Calendar.getInstance().apply { timeInMillis = triggerTimeMillis }
            val dayLabel = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SUNDAY -> "CN"
                Calendar.MONDAY -> "T2"
                Calendar.TUESDAY -> "T3"
                Calendar.WEDNESDAY -> "T4"
                Calendar.THURSDAY -> "T5"
                Calendar.FRIDAY -> "T6"
                Calendar.SATURDAY -> "T7"
                else -> ""
            }
            return "$dayLabel $timeStr"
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

        val syncIntent = Intent(context, SquareClockWidgetProvider::class.java).apply {
            action = ACTION_RESTART_TICK
        }
        val pendingSync = PendingIntent.getBroadcast(
            context,
            0,
            syncIntent,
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
                setOnClickPendingIntent(R.id.box_analog_clock, pendingSync)
            }
            bindAlarmInfo(context, views)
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
        when (intent.action) {
            ACTION_RESTART_TICK -> {
                refreshAlarmOnly(context)
                startServiceSafely(context, refreshConfig = true)
            }
            AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED -> {
                refreshAlarmOnly(context)
            }
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        context.stopService(Intent(context, ClockTickService::class.java))
    }
}
