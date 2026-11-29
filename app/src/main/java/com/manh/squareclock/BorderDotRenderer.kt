package com.manh.squareclock

import android.graphics.*
import kotlin.math.max
import kotlin.math.roundToInt

class BorderDotRenderer(
    widthDp: Int,
    heightDp: Int,
    private val showTrackTicks: Boolean = false,
    dotColor: Int = Color.parseColor("#FF2D55")
) {
    private val safeW = widthDp.coerceAtLeast(100)
    private val safeH = heightDp.coerceAtLeast(100)

    // Giới hạn cạnh lớn nhất 360px để ảnh sắc nét nhưng nhẹ (~400KB), mượt IPC
    private val scale = 360f / max(safeW, safeH)
    private val bmpW = (safeW * scale).roundToInt()
    private val bmpH = (safeH * scale).roundToInt()

    private val insetPx = 5.5f * scale
    // Đồng tâm chuẩn với android:radius="32dp" của bg_glass_widget.xml
    private val cornerRadiusPx = (32f - 5.5f) * scale

    private val bitmap: Bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
    private val canvas: Canvas = Canvas(bitmap)

    private val pathMeasure: PathMeasure
    private val pathLength: Float
    private val pos = FloatArray(2)

    private val trackDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#42FFFFFF")
        style = Paint.Style.FILL
    }

    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(105, Color.red(dotColor), Color.green(dotColor), Color.blue(dotColor))
        style = Paint.Style.FILL
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = dotColor
        style = Paint.Style.FILL
    }

    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EBFFFFFF")
        style = Paint.Style.FILL
    }

    init {
        val path = buildClockwiseRoundedRect(bmpW.toFloat(), bmpH.toFloat(), insetPx, cornerRadiusPx)
        pathMeasure = PathMeasure(path, false)
        pathLength = pathMeasure.length
    }

    private fun buildClockwiseRoundedRect(w: Float, h: Float, pad: Float, rRaw: Float): Path {
        val left = pad
        val top = pad
        val right = w - pad
        val bottom = h - pad
        val cx = w / 2f
        val r = rRaw.coerceAtMost(minOf(right - left, bottom - top) / 2f)

        return Path().apply {
            // Bắt đầu tại mốc 0 giây (chính giữa cạnh trên -> 15s giữa cạnh phải -> 30s đáy -> 45s trái)
            moveTo(cx, top)
            lineTo(right - r, top)
            arcTo(RectF(right - 2 * r, top, right, top + 2 * r), -90f, 90f)
            lineTo(right, bottom - r)
            arcTo(RectF(right - 2 * r, bottom - 2 * r, right, bottom), 0f, 90f)
            lineTo(left + r, bottom)
            arcTo(RectF(left, bottom - 2 * r, left + 2 * r, bottom), 90f, 90f)
            lineTo(left, top + r)
            arcTo(RectF(left, top, left + 2 * r, top + 2 * r), 180f, 90f)
            lineTo(cx, top)
            close()
        }
    }

    /**
     * Vẽ chấm giây nhảy dứt khoát từng nấc 1 giây (0..59)
     */
    fun renderTick(second: Int): Bitmap {
        canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)

        // Tùy chọn hiện 60 mốc giây mờ dọc theo 4 cạnh bo góc
        if (showTrackTicks) {
            for (i in 0 until 60) {
                pathMeasure.getPosTan(pathLength * (i / 60f), pos, null)
                val radius = if (i % 15 == 0) 2.2f else 1.2f
                canvas.drawCircle(pos[0], pos[1], radius, trackDotPaint)
            }
        }

        // Vị trí chấm giây hiện tại
        val distance = pathLength * ((second % 60) / 60f)
        pathMeasure.getPosTan(distance, pos, null)

        val dotR = 3.2f * scale
        canvas.drawCircle(pos[0], pos[1], dotR * 1.65f, glowPaint)
        canvas.drawCircle(pos[0], pos[1], dotR, dotPaint)
        canvas.drawCircle(pos[0], pos[1], dotR * 0.36f, corePaint)

        return bitmap
    }
}
