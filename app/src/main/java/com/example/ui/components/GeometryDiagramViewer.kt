package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp

@Composable
fun GeometryDiagramViewer(
    diagramType: String, // "RightTriangle", "Circle", "Rectangle", "CoordinateAxes"
    labelA: String = "a",
    labelB: String = "b",
    labelC: String = "c",
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val textColorArgb = MaterialTheme.colorScheme.onSurface.toArgb()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), shape = MaterialTheme.shapes.medium)
            .padding(16.dp)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            when (diagramType) {
                "RightTriangle" -> {
                    val p1 = Offset(w * 0.2f, h * 0.85f) // Right angle corner
                    val p2 = Offset(w * 0.8f, h * 0.85f) // Base end
                    val p3 = Offset(w * 0.2f, h * 0.15f) // Top apex

                    val path = Path().apply {
                        moveTo(p1.x, p1.y)
                        lineTo(p2.x, p2.y)
                        lineTo(p3.x, p3.y)
                        close()
                    }
                    drawPath(path, color = primaryColor, style = Stroke(width = 5f))

                    // Right angle indicator square
                    val sqSize = 24f
                    val rightAnglePath = Path().apply {
                        moveTo(p1.x, p1.y - sqSize)
                        lineTo(p1.x + sqSize, p1.y - sqSize)
                        lineTo(p1.x + sqSize, p1.y)
                    }
                    drawPath(rightAnglePath, color = secondaryColor, style = Stroke(width = 3f))

                    // Labels
                    val paint = android.graphics.Paint().apply {
                        color = textColorArgb
                        textSize = 32f
                        isAntiAlias = true
                        textAlign = android.graphics.Paint.Align.CENTER
                    }
                    // Base label
                    drawContext.canvas.nativeCanvas.drawText("a = $labelA", (p1.x + p2.x) / 2, p1.y + 34f, paint)
                    // Height label
                    drawContext.canvas.nativeCanvas.drawText("b = $labelB", p1.x - 42f, (p1.y + p3.y) / 2, paint)
                    // Hypotenuse label
                    drawContext.canvas.nativeCanvas.drawText(labelC, (p2.x + p3.x) / 2 + 44f, (p2.y + p3.y) / 2 - 10f, paint)
                }
                "Circle" -> {
                    val center = Offset(w / 2f, h / 2f)
                    val radius = minOf(w, h) * 0.36f

                    drawCircle(color = primaryColor, radius = radius, center = center, style = Stroke(width = 5f))
                    drawCircle(color = secondaryColor, radius = 7f, center = center)

                    // Radius line
                    val edge = Offset(center.x + radius, center.y)
                    drawLine(color = secondaryColor, start = center, end = edge, strokeWidth = 4f)

                    val paint = android.graphics.Paint().apply {
                        color = textColorArgb
                        textSize = 32f
                        isAntiAlias = true
                        textAlign = android.graphics.Paint.Align.CENTER
                    }
                    drawContext.canvas.nativeCanvas.drawText("r = $labelA", center.x + radius / 2f, center.y - 12f, paint)
                    drawContext.canvas.nativeCanvas.drawText("O (Center)", center.x, center.y + 34f, paint)
                }
                "Rectangle" -> {
                    val topLeft = Offset(w * 0.24f, h * 0.22f)
                    val rectSize = Size(w * 0.56f, h * 0.52f)

                    drawRect(color = primaryColor, topLeft = topLeft, size = rectSize, style = Stroke(width = 5f))

                    val paint = android.graphics.Paint().apply {
                        color = textColorArgb
                        textSize = 30f
                        isAntiAlias = true
                        textAlign = android.graphics.Paint.Align.CENTER
                    }
                    drawContext.canvas.nativeCanvas.drawText("L = $labelA", topLeft.x + rectSize.width / 2f, topLeft.y + rectSize.height + 34f, paint)
                    drawContext.canvas.nativeCanvas.drawText("W = $labelB", topLeft.x - 46f, h / 2f + 10f, paint)
                }
                else -> { // CoordinateAxes
                    val origin = Offset(w / 2f, h / 2f)
                    drawLine(color = Color.Gray, start = Offset(w * 0.1f, origin.y), end = Offset(w * 0.9f, origin.y), strokeWidth = 3f)
                    drawLine(color = Color.Gray, start = Offset(origin.x, h * 0.9f), end = Offset(origin.x, h * 0.1f), strokeWidth = 3f)

                    val paint = android.graphics.Paint().apply {
                        color = textColorArgb
                        textSize = 30f
                        isAntiAlias = true
                    }
                    drawContext.canvas.nativeCanvas.drawText("X", w * 0.92f, origin.y + 10f, paint)
                    drawContext.canvas.nativeCanvas.drawText("Y", origin.x + 10f, h * 0.12f, paint)
                }
            }
        }
    }
}
