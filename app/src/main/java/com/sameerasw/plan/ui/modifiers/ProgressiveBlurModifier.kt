package com.sameerasw.plan.ui.modifiers

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Shader
import android.os.Build
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.nativeCanvas

enum class BlurDirection {
    TOP, BOTTOM
}

/**
 * A modifier that applies a progressive blur effect (fade out blur) to one side of the content.
 * Works by masking the content with a gradient before rendering.
 */
fun Modifier.progressiveBlur(
    blurRadius: Float,
    height: Float,
    direction: BlurDirection = BlurDirection.TOP
): Modifier = composed {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || blurRadius <= 0f) {
        return@composed this
    }

    remember(blurRadius, height, direction) {
        Modifier.drawWithContent {
            val width = size.width
            val totalHeight = size.height

            if (width > 0 && totalHeight > 0) {
                drawContext.canvas.nativeCanvas.saveLayer(0f, 0f, width, totalHeight, null)
                drawContent()

                val paint = Paint().apply {
                    isAntiAlias = true
                    xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
                }

                val gradient = when (direction) {
                    BlurDirection.TOP -> LinearGradient(
                        0f, 0f, 0f, height,
                        intArrayOf(0x00000000, 0xFF000000.toInt()),
                        null,
                        Shader.TileMode.CLAMP
                    )
                    BlurDirection.BOTTOM -> LinearGradient(
                        0f, totalHeight - height, 0f, totalHeight,
                        intArrayOf(0xFF000000.toInt(), 0x00000000),
                        null,
                        Shader.TileMode.CLAMP
                    )
                }

                paint.shader = gradient
                drawContext.canvas.nativeCanvas.drawRect(
                    0f,
                    if (direction == BlurDirection.TOP) 0f else totalHeight - height,
                    width,
                    if (direction == BlurDirection.TOP) height else totalHeight,
                    paint
                )

                drawContext.canvas.nativeCanvas.restore()
            }
        }
    }
}
