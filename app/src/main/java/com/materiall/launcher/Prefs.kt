package com.materiall.launcher

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

enum class PaletteSource { CUSTOM, WALLPAPER }

/** Все настройки лаунчера. Сохраняются в SharedPreferences. */
class LauncherPrefs(context: Context) {
    private val sp = context.getSharedPreferences("materiall", Context.MODE_PRIVATE)

    var source by mutableStateOf(
        PaletteSource.valueOf(sp.getString("source", PaletteSource.CUSTOM.name)!!)
    )
    var darkMode by mutableStateOf(sp.getBoolean("dark", true))
    var primary by mutableStateOf(Color(sp.getInt("primary", 0xFF6750A4.toInt())))
    var secondary by mutableStateOf(Color(sp.getInt("secondary", 0xFF625B71.toInt())))
    var tertiary by mutableStateOf(Color(sp.getInt("tertiary", 0xFF7D5260.toInt())))
    var surface by mutableStateOf(Color(sp.getInt("surface", 0xFF1C1B1F.toInt())))
    var iconShape by mutableStateOf(sp.getInt("iconShape", 0)) // 0 круг, 1 скругл. квадрат, 2 squircle
    var iconTint by mutableStateOf(sp.getBoolean("iconTint", true)) // монохром M3D
    var searchAtBottom by mutableStateOf(sp.getBoolean("searchBottom", true))
    var columns by mutableStateOf(sp.getInt("columns", 4))
    var docTree by mutableStateOf(sp.getString("docTree", "") ?: "")

    fun save() {
        sp.edit()
            .putString("source", source.name)
            .putBoolean("dark", darkMode)
            .putInt("primary", primary.toArgb())
            .putInt("secondary", secondary.toArgb())
            .putInt("tertiary", tertiary.toArgb())
            .putInt("surface", surface.toArgb())
            .putInt("iconShape", iconShape)
            .putBoolean("iconTint", iconTint)
            .putBoolean("searchBottom", searchBottom)
            .putInt("columns", columns)
            .putString("docTree", docTree)
            .apply()
    }

    private fun Color.toArgb(): Int = android.graphics.Color.argb(
        (alpha * 255).toInt(), (red * 255).toInt(), (green * 255).toInt(), (blue * 255).toInt()
    )
}
