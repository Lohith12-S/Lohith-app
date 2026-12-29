package com.homemanagement.composting.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.domain.ChartBarPoint
import com.homemanagement.composting.domain.ChartsDataBuilder
import com.homemanagement.composting.ui.theme.Spacing
import java.util.Locale
import kotlin.math.roundToInt

/**
 * One segment rendered in [EcoDonutChart] and its legend.
 */
data class ChartSegment(
    val label: String,
    val valueKg: Double,
    val count: Int,
    val color: Color
)

/**
 * Honest zero-baseline vertical bar chart rendered with Compose Canvas.
 * Handles empty or all-zero datasets gracefully without crashing or distorting scale.
 */
@Composable
fun EcoBarChart(
    points: List<ChartBarPoint>,
    emptyMessage: String,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    val hasPositiveValues = points.any { it.valueKg > 0.0 }
    if (points.isEmpty() || !hasPositiveValues) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = Spacing.md)
            )
        }
        return
    }

    val axisMax = ChartsDataBuilder.computeAxisMax(points)
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val valueColor = MaterialTheme.colorScheme.onSurface
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        // Y-axis header note indicating honest zero baseline
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Max: ${formatAxisKg(axisMax)}",
                style = MaterialTheme.typography.labelSmall,
                color = labelColor
            )
            Text(
                text = "Baseline: 0 kg",
                style = MaterialTheme.typography.labelSmall,
                color = labelColor
            )
        }

        // Value labels row above bars
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            points.forEach { point ->
                Text(
                    text = if (point.valueKg > 0.0) formatCompactKg(point.valueKg) else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = valueColor,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Canvas bar chart with 0 / mid / max reference lines
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            val w = size.width
            val h = size.height

            // Reference lines at max, mid, and baseline 0
            listOf(0f, 0.5f, 1f).forEach { fraction ->
                val y = h * fraction
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = if (fraction == 1f) 1.5.dp.toPx() else 1.dp.toPx()
                )
            }

            val gapPx = 6.dp.toPx()
            val slotW = (w - gapPx * (points.size - 1)) / points.size.toFloat()
            val barW = slotW * 0.68f
            val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())

            points.forEachIndexed { index, point ->
                val slotLeft = index * (slotW + gapPx)
                val barLeft = slotLeft + (slotW - barW) / 2f

                // Subtle full-height track
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(barLeft, 0f),
                    size = Size(barW, h),
                    cornerRadius = corner
                )

                if (point.valueKg > 0.0) {
                    val fraction = (point.valueKg / axisMax).toFloat().coerceIn(0f, 1f)
                    val barH = (h * fraction).coerceAtLeast(3.dp.toPx())
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(barLeft, h - barH),
                        size = Size(barW, barH),
                        cornerRadius = corner
                    )
                }
            }
        }

        // X-axis labels row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            points.forEach { point ->
                Text(
                    text = point.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Eco-friendly Canvas donut chart with readable kg + percentage legend.
 * Gracefully displays [emptyMessage] when total is zero.
 */
@Composable
fun EcoDonutChart(
    segments: List<ChartSegment>,
    centerLabel: String,
    centerValue: String,
    emptyMessage: String,
    modifier: Modifier = Modifier
) {
    val totalKg = segments.sumOf { it.valueKg }
    if (segments.isEmpty() || totalKg <= 0.0) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(120.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(164.dp)
        ) {
            Canvas(modifier = Modifier.size(164.dp)) {
                val strokeWidth = 22.dp.toPx()
                val pad = strokeWidth / 2f
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(pad, pad)

                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )

                var startAngle = -90f
                segments.forEach { segment ->
                    if (segment.valueKg > 0.0) {
                        val sweep = ((segment.valueKg / totalKg) * 360.0).toFloat()
                        drawArc(
                            color = segment.color,
                            startAngle = startAngle,
                            sweepAngle = sweep.coerceAtLeast(1f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                        startAngle += sweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = centerValue,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = centerLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            segments.forEach { segment ->
                val pct = ((segment.valueKg / totalKg) * 100.0).roundToInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(segment.color)
                    )
                    Text(
                        text = segment.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${formatCompactKg(segment.valueKg)} kg ($pct%)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun formatCompactKg(kg: Double): String =
    if (kg >= 10.0) {
        String.format(Locale.getDefault(), "%.1f", kg)
    } else {
        String.format(Locale.getDefault(), "%.2f", kg)
    }

private fun formatAxisKg(kg: Double): String =
    if (kg % 1.0 == 0.0) {
        "${kg.toInt()} kg"
    } else {
        String.format(Locale.getDefault(), "%.1f kg", kg)
    }
