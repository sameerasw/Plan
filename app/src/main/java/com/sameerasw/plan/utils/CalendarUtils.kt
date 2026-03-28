package com.sameerasw.plan.utils

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Shape

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun getCalendarShape(calendarId: Long): Shape {
    val officialShapes = listOf(
        MaterialShapes.Arch,
        MaterialShapes.Cookie9Sided,
        MaterialShapes.Cookie4Sided,
        MaterialShapes.Clover4Leaf,
        MaterialShapes.Bun,
        MaterialShapes.Pill,
        MaterialShapes.Slanted,
        MaterialShapes.Oval,
        MaterialShapes.Arrow,
        MaterialShapes.Pentagon,
        MaterialShapes.Boom,
        MaterialShapes.Burst,
        MaterialShapes.Circle,
        MaterialShapes.ClamShell,
        MaterialShapes.Clover8Leaf,
        MaterialShapes.Cookie12Sided,
        MaterialShapes.Cookie6Sided,
        MaterialShapes.Cookie7Sided,
        MaterialShapes.Diamond,
        MaterialShapes.Fan,
        MaterialShapes.Flower,
        MaterialShapes.Gem,
        MaterialShapes.Ghostish,
        MaterialShapes.Heart,
        MaterialShapes.PixelCircle,
        MaterialShapes.PixelTriangle,
        MaterialShapes.Puffy,
        MaterialShapes.PuffyDiamond,
        MaterialShapes.SemiCircle,
        MaterialShapes.SoftBoom,
        MaterialShapes.SoftBurst,
        MaterialShapes.Square,
        MaterialShapes.Sunny,
        MaterialShapes.Triangle,
        MaterialShapes.VerySunny
    )
    
    val polygon = officialShapes[kotlin.math.abs((calendarId % officialShapes.size).toInt())]
    return remember(polygon) {
        GenericShape { size, _ ->
            var first = true
            polygon.cubics.forEach { cubic ->
                if (first) {
                    moveTo(cubic.anchor0X * size.width, cubic.anchor0Y * size.height)
                    first = false
                }
                cubicTo(
                    cubic.control0X * size.width, cubic.control0Y * size.height,
                    cubic.control1X * size.width, cubic.control1Y * size.height,
                    cubic.anchor1X * size.width, cubic.anchor1Y * size.height
                )
            }
            close()
        }
    }
}
