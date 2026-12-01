package com.manh.squareclock

import android.app.*
import android.appwidget.AppWidgetManager
import android.content.*
import android.content.pm.ServiceInfo
import android.os.*
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import java.util.Calendar

class ClockTickService : Service() {

    companion object {
        private const val CHANNEL_ID = "square_clock_tick_channel"
        private const val NOTIF_ID = 1001
        const val ACTION_REFRESH_CONFIG = "com.manh.squareclock.ACTION_REFRESH_CONFIG"
    }

    private val handler = Handler(Looper.getMainLooper())
    private val rendererCache = mutableMapOf<Pair<Int, Int>, BorderDotRenderer>()
    private lateinit var powerManager: PowerManager
    private var isTicking = false

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> stopTicking()
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> {
                    SquareClockWidgetProvider.refreshAlarmOnly(context)
                    startTicking()
                }
                AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED -> {
                    SquareClockWidgetProvider.refreshAlarmOnly(context)
                }
            }
        }
    }

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (!powerManager.isInteractive) {
                isTicking = false
                return
            }

            updateSecondDotOnly()

            // Đồng bộ chính xác vào mốc 000ms của giây tiếp theo
            val now = System.currentTimeMillis()
            val delayMs = 1000L - (now % 1000L)
            handler.postDelayed(this, delayMs)
        }
    }

    override fun onCreate() {
        super.onCreate()
        powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        startAsForeground()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED)
        }
        ContextCompat.registerReceiver(
            this,
            screenReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_REFRESH_CONFIG) {
            rendererCache.clear()
            SquareClockWidgetProvider.refreshAlarmOnly(this)
            updateSecondDotOnly()
        }
        if (powerManager.isInteractive) {
            startTicking()
        }
        return START_STICKY
    }

    private fun startTicking() {
        if (isTicking) return
        isTicking = true
        handler.removeCallbacks(tickRunnable)
        handler.post(tickRunnable)
    }

    private fun stopTicking() {
        isTicking = false
        handler.removeCallbacks(tickRunnable)
    }

    private fun updateSecondDotOnly() {
        val manager = AppWidgetManager.getInstance(this)
        val component = ComponentName(this, SquareClockWidgetProvider::class.java)
        val widgetIds = manager.getAppWidgetIds(component)

        if (widgetIds.isEmpty()) {
            stopSelf()
            return
        }

        val second = Calendar.getInstance().get(Calendar.SECOND)
        val showTicks = WidgetPrefs.showTrackTicks(this)
        val dotColor = WidgetPrefs.getDotColorInt(this)

        for (id in widgetIds) {
            val options = manager.getAppWidgetOptions(id)
            val wDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180)
            val hDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 180)

            val key = wDp to hDp
            val renderer = rendererCache.getOrPut(key) {
                BorderDotRenderer(
                    widthDp = wDp,
                    heightDp = hDp,
                    showTrackTicks = showTicks,
                    dotColor = dotColor
                )
            }

            val partialViews = RemoteViews(packageName, R.layout.widget_square_clock).apply {
                setImageViewBitmap(R.id.iv_second_orbit, renderer.renderTick(second))
            }
            manager.partiallyUpdateAppWidget(id, partialViews)
        }
    }

    private fun startAsForeground() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Chạy kim giây Widget",
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            setShowBadge(false)
            setSound(null, null)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notif_clock)
            .setContentTitle("Widget đồng hồ đang hoạt động")
            .setContentText("Bạn có thể tắt thông báo này trong Cài đặt ứng dụng")
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setSilent(true)
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIF_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    override fun onDestroy() {
        stopTicking()
        runCatching { unregisterReceiver(screenReceiver) }
        rendererCache.clear()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
