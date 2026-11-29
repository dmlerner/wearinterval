package com.alexdoe.wearinterval.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * Draws the circular progress rings for the timer
 * - Outer ring shows overall workout progress
 * - Inner ring shows current lap progress
 */
@Composable
fun ProgressRings(
    outerProgress: Float,
    innerProgress: Float,
    outerColor: Color = Color.Blue,
    innerColor: Color = Color.Green,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val outerStrokeWidth = 6.dp.toPx()
        val innerStrokeWidth = 5.dp.toPx()
        val spacing = 2.dp.toPx()
        
        // Outer ring (overall workout progress)
        val outerRadius = (size.minDimension - outerStrokeWidth) / 2
        val center = Offset(size.width / 2, size.height / 2)
        
        // Draw outer track
        drawCircle(
            color = Color.Gray.copy(alpha = 0.1f),
            radius = outerRadius,
            center = center,
            style = Stroke(width = outerStrokeWidth)
        )
        
        // Draw outer progress
        if (outerProgress > 0f) {
            drawArc(
                color = outerColor,
                startAngle = -90f,
                sweepAngle = outerProgress * 360f,
                useCenter = false,
                topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                size = Size(outerRadius * 2, outerRadius * 2),
                style = Stroke(width = outerStrokeWidth, cap = StrokeCap.Butt)
            )
        }
        
        // Inner ring (current lap progress)
        val innerRadius = outerRadius - outerStrokeWidth - spacing - innerStrokeWidth / 2
        
        // Draw inner track
        drawCircle(
            color = Color.Gray.copy(alpha = 0.1f),
            radius = innerRadius,
            center = center,
            style = Stroke(width = innerStrokeWidth)
        )
        
        // Draw inner progress
        if (innerProgress > 0f) {
            drawArc(
                color = innerColor,
                startAngle = -90f,
                sweepAngle = innerProgress * 360f,
                useCenter = false,
                topLeft = Offset(center.x - innerRadius, center.y - innerRadius),
                size = Size(innerRadius * 2, innerRadius * 2),
                style = Stroke(width = innerStrokeWidth, cap = StrokeCap.Round)
            )
        }
    }
}