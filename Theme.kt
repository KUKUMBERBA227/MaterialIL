package com.materiall.launcher

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/** Строит схему Material 3 из своей палитры или из обоев (Dynamic Color). */
fun buildScheme(prefs: LauncherPrefs, context: android.content.Context): ColorScheme {
    if (prefs.source == PaletteSource.WALLPAPER && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        return if (prefs.darkMode) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    val p = prefs.primary
    val s = prefs.secondary
    val t = prefs.tertiary
    return if (prefs.darkMode) {
        darkColorScheme(
            primary = p,
            onPrimary = onColor(p),
            primaryContainer = p.copy(alpha = 0.35f).compose(prefs.surface),
            secondary = s,
            onSecondary = onColor(s),
            tertiary = t,
            onTertiary = onColor(t),
            background = prefs.surface,
            surface = prefs.surface,
            surfaceContainer = prefs.surface.lighten(0.06f),
            surfaceContainerHigh = prefs.surface.lighten(0.10f),
            onBackground = Color.White,
            onSurface = Color.White
        )
    } else {
        lightColorScheme(
            primary = p,
            onPrimary = onColor(p),
            secondary = s,
            onSecondary = onColor(s),
            tertiary = t,
            onTertiary = onColor(t),
            background = prefs.surface.lighten(0.9f),
            surface = prefs.surface.lighten(0.9f),
            surfaceContainer = prefs.surface.lighten(0.85f),
            surfaceContainerHigh = prefs.surface.lighten(0.8f),
            onBackground = Color.Black,
            onSurface = Color.Black
        )
    }
}

private fun onColor(c: Color): Color =
    if (c.luminance() > 0.5f) Color.Black else Color.White

private fun Color.lighten(f: Float): Color = Color(
    red + (1f - red) * f, green + (1f - green) * f, blue + (1f - blue) * f, alpha
)

private fun Color.compose(bg: Color): Color = Color(
    red * alpha + bg.red * (1 - alpha),
    green * alpha + bg.green * (1 - alpha),
    blue * alpha + bg.blue * (1 - alpha),
    1f
)

@Composable
fun MaterialLTheme(prefs: LauncherPrefs, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val scheme = remember(
        prefs.source, prefs.darkMode, prefs.primary, prefs.secondary, prefs.tertiary, prefs.surface
    ) { buildScheme(prefs, context) }
    MaterialTheme(colorScheme = scheme, content = content)
}
