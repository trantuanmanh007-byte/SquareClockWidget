package com.manh.squareclock

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(56, 120, 56, 80)
        }

        val title = TextView(this).apply {
            text = "Square Clock Widget"
            textSize = 24f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        }

        val subtitle = TextView(this).apply {
            text = "Đồng hồ kính mờ kèm chấm giây nhảy 1 giây/nấc bám sát 4 cạnh bo góc."
            textSize = 14f
            setTextColor(Color.GRAY)
            setPadding(0, 0, 0, 48)
        }

        // Nút thêm nhanh Widget ra màn hình chính
        val btnPinWidget = Button(this).apply {
            text = "1. Thêm Widget ra màn hình chính"
            setOnClickListener {
                val manager = AppWidgetManager.getInstance(this@MainActivity)
                val provider = ComponentName(this@MainActivity, SquareClockWidgetProvider::class.java)
                if (manager.isRequestPinAppWidgetSupported) {
                    manager.requestPinAppWidget(provider, null, null)
                } else {
                    Toast.makeText(
                        context,
                        "Giữ màn hình chính -> Chọn Tiện ích (Widgets) -> Square Clock",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        // Nút kích hoạt/khởi động lại chấm giây
        val btnStart = Button(this).apply {
            text = "2. Khởi động / Đồng bộ chấm giây"
            setOnClickListener {
                SquareClockWidgetProvider.startServiceSafely(this@MainActivity, refreshConfig = true)
                Toast.makeText(context, "Đã kích hoạt chấm giây", Toast.LENGTH_SHORT).show()
            }
        }

        // Nút mở cài đặt pin để chống tắt chạy nền
        val btnBattery = Button(this).apply {
            text = "3. Cài đặt Pin (Chọn Không hạn chế)"
            setOnClickListener {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                }
                startActivity(intent)
            }
        }

        // Công tắc bật/tắt 60 vạch chấm siêu mờ dọc theo viền
        val switchTicks = SwitchCompat(this).apply {
            text = "Hiện 60 chấm mốc siêu mờ quanh viền"
            isChecked = WidgetPrefs.showTrackTicks(this@MainActivity)
            setPadding(0, 36, 0, 24)
            setOnCheckedChangeListener { _, isChecked ->
                WidgetPrefs.setShowTrackTicks(this@MainActivity, isChecked)
                SquareClockWidgetProvider.startServiceSafely(this@MainActivity, refreshConfig = true)
            }
        }

        // Chọn màu chấm giây
        val colorLabel = TextView(this).apply {
            text = "Màu chấm giây:"
            textSize = 15f
            setPadding(0, 24, 0, 12)
        }

        val colorRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.START
        }

        val colorOptions = listOf(
            "Đỏ san hô" to WidgetPrefs.COLOR_CORAL,
            "Trắng" to WidgetPrefs.COLOR_WHITE,
            "Xanh Cyan" to WidgetPrefs.COLOR_CYAN
        )

        for ((label, hex) in colorOptions) {
            val btn = Button(this).apply {
                text = label
                setOnClickListener {
                    WidgetPrefs.setDotColorHex(this@MainActivity, hex)
                    SquareClockWidgetProvider.startServiceSafely(this@MainActivity, refreshConfig = true)
                    Toast.makeText(context, "Đã đổi màu chấm: $label", Toast.LENGTH_SHORT).show()
                }
            }
            colorRow.addView(btn)
        }

        val tip = TextView(this).apply {
  text = """
                Mẹo:
                • Chạm trực tiếp vào widget nếu chấm giây bị hệ điều hành tạm dừng.
                • Vào Thông tin ứng dụng -> Thông báo -> tắt kênh 'Chạy kim giây Widget' để ẩn biểu tượng trên thanh trạng thái.
            """.trimIndent()
            textSize = 13f
            setTextColor(Color.GRAY)
            setPadding(0, 32, 0, 0)
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(btnPinWidget)
        root.addView(btnStart)
        root.addView(btnBattery)
        root.addView(switchTicks)
        root.addView(colorLabel)
        root.addView(colorRow)
        root.addView(tip)

        scroll.addView(root)
        setContentView(scroll)
    }
}
