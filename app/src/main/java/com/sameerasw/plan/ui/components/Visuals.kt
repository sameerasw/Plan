package com.sameerasw.plan.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NowDivider() {
    val thickStrokeWidth = with(LocalDensity.current) { 3.dp.toPx() }
    val thickStroke = remember(thickStrokeWidth) { 
        Stroke(width = thickStrokeWidth, cap = StrokeCap.Round) 
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        LinearWavyProgressIndicator(
            progress = { 1f },
            modifier = Modifier.weight(1f),
            stroke = thickStroke,
            trackStroke = thickStroke,
            wavelength = 20.dp,
            amplitude = { 0.45f },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        )

        Text(
            text = "Now",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        LinearWavyProgressIndicator(
            progress = { 1f },
            modifier = Modifier.weight(1f),
            stroke = thickStroke,
            trackStroke = thickStroke,
            wavelength = 20.dp,
            amplitude = { 0.45f },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        )
    }
}

@Composable
fun GlowingContainer(
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "NowGlow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "GlowAlpha"
    )

    val pulseColor = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .drawBehind {
                val cornerRadius = 24.dp.toPx()
                val primaryColor = pulseColor

                drawRoundRect(
                    color = primaryColor.copy(alpha = glowAlpha * 0.15f),
                    size = size,
                    cornerRadius = CornerRadius(cornerRadius)
                )
                
                val expansion = 6.dp.toPx() * glowAlpha
                drawRoundRect(
                    color = primaryColor.copy(alpha = glowAlpha * 0.4f),
                    size = size.copy(width = size.width + expansion * 2, height = size.height + expansion * 2),
                    topLeft = Offset(-expansion, -expansion),
                    cornerRadius = CornerRadius(cornerRadius + expansion),
                    style = Stroke(width = 3.dp.toPx() * (1f + glowAlpha))
                )
            }
    ) {
        content()
    }
}
