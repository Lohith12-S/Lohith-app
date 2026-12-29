package com.homemanagement.composting.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.model.CompostingMethod

/**
 * Custom theme-aware Canvas illustration for each of the four core composting methods.
 * Purely decorative, so it carries no content description.
 */
@Composable
fun CompostingMethodIllustration(
    method: CompostingMethod,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val secondary = MaterialTheme.colorScheme.secondary
    val secondaryContainer = MaterialTheme.colorScheme.secondaryContainer
    val tertiary = MaterialTheme.colorScheme.tertiary
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val surface = MaterialTheme.colorScheme.surface
    val outline = MaterialTheme.colorScheme.outline

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawOval(
            color = outline.copy(alpha = 0.18f),
            topLeft = Offset(w * 0.24f, h * 0.83f),
            size = Size(w * 0.52f, h * 0.09f)
        )

        when (method) {
            CompostingMethod.BUCKET -> {
                // Stacked compact household bucket with lid & drain spigot
                val bW = w * 0.36f
                val bH = h * 0.44f
                val bL = (w - bW) / 2f
                val bT = h * 0.28f

                // Bottom catch chamber
                drawRoundRect(
                    color = secondaryContainer,
                    topLeft = Offset(bL + bW * 0.04f, bT + bH * 0.72f),
                    size = Size(bW * 0.92f, bH * 0.52f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                )
                drawRoundRect(
                    color = secondary,
                    topLeft = Offset(bL + bW * 0.04f, bT + bH * 0.72f),
                    size = Size(bW * 0.92f, bH * 0.52f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
                    style = Stroke(2.dp.toPx())
                )

                // Main upper bucket
                drawRoundRect(
                    color = primaryContainer,
                    topLeft = Offset(bL, bT),
                    size = Size(bW, bH),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(bL, bT),
                    size = Size(bW, bH),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
                    style = Stroke(2.2.dp.toPx())
                )

                // Tight lid + small handle
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(bL - bW * 0.07f, bT - h * 0.07f),
                    size = Size(bW * 1.14f, h * 0.08f),
                    cornerRadius = CornerRadius(h * 0.04f, h * 0.04f)
                )
                // Air holes near upper rim
                for (i in 0..3) {
                    drawCircle(
                        color = surface,
                        radius = minOf(w, h) * 0.022f,
                        center = Offset(bL + bW * (0.20f + i * 0.20f), bT + bH * 0.24f)
                    )
                }
                // Small drain spout
                drawRoundRect(
                    color = tertiary,
                    topLeft = Offset(bL + bW * 0.92f, bT + bH * 0.92f),
                    size = Size(w * 0.08f, h * 0.06f),
                    cornerRadius = CornerRadius(h * 0.025f, h * 0.025f)
                )
            }

            CompostingMethod.VERMICOMPOST -> {
                // Shallow worm bin cross-section with soft bedding layers & stylized worms
                val bW = w * 0.56f
                val bH = h * 0.46f
                val bL = (w - bW) / 2f
                val bT = h * 0.34f
                val radius = CornerRadius(w * 0.05f, w * 0.05f)

                drawRoundRect(color = surface, topLeft = Offset(bL, bT), size = Size(bW, bH), cornerRadius = radius)
                val clip = Path().apply {
                    addRoundRect(RoundRect(bL, bT, bL + bW, bT + bH, radius))
                }
                clipPath(clip) {
                    drawRect(
                        color = secondaryContainer,
                        topLeft = Offset(bL, bT + bH * 0.16f),
                        size = Size(bW, bH * 0.42f)
                    )
                    drawRect(
                        color = secondary,
                        topLeft = Offset(bL, bT + bH * 0.58f),
                        size = Size(bW, bH * 0.44f)
                    )
                    // Gentle composting worm curves
                    drawWormWave(
                        startX = bL + bW * 0.16f,
                        endX = bL + bW * 0.44f,
                        centerY = bT + bH * 0.42f,
                        amp = bH * 0.08f,
                        color = tertiary
                    )
                    drawWormWave(
                        startX = bL + bW * 0.54f,
                        endX = bL + bW * 0.84f,
                        centerY = bT + bH * 0.62f,
                        amp = bH * 0.08f,
                        color = primaryContainer
                    )
                }
                drawRoundRect(
                    color = tertiary,
                    topLeft = Offset(bL, bT),
                    size = Size(bW, bH),
                    cornerRadius = radius,
                    style = Stroke(2.2.dp.toPx())
                )
                // Small top lid rim + sprout leaf
                drawRoundRect(
                    color = tertiary,
                    topLeft = Offset(bL - bW * 0.04f, bT - h * 0.07f),
                    size = Size(bW * 1.08f, h * 0.075f),
                    cornerRadius = CornerRadius(h * 0.035f, h * 0.035f)
                )
                drawMethodLeaf(
                    center = Offset(w * 0.50f, bT - h * 0.13f),
                    length = w * 0.15f,
                    width = h * 0.08f,
                    angle = -18f,
                    color = primary,
                    veinColor = surface
                )
            }

            CompostingMethod.TERRACE -> {
                // Sunlit rooftop with tiered terracotta khamba pots + potted herb
                val sunCenter = Offset(w * 0.78f, h * 0.24f)
                drawCircle(color = tertiaryContainer, radius = minOf(w, h) * 0.13f, center = sunCenter)
                drawCircle(color = tertiary, radius = minOf(w, h) * 0.085f, center = sunCenter)

                // Tiered terracotta pot stack (khamba style)
                val potW = w * 0.28f
                val potH = h * 0.19f
                val potL = w * 0.24f
                for (tier in 0..2) {
                    val y = h * 0.66f - tier * (potH * 0.92f)
                    val color = if (tier % 2 == 0) secondary else tertiary
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(potL + tier * 2.dp.toPx(), y),
                        size = Size(potW - tier * 4.dp.toPx(), potH),
                        cornerRadius = CornerRadius(potH * 0.35f, potH * 0.35f)
                    )
                    drawRoundRect(
                        color = surface.copy(alpha = 0.25f),
                        topLeft = Offset(potL + tier * 2.dp.toPx() + potW * 0.12f, y + potH * 0.22f),
                        size = Size(potW * 0.34f, potH * 0.18f),
                        cornerRadius = CornerRadius(potH * 0.1f, potH * 0.1f)
                    )
                }

                // Potted plant next to stack
                val planterL = w * 0.60f
                val planterT = h * 0.60f
                drawRoundRect(
                    color = secondaryContainer,
                    topLeft = Offset(planterL, planterT),
                    size = Size(w * 0.18f, h * 0.24f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                )
                drawRoundRect(
                    color = secondary,
                    topLeft = Offset(planterL, planterT),
                    size = Size(w * 0.18f, h * 0.24f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
                    style = Stroke(2.dp.toPx())
                )
                drawMethodLeaf(
                    center = Offset(planterL + w * 0.05f, planterT - h * 0.08f),
                    length = w * 0.14f,
                    width = h * 0.07f,
                    angle = -35f,
                    color = primary,
                    veinColor = surface
                )
                drawMethodLeaf(
                    center = Offset(planterL + w * 0.14f, planterT - h * 0.09f),
                    length = w * 0.14f,
                    width = h * 0.07f,
                    angle = 32f,
                    color = primaryContainer,
                    veinColor = primary
                )
            }

            else -> {
                // Compost bin: classic aerated garden/patio bin with layers & vents
                val bW = w * 0.42f
                val bH = h * 0.56f
                val bL = (w - bW) / 2f
                val bT = h * 0.28f
                val radius = CornerRadius(w * 0.05f, w * 0.05f)

                drawRoundRect(color = surface, topLeft = Offset(bL, bT), size = Size(bW, bH), cornerRadius = radius)
                val clip = Path().apply {
                    addRoundRect(RoundRect(bL, bT, bL + bW, bT + bH, radius))
                }
                clipPath(clip) {
                    val bandH = bH / 3f
                    listOf(secondaryContainer, primary, secondary).forEachIndexed { idx, color ->
                        drawRect(
                            color = color,
                            topLeft = Offset(bL, bT + bandH * idx),
                            size = Size(bW, bandH + 1f)
                        )
                    }
                }
                drawRoundRect(
                    color = tertiary,
                    topLeft = Offset(bL, bT),
                    size = Size(bW, bH),
                    cornerRadius = radius,
                    style = Stroke(2.2.dp.toPx())
                )
                // Lid
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(bL - bW * 0.08f, bT - h * 0.075f),
                    size = Size(bW * 1.16f, h * 0.085f),
                    cornerRadius = CornerRadius(h * 0.04f, h * 0.04f)
                )
                // Vent slits
                for (row in 0..2) {
                    val y = bT + bH * (0.24f + row * 0.26f)
                    drawLine(
                        color = surface.copy(alpha = 0.78f),
                        start = Offset(bL + bW * 0.22f, y),
                        end = Offset(bL + bW * 0.78f, y),
                        strokeWidth = 2.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawWormWave(
    startX: Float,
    endX: Float,
    centerY: Float,
    amp: Float,
    color: Color
) {
    val midX = (startX + endX) / 2f
    val path = Path().apply {
        moveTo(startX, centerY)
        quadraticTo((startX + midX) / 2f, centerY - amp, midX, centerY)
        quadraticTo((midX + endX) / 2f, centerY + amp, endX, centerY)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawMethodLeaf(
    center: Offset,
    length: Float,
    width: Float,
    angle: Float,
    color: Color,
    veinColor: Color
) {
    rotate(degrees = angle, pivot = center) {
        val leaf = Path().apply {
            moveTo(center.x - length / 2f, center.y)
            quadraticTo(center.x, center.y - width, center.x + length / 2f, center.y)
            quadraticTo(center.x, center.y + width, center.x - length / 2f, center.y)
            close()
        }
        drawPath(path = leaf, color = color)
        drawLine(
            color = veinColor,
            start = Offset(center.x - length * 0.36f, center.y),
            end = Offset(center.x + length * 0.36f, center.y),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
