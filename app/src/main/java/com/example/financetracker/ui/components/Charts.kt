package com.example.financetracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.financetracker.ui.theme.OutlineVariant
import com.example.financetracker.ui.theme.Primary

@Composable
fun FinanceBarChart(
    values: List<Float>,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(160.dp),
    color: Color = Primary,
    contentDescription: String = "Столбчатая диаграмма"
) {
    require(values.all { it.isFinite() && it >= 0f }) {
        "Chart values must be finite and non-negative"
    }

    Canvas(
        modifier = modifier.semantics {
            this.contentDescription = contentDescription
            role = Role.Image
        }
    ) {
        if (values.isEmpty()) return@Canvas

        val inset = 4.dp.toPx()
        val plotWidth = (size.width - inset * 2).coerceAtLeast(0f)
        val plotHeight = (size.height - inset * 2).coerceAtLeast(0f)
        val maxValue = values.maxOrNull()?.takeIf { it > 0f } ?: 1f
        val gridColor = OutlineVariant

        for (step in 0..2) {
            val y = inset + plotHeight * step / 2
            drawLine(
                color = gridColor,
                start = Offset(inset, y),
                end = Offset(inset + plotWidth, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val slotWidth = plotWidth / values.size
        val barWidth = slotWidth * 0.56f
        values.forEachIndexed { index, value ->
            val barHeight = plotHeight * value / maxValue
            if (barHeight > 0f) {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(
                        x = inset + slotWidth * index + (slotWidth - barWidth) / 2,
                        y = inset + plotHeight - barHeight
                    ),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(barWidth / 2)
                )
            }
        }
    }
}

@Composable
fun FinanceLineChart(
    values: List<Float>,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(160.dp),
    color: Color = Primary,
    forecastStartIndex: Int? = null,
    contentDescription: String = "Линейный график"
) {
    require(values.all { it.isFinite() && it >= 0f }) {
        "Chart values must be finite and non-negative"
    }
    require(forecastStartIndex == null || forecastStartIndex in values.indices) {
        "Forecast start index must point to a chart value"
    }

    Canvas(
        modifier = modifier.semantics {
            this.contentDescription = contentDescription
            role = Role.Image
        }
    ) {
        if (values.isEmpty()) return@Canvas

        val inset = 8.dp.toPx()
        val plotWidth = (size.width - inset * 2).coerceAtLeast(0f)
        val plotHeight = (size.height - inset * 2).coerceAtLeast(0f)
        val maxValue = values.maxOrNull()?.takeIf { it > 0f } ?: 1f

        for (step in 0..2) {
            val y = inset + plotHeight * step / 2
            drawLine(
                color = OutlineVariant,
                start = Offset(inset, y),
                end = Offset(inset + plotWidth, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        fun point(index: Int): Offset {
            val x = if (values.size == 1) {
                inset + plotWidth / 2
            } else {
                inset + plotWidth * index / (values.lastIndex)
            }
            val y = inset + plotHeight * (1f - values[index] / maxValue)
            return Offset(x, y)
        }

        fun pathBetween(start: Int, end: Int): Path {
            return Path().apply {
                moveTo(point(start).x, point(start).y)
                for (index in start + 1..end) {
                    val current = point(index)
                    lineTo(current.x, current.y)
                }
            }
        }

        val lineWidth = 2.dp.toPx()
        val lastActualIndex = forecastStartIndex?.minus(1) ?: values.lastIndex
        if (lastActualIndex >= 1) {
            drawPath(
                path = pathBetween(0, lastActualIndex),
                color = color,
                style = Stroke(width = lineWidth)
            )
        }

        if (forecastStartIndex != null && forecastStartIndex < values.lastIndex) {
            val forecastPath = pathBetween(
                start = (forecastStartIndex - 1).coerceAtLeast(0),
                end = values.lastIndex
            )
            drawPath(
                path = forecastPath,
                color = color,
                style = Stroke(
                    width = lineWidth,
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(8.dp.toPx(), 6.dp.toPx())
                    )
                )
            )
        }

        val actualPointCount = (lastActualIndex + 1).coerceIn(0, values.size)
        repeat(actualPointCount) { index ->
            drawCircle(
                color = color,
                radius = 3.dp.toPx(),
                center = point(index)
            )
        }
    }
}
