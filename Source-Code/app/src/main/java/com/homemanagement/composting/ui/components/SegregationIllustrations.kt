package com.homemanagement.composting.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.model.SegregationCategory

/**
 * Hero illustration for the segregation guide: a layered compost crock with
 * greens, browns and sprouting leaves, framed by floating leaves.
 * Purely decorative, so it carries no content description.
 */
@Composable
fun SegregationHeroIllustration(
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val surface = MaterialTheme.colorScheme.surface
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val secondaryContainer = MaterialTheme.colorScheme.secondaryContainer
    val outline = MaterialTheme.colorScheme.outline

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // Soft backdrop circles
        drawCircle(
            color = surface.copy(alpha = 0.45f),
            radius = height * 0.46f,
            center = Offset(width * 0.24f, height * 0.52f)
        )
        drawCircle(
            color = surface.copy(alpha = 0.30f),
            radius = height * 0.34f,
            center = Offset(width * 0.79f, height * 0.42f)
        )

        // Floating leaves around the crock
        drawLeaf(
            center = Offset(width * 0.14f, height * 0.24f),
            length = height * 0.34f,
            width = height * 0.14f,
            angle = -32f,
            color = primary,
            veinColor = surface
        )
        drawLeaf(
            center = Offset(width * 0.86f, height * 0.25f),
            length = height * 0.30f,
            width = height * 0.13f,
            angle = 34f,
            color = secondary,
            veinColor = surface
        )
        drawLeaf(
            center = Offset(width * 0.10f, height * 0.79f),
            length = height * 0.26f,
            width = height * 0.11f,
            angle = 26f,
            color = secondary,
            veinColor = surface
        )
        drawLeaf(
            center = Offset(width * 0.89f, height * 0.80f),
            length = height * 0.28f,
            width = height * 0.12f,
            angle = -24f,
            color = primaryContainer,
            veinColor = primary
        )

        // Ground shadow beneath the crock
        drawOval(
            color = outline.copy(alpha = 0.22f),
            topLeft = Offset(width * 0.30f, height * 0.87f),
            size = Size(width * 0.40f, height * 0.09f)
        )

        val jarWidth = width * 0.30f
        val jarHeight = height * 0.60f
        val jarLeft = width * 0.5f - jarWidth / 2f
        val jarTop = height * 0.26f
        val jarBottom = jarTop + jarHeight
        val jarRadius = CornerRadius(jarWidth * 0.22f, jarWidth * 0.22f)

        // Crock body
        drawRoundRect(
            color = surface,
            topLeft = Offset(jarLeft, jarTop),
            size = Size(jarWidth, jarHeight),
            cornerRadius = jarRadius
        )

        // Compost layers clipped to the rounded crock interior
        val clip = Path().apply {
            addRoundRect(
                RoundRect(
                    left = jarLeft,
                    top = jarTop + height * 0.02f,
                    right = jarLeft + jarWidth,
                    bottom = jarBottom - height * 0.015f,
                    cornerRadius = jarRadius
                )
            )
        }
        clipPath(clip) {
            val innerTop = jarTop + height * 0.04f
            val innerBottom = jarBottom - height * 0.025f
            val bandHeight = (innerBottom - innerTop) / 4f
            val bands = listOf(primary, secondaryContainer, primaryContainer, secondary)
            bands.forEachIndexed { index, color ->
                drawRect(
                    color = color,
                    topLeft = Offset(jarLeft, innerTop + bandHeight * index),
                    size = Size(jarWidth, bandHeight + 1f)
                )
            }

            // Little scraps scattered through the layers
            val scraps = listOf(
                Offset(jarLeft + jarWidth * 0.24f, innerTop + bandHeight * 0.45f),
                Offset(jarLeft + jarWidth * 0.68f, innerTop + bandHeight * 0.55f),
                Offset(jarLeft + jarWidth * 0.42f, innerTop + bandHeight * 1.55f),
                Offset(jarLeft + jarWidth * 0.76f, innerTop + bandHeight * 1.45f),
                Offset(jarLeft + jarWidth * 0.30f, innerTop + bandHeight * 2.50f),
                Offset(jarLeft + jarWidth * 0.64f, innerTop + bandHeight * 2.55f),
                Offset(jarLeft + jarWidth * 0.52f, innerTop + bandHeight * 3.45f)
            )
            scraps.forEachIndexed { index, dot ->
                drawCircle(
                    color = if (index % 2 == 0) surface.copy(alpha = 0.55f) else tertiary.copy(alpha = 0.35f),
                    radius = jarWidth * 0.055f,
                    center = dot
                )
            }
        }

        // Crock outline and rim
        drawRoundRect(
            color = tertiary,
            topLeft = Offset(jarLeft, jarTop),
            size = Size(jarWidth, jarHeight),
            cornerRadius = jarRadius,
            style = Stroke(2.dp.toPx())
        )

        val lidLeft = jarLeft - jarWidth * 0.10f
        val lidWidth = jarWidth * 1.20f
        val lidTop = jarTop - height * 0.075f
        val lidHeight = height * 0.095f
        drawRoundRect(
            color = tertiary,
            topLeft = Offset(lidLeft, lidTop),
            size = Size(lidWidth, lidHeight),
            cornerRadius = CornerRadius(lidHeight / 2f, lidHeight / 2f)
        )
        drawRoundRect(
            color = surface.copy(alpha = 0.25f),
            topLeft = Offset(lidLeft + lidWidth * 0.08f, lidTop + lidHeight * 0.18f),
            size = Size(lidWidth * 0.34f, lidHeight * 0.16f),
            cornerRadius = CornerRadius(lidHeight / 4f, lidHeight / 4f)
        )

        // Lid knob
        drawRoundRect(
            color = primary,
            topLeft = Offset(width * 0.5f - jarWidth * 0.13f, lidTop - height * 0.055f),
            size = Size(jarWidth * 0.26f, height * 0.075f),
            cornerRadius = CornerRadius(height * 0.03f, height * 0.03f)
        )

        // Sprout rising from the lid
        val stemBottom = Offset(width * 0.5f, lidTop - height * 0.02f)
        val stemTop = Offset(width * 0.5f, height * 0.08f)
        drawLine(
            color = primary,
            start = stemBottom,
            end = stemTop,
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLeaf(
            center = Offset(width * 0.5f - height * 0.11f, height * 0.16f),
            length = height * 0.26f,
            width = height * 0.10f,
            angle = -28f,
            color = primaryContainer,
            veinColor = primary
        )
        drawLeaf(
            center = Offset(width * 0.5f + height * 0.11f, height * 0.15f),
            length = height * 0.26f,
            width = height * 0.10f,
            angle = 28f,
            color = primary,
            veinColor = surface
        )
    }
}

/**
 * Compact decorative bar depicting the ideal 1 part greens to 2–3 parts browns ratio.
 */
@Composable
fun SegregationRatioBar(
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(percent = 50)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(shape),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(shape)
                .background(MaterialTheme.colorScheme.primary)
        )
        Box(
            modifier = Modifier
                .weight(2.5f)
                .fillMaxHeight()
                .clip(shape)
                .background(MaterialTheme.colorScheme.secondary)
        )
    }
}

/**
 * Small themed vector illustration badge for each segregation category section header.
 * Purely decorative, so it carries no content description.
 */
@Composable
fun SegregationCategoryIllustration(
    category: SegregationCategory,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val secondary = MaterialTheme.colorScheme.secondary
    val secondaryContainer = MaterialTheme.colorScheme.secondaryContainer
    val tertiary = MaterialTheme.colorScheme.tertiary
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val error = MaterialTheme.colorScheme.error
    val errorContainer = MaterialTheme.colorScheme.errorContainer
    val surface = MaterialTheme.colorScheme.surface

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2f, h / 2f)

        when (category) {
            SegregationCategory.GREENS -> {
                drawCircle(color = primaryContainer, radius = minOf(w, h) * 0.5f, center = center)
                // Twin fresh sprouting leaves
                drawLeaf(
                    center = Offset(w * 0.36f, h * 0.48f),
                    length = w * 0.46f,
                    width = h * 0.16f,
                    angle = -42f,
                    color = primary,
                    veinColor = surface
                )
                drawLeaf(
                    center = Offset(w * 0.64f, h * 0.52f),
                    length = w * 0.42f,
                    width = h * 0.15f,
                    angle = 36f,
                    color = primary.copy(alpha = 0.80f),
                    veinColor = surface
                )
                drawLine(
                    color = primary,
                    start = Offset(w * 0.5f, h * 0.78f),
                    end = Offset(w * 0.5f, h * 0.52f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            SegregationCategory.BROWNS -> {
                drawCircle(color = secondaryContainer, radius = minOf(w, h) * 0.5f, center = center)
                // Layered dry leaves / fibrous twigs
                drawLeaf(
                    center = Offset(w * 0.44f, h * 0.42f),
                    length = w * 0.48f,
                    width = h * 0.15f,
                    angle = -22f,
                    color = secondary.copy(alpha = 0.75f),
                    veinColor = surface
                )
                drawLeaf(
                    center = Offset(w * 0.56f, h * 0.60f),
                    length = w * 0.50f,
                    width = h * 0.16f,
                    angle = 20f,
                    color = secondary,
                    veinColor = surface
                )
            }

            SegregationCategory.RESTRICTED -> {
                drawCircle(color = tertiaryContainer, radius = minOf(w, h) * 0.5f, center = center)
                // Sealed specialized container (bokashi / digester silhouette)
                val bodyW = w * 0.44f
                val bodyH = h * 0.42f
                val bodyL = (w - bodyW) / 2f
                val bodyT = h * 0.34f
                drawRoundRect(
                    color = tertiary,
                    topLeft = Offset(bodyL, bodyT),
                    size = Size(bodyW, bodyH),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                // Sealed lid
                drawRoundRect(
                    color = tertiary,
                    topLeft = Offset(bodyL - w * 0.05f, bodyT - h * 0.10f),
                    size = Size(bodyW + w * 0.10f, h * 0.09f),
                    cornerRadius = CornerRadius(h * 0.045f, h * 0.045f)
                )
                // Subtle lock/seal dot
                drawCircle(
                    color = surface,
                    radius = w * 0.065f,
                    center = Offset(w * 0.5f, bodyT + bodyH * 0.50f)
                )
                drawLine(
                    color = tertiary,
                    start = Offset(w * 0.5f, bodyT + bodyH * 0.42f),
                    end = Offset(w * 0.5f, bodyT + bodyH * 0.56f),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            SegregationCategory.AVOID -> {
                drawCircle(color = errorContainer, radius = minOf(w, h) * 0.5f, center = center)
                // Prohibited circle-slash badge
                val r = minOf(w, h) * 0.28f
                val strokeW = 2.8.dp.toPx()
                drawCircle(
                    color = error,
                    radius = r,
                    center = center,
                    style = Stroke(width = strokeW)
                )
                val offset = r * 0.68f
                drawLine(
                    color = error,
                    start = Offset(center.x - offset, center.y + offset),
                    end = Offset(center.x + offset, center.y - offset),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun DrawScope.drawLeaf(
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
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
