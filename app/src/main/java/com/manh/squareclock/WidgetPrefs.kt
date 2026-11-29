package com.manh.squareclock

import android.content.Context
import android.graphics.Color

object WidgetPrefs {
    private const val PREF_NAME = "square_clock_prefs"
    private const val KEY_SHOW_TICKS = "show_track_ticks"
    private const val KEY_DOT_COLOR = "dot_color"

    const val COLOR_CORAL = "#FF2D55"
    const val COLOR_WHITE = "#FFFFFF"
    const val COLOR_CYAN = "#00E5FF"

    fun showTrackTicks(context: Context): Boolean {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SHOW_TICKS, false)
    }

    fun setShowTrackTicks(context: Context, show: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SHOW_TICKS, show)
            .apply()
    }

    fun getDotColorHex(context: Context): String {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_DOT_COLOR, COLOR_CORAL) ?: COLOR_CORAL
    }

    fun getDotColorInt(context: Context): Int {
        return runCatching { Color.parseColor(getDotColorHex(context)) }
            .getOrDefault(Color.parseColor(COLOR_CORAL))
    }

    fun setDotColorHex(context: Context, hex: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DOT_COLOR, hex)
            .apply()
    }
}
