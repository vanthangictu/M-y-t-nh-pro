package com.example.calculator

import android.content.Context

enum class AngleUnit { DEG, RAD, GRAD }
enum class DisplayFormat { NORM, FIX, SCI }

data class CalcSettings(
    val angle: AngleUnit = AngleUnit.DEG,
    val format: DisplayFormat = DisplayFormat.NORM,
    val digits: Int = 2,
    val theme: String = "dark",
    val simple: Boolean = false,
    val sound: Boolean = false
)

// Lưu cài đặt để lần mở app sau vẫn giữ nguyên
class CasioPrefs(context: Context) {
    private val sp = context.getSharedPreferences("casio_prefs", Context.MODE_PRIVATE)

    fun load(): CalcSettings = CalcSettings(
        angle = runCatching { AngleUnit.valueOf(sp.getString("angle", "DEG")!!) }.getOrDefault(AngleUnit.DEG),
        format = runCatching { DisplayFormat.valueOf(sp.getString("format", "NORM")!!) }.getOrDefault(DisplayFormat.NORM),
        digits = sp.getInt("digits", 2),
        theme = sp.getString("theme", "dark") ?: "dark",
        simple = sp.getBoolean("simple", false),
        sound = sp.getBoolean("sound", false)
    )

    fun save(s: CalcSettings) {
        sp.edit()
            .putString("angle", s.angle.name)
            .putString("format", s.format.name)
            .putInt("digits", s.digits)
            .putString("theme", s.theme)
            .putBoolean("simple", s.simple)
            .putBoolean("sound", s.sound)
            .apply()
    }
}
