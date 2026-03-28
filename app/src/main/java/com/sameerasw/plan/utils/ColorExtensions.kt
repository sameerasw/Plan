package com.sameerasw.plan.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils

data class HslColor(val h: Float, val s: Float, val l: Float)

fun Color.toHsl(): HslColor {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(this.toArgb(), hsl)
    return HslColor(hsl[0], hsl[1], hsl[2])
}

fun Color.Companion.hsl(h: Float, s: Float, l: Float, alpha: Float = 1f): Color {
    val argb = ColorUtils.HSLToColor(floatArrayOf(h, s, l))
    return Color(argb).copy(alpha = alpha)
}

fun getAdjustedEventColor(eventColor: Color, fillEventCards: Boolean, isDarkTheme: Boolean): Color {
    if (!fillEventCards) return eventColor
    return if (isDarkTheme) {
        eventColor.copy(alpha = 1f)
            .toHsl().let { (h, s, l) ->
                Color.hsl(h, (s * 0.9f).coerceAtLeast(0.4f), (l * 0.3f).coerceAtLeast(0.12f))
            }
    } else {
        eventColor.copy(alpha = 1f)
            .toHsl().let { (h, s, l) ->
                Color.hsl(h, (s * 0.7f).coerceAtLeast(0.4f), (l + 0.35f).coerceAtMost(0.92f))
            }
    }
}
