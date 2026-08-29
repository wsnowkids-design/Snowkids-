package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.ui.theme.ChatBackgroundDark
import com.example.ui.theme.ChatBackgroundLight

@Composable
fun WhatsAppDoodleCanvas(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme()
) {
    val baseColor = if (darkTheme) ChatBackgroundDark else ChatBackgroundLight
    val doodleColor = if (darkTheme) Color(0x0FFFFFFF) else Color(0x0C000000)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(baseColor)
    ) {
        val width = size.width
        val height = size.height
        val step = 140f

        var y = 30f
        var row = 0
        while (y < height) {
            var x = if (row % 2 == 0) 30f else 100f
            while (x < width) {
                drawSubtleDoodle(x, y, (row + (x / step).toInt()) % 4, doodleColor)
                x += step
            }
            y += step
            row++
        }
    }
}

private fun DrawScope.drawSubtleDoodle(x: Float, y: Float, type: Int, color: Color) {
    when (type) {
        0 -> {
            // Little bubble
            drawCircle(color = color, radius = 10f, center = Offset(x, y))
            drawCircle(color = color, radius = 4f, center = Offset(x + 12f, y - 6f))
        }
        1 -> {
            // Little star/cross
            drawLine(color = color, start = Offset(x - 8f, y), end = Offset(x + 8f, y), strokeWidth = 2.5f)
            drawLine(color = color, start = Offset(x, y - 8f), end = Offset(x, y + 8f), strokeWidth = 2.5f)
        }
        2 -> {
            // Small smiley arc
            drawCircle(color = color, radius = 12f, center = Offset(x, y), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
            drawCircle(color = color, radius = 1.5f, center = Offset(x - 4f, y - 3f))
            drawCircle(color = color, radius = 1.5f, center = Offset(x + 4f, y - 3f))
        }
        3 -> {
            // Chat note rectangle
            drawRoundRect(
                color = color,
                topLeft = Offset(x - 10f, y - 8f),
                size = androidx.compose.ui.geometry.Size(20f, 16f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
            )
        }
    }
}
