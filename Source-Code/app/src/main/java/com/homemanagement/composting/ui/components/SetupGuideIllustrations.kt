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
import com.homemanagement.composting.model.SetupGuideIllustration
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Hero illustration for the interactive nine-step Composting Setup Guide:
 * a ventilated compost bin showing alternating brown/green layers with a rising sprout.
 * Purely decorative, so it carries no content description.
 */
@Composable
fun SetupGuideHeroIllustration(
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val secondary = MaterialTheme.colorScheme.secondary
    val secondaryContainer = MaterialTheme.colorScheme.secondaryContainer
    val tertiary = MaterialTheme.colorScheme.tertiary
    val surface = MaterialTheme.colorScheme.surface
    val outline = MaterialTheme.colorScheme.outline

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft backdrop circles
        drawCircle(
            color = surface.copy(alpha = 0.45f),
            radius = h * 0.44f,
            center = Offset(w * 0.50f, h * 0.52f)
        )
        drawCircle(
            color = surface.copy(alpha = 0.28f),
            radius = h * 0.24f,
            center = Offset(w * 0.19f, h * 0.40f)
        )
        drawCircle(
            color = surface.copy(alpha = 0.28f),
            radius = h * 0.22f,
            center = Offset(w * 0.81f, h * 0.36f)
        )

        // Subtle airflow lines on left and right
        drawWaveLine(
            startX = w * 0.08f,
            endX = w * 0.28f,
            centerY = h * 0.48f,
            amplitude = h * 0.04f,
            color = primary.copy(alpha = 0.45f),
            strokeWidth = 2.dp.toPx()
        )
        drawWaveLine(
            startX = w * 0.10f,
            endX = w * 0.25f,
            centerY = h * 0.62f,
            amplitude = h * 0.035f,
            color = secondary.copy(alpha = 0.45f),
            strokeWidth = 2.dp.toPx()
        )
        drawWaveLine(
            startX = w * 0.72f,
            endX = w * 0.92f,
            centerY = h * 0.46f,
            amplitude = h * 0.04f,
            color = primary.copy(alpha = 0.45f),
            strokeWidth = 2.dp.toPx()
        )
        drawWaveLine(
            startX = w * 0.75f,
            endX = w * 0.90f,
            centerY = h * 0.60f,
            amplitude = h * 0.035f,
            color = secondary.copy(alpha = 0.45f),
            strokeWidth = 2.dp.toPx()
        )

        // Ground shadow
        drawOval(
            color = outline.copy(alpha = 0.22f),
            topLeft = Offset(w * 0.30f, h * 0.86f),
            size = Size(w * 0.40f, h * 0.09f)
        )

        // Layered compost bin silhouette
        val binW = w * 0.30f
        val binH = h * 0.56f
        val binL = (w - binW) / 2f
        val binT = h * 0.31f
        val binRadius = CornerRadius(binW * 0.14f, binW * 0.14f)

        drawLayeredBin(
            left = binL,
            top = binT,
            width = binW,
            height = binH,
            radius = binRadius,
            layers = listOf(secondary, primary, secondaryContainer),
            borderColor = tertiary,
            surfaceColor = surface
        )

        // Lid
        drawRoundRect(
            color = tertiary,
            topLeft = Offset(binL - binW * 0.08f, binT - h * 0.07f),
            size = Size(binW * 1.16f, h * 0.085f),
            cornerRadius = CornerRadius(h * 0.04f, h * 0.04f)
        )

        // Sprouting plant at the top
        drawLine(
            color = primary,
            start = Offset(w * 0.5f, binT - h * 0.07f),
            end = Offset(w * 0.5f, h * 0.11f),
            strokeWidth = 2.8.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawGuideLeaf(
            center = Offset(w * 0.5f - h * 0.10f, h * 0.16f),
            length = h * 0.24f,
            width = h * 0.10f,
            angle = -28f,
            color = primaryContainer,
            veinColor = primary
        )
        drawGuideLeaf(
            center = Offset(w * 0.5f + h * 0.10f, h * 0.15f),
            length = h * 0.24f,
            width = h * 0.10f,
            angle = 28f,
            color = primary,
            veinColor = surface
        )
    }
}

/**
 * Distinct, theme-aware Canvas illustration for each of the nine setup guide steps.
 * Purely decorative, so it carries no content description.
 */
@Composable
fun SetupStepIllustration(
    illustration: SetupGuideIllustration,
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

        // Subtle base ground shadow
        drawOval(
            color = outline.copy(alpha = 0.18f),
            topLeft = Offset(w * 0.26f, h * 0.82f),
            size = Size(w * 0.48f, h * 0.09f)
        )

        when (illustration) {
            SetupGuideIllustration.SELECT_CONTAINER -> {
                // Aerated stationary bin on left
                val b1W = w * 0.26f
                val b1H = h * 0.52f
                val b1L = w * 0.20f
                val b1T = h * 0.31f
                drawRoundRect(
                    color = primaryContainer,
                    topLeft = Offset(b1L, b1T),
                    size = Size(b1W, b1H),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(b1L, b1T),
                    size = Size(b1W, b1H),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
                    style = Stroke(2.2.dp.toPx())
                )
                // Bin lid
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(b1L - w * 0.025f, b1T - h * 0.08f),
                    size = Size(b1W + w * 0.05f, h * 0.09f),
                    cornerRadius = CornerRadius(h * 0.04f, h * 0.04f)
                )
                // Vent slits
                for (row in 0..2) {
                    val y = b1T + b1H * (0.28f + row * 0.22f)
                    drawLine(
                        color = surface,
                        start = Offset(b1L + b1W * 0.22f, y),
                        end = Offset(b1L + b1W * 0.78f, y),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Tumbler drum on right
                val drumCenter = Offset(w * 0.66f, h * 0.52f)
                val drumR = minOf(w, h) * 0.21f
                // Stand legs
                drawLine(
                    color = tertiary,
                    start = Offset(drumCenter.x - drumR * 0.6f, drumCenter.y + drumR * 0.5f),
                    end = Offset(drumCenter.x - drumR * 0.9f, h * 0.84f),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tertiary,
                    start = Offset(drumCenter.x + drumR * 0.6f, drumCenter.y + drumR * 0.5f),
                    end = Offset(drumCenter.x + drumR * 0.9f, h * 0.84f),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(color = secondaryContainer, radius = drumR, center = drumCenter)
                drawCircle(
                    color = secondary,
                    radius = drumR,
                    center = drumCenter,
                    style = Stroke(2.2.dp.toPx())
                )
                drawCircle(color = tertiary, radius = drumR * 0.16f, center = drumCenter)
            }

            SetupGuideIllustration.CHOOSE_LOCATION -> {
                // Soft shade sun in top right
                val sunCenter = Offset(w * 0.74f, h * 0.25f)
                val sunR = minOf(w, h) * 0.11f
                drawCircle(color = tertiaryContainer, radius = sunR * 1.45f, center = sunCenter)
                drawCircle(color = tertiary, radius = sunR, center = sunCenter)

                // Shaded leafy canopy on left
                drawCircle(
                    color = primaryContainer,
                    radius = minOf(w, h) * 0.22f,
                    center = Offset(w * 0.30f, h * 0.28f)
                )
                drawCircle(
                    color = primary,
                    radius = minOf(w, h) * 0.15f,
                    center = Offset(w * 0.41f, h * 0.32f)
                )

                // Bin in partial shade
                val binW = w * 0.26f
                val binH = h * 0.44f
                drawRoundRect(
                    color = surface,
                    topLeft = Offset(w * 0.37f, h * 0.40f),
                    size = Size(binW, binH),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                drawRoundRect(
                    color = secondary,
                    topLeft = Offset(w * 0.37f, h * 0.40f),
                    size = Size(binW, binH),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
                    style = Stroke(2.2.dp.toPx())
                )
                drawRoundRect(
                    color = secondary,
                    topLeft = Offset(w * 0.35f, h * 0.34f),
                    size = Size(binW + w * 0.04f, h * 0.07f),
                    cornerRadius = CornerRadius(h * 0.03f, h * 0.03f)
                )

                // Breeze / ventilation waves
                drawWaveLine(
                    startX = w * 0.14f,
                    endX = w * 0.33f,
                    centerY = h * 0.57f,
                    amplitude = h * 0.035f,
                    color = primary,
                    strokeWidth = 2.2.dp.toPx()
                )
                drawWaveLine(
                    startX = w * 0.67f,
                    endX = w * 0.86f,
                    centerY = h * 0.54f,
                    amplitude = h * 0.035f,
                    color = primary,
                    strokeWidth = 2.2.dp.toPx()
                )
                drawWaveLine(
                    startX = w * 0.69f,
                    endX = w * 0.84f,
                    centerY = h * 0.66f,
                    amplitude = h * 0.03f,
                    color = secondary,
                    strokeWidth = 2.dp.toPx()
                )
            }

            SetupGuideIllustration.FIRST_BROWN_LAYER -> {
                val binW = w * 0.46f
                val binH = h * 0.60f
                val binL = (w - binW) / 2f
                val binT = h * 0.24f
                drawLayeredBin(
                    left = binL,
                    top = binT,
                    width = binW,
                    height = binH,
                    radius = CornerRadius(w * 0.05f, w * 0.05f),
                    layers = listOf(surface, surface, secondary),
                    borderColor = tertiary,
                    surfaceColor = surface
                )
                // Floating dry leaves settling into the base
                drawGuideLeaf(
                    center = Offset(w * 0.38f, h * 0.38f),
                    length = w * 0.15f,
                    width = h * 0.08f,
                    angle = -25f,
                    color = secondary,
                    veinColor = surface
                )
                drawGuideLeaf(
                    center = Offset(w * 0.58f, h * 0.44f),
                    length = w * 0.16f,
                    width = h * 0.085f,
                    angle = 20f,
                    color = tertiary,
                    veinColor = surface
                )
            }

            SetupGuideIllustration.GREEN_WASTE_LAYER -> {
                val binW = w * 0.46f
                val binH = h * 0.60f
                val binL = (w - binW) / 2f
                val binT = h * 0.24f
                drawLayeredBin(
                    left = binL,
                    top = binT,
                    width = binW,
                    height = binH,
                    radius = CornerRadius(w * 0.05f, w * 0.05f),
                    layers = listOf(surface, primary, secondary),
                    borderColor = tertiary,
                    surfaceColor = surface
                )
                // Fresh green leaf scraps dropping in
                drawGuideLeaf(
                    center = Offset(w * 0.40f, h * 0.26f),
                    length = w * 0.14f,
                    width = h * 0.08f,
                    angle = -30f,
                    color = primary,
                    veinColor = surface
                )
                drawCircle(
                    color = primaryContainer,
                    radius = h * 0.065f,
                    center = Offset(w * 0.58f, h * 0.30f)
                )
            }

            SetupGuideIllustration.SECOND_BROWN_LAYER -> {
                val binW = w * 0.46f
                val binH = h * 0.60f
                val binL = (w - binW) / 2f
                val binT = h * 0.24f
                drawLayeredBin(
                    left = binL,
                    top = binT,
                    width = binW,
                    height = binH,
                    radius = CornerRadius(w * 0.05f, w * 0.05f),
                    layers = listOf(secondaryContainer, primary, secondary),
                    borderColor = tertiary,
                    surfaceColor = surface
                )
                // Top dry brown blanket leaves
                drawGuideLeaf(
                    center = Offset(w * 0.50f, h * 0.18f),
                    length = w * 0.17f,
                    width = h * 0.085f,
                    angle = -10f,
                    color = secondary,
                    veinColor = surface
                )
            }

            SetupGuideIllustration.MAINTAIN_MOISTURE -> {
                // Large central water drop representing balanced sponge moisture
                val dropPath = Path().apply {
                    val cx = w * 0.38f
                    val topY = h * 0.22f
                    val botY = h * 0.72f
                    val halfW = w * 0.14f
                    moveTo(cx, topY)
                    quadraticTo(cx + halfW * 1.4f, h * 0.54f, cx, botY)
                    quadraticTo(cx - halfW * 1.4f, h * 0.54f, cx, topY)
                    close()
                }
                drawPath(path = dropPath, color = primaryContainer)
                drawPath(path = dropPath, color = primary, style = Stroke(2.4.dp.toPx()))
                // Small highlight inside drop
                drawCircle(
                    color = surface.copy(alpha = 0.7f),
                    radius = h * 0.045f,
                    center = Offset(w * 0.35f, h * 0.52f)
                )

                // Stylized moisture balance gauge on the right
                val barX = w * 0.64f
                val barW = w * 0.10f
                val barT = h * 0.24f
                val barH = h * 0.50f
                drawRoundRect(
                    color = secondaryContainer,
                    topLeft = Offset(barX, barT),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                )
                // Optimal damp zone highlight (middle)
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(barX, barT + barH * 0.30f),
                    size = Size(barW, barH * 0.36f),
                    cornerRadius = CornerRadius(barW / 4f, barW / 4f)
                )
                // Pointer tick
                drawLine(
                    color = tertiary,
                    start = Offset(barX - w * 0.04f, barT + barH * 0.48f),
                    end = Offset(barX + barW + w * 0.04f, barT + barH * 0.48f),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            SetupGuideIllustration.TURN_COMPOST -> {
                val center = Offset(w * 0.50f, h * 0.48f)
                val r = minOf(w, h) * 0.28f
                val stroke = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)

                // Upper circular turning arrow
                drawArc(
                    color = primary,
                    startAngle = -140f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(center.x - r, center.y - r),
                    size = Size(r * 2f, r * 2f),
                    style = stroke
                )
                drawArrowTip(
                    tip = pointOnCircle(center, r, -20.0),
                    tangentAngleDeg = 70.0,
                    sizePx = 9.dp.toPx(),
                    color = primary
                )

                // Lower circular turning arrow
                drawArc(
                    color = secondary,
                    startAngle = 40f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(center.x - r, center.y - r),
                    size = Size(r * 2f, r * 2f),
                    style = stroke
                )
                drawArrowTip(
                    tip = pointOnCircle(center, r, 160.0),
                    tangentAngleDeg = 250.0,
                    sizePx = 9.dp.toPx(),
                    color = secondary
                )

                // Mixed organic flakes in center
                drawCircle(color = primary, radius = h * 0.055f, center = Offset(center.x - r * 0.22f, center.y - r * 0.14f))
                drawCircle(color = secondary, radius = h * 0.06f, center = Offset(center.x + r * 0.22f, center.y + r * 0.12f))
                drawCircle(color = tertiary, radius = h * 0.045f, center = Offset(center.x + r * 0.04f, center.y - r * 0.25f))
            }

            SetupGuideIllustration.MONITOR_DECOMPOSITION -> {
                // Warm dark compost mound
                val mound = Path().apply {
                    moveTo(w * 0.20f, h * 0.78f)
                    quadraticTo(w * 0.50f, h * 0.34f, w * 0.80f, h * 0.78f)
                    close()
                }
                drawPath(path = mound, color = secondaryContainer)
                drawPath(path = mound, color = secondary, style = Stroke(2.dp.toPx()))

                // Magnifying glass inspecting texture
                val lensCenter = Offset(w * 0.46f, h * 0.48f)
                val lensR = minOf(w, h) * 0.19f
                drawCircle(color = surface, radius = lensR, center = lensCenter)
                drawCircle(
                    color = primary,
                    radius = lensR,
                    center = lensCenter,
                    style = Stroke(3.dp.toPx())
                )
                // Handle
                drawLine(
                    color = tertiary,
                    start = Offset(lensCenter.x + lensR * 0.70f, lensCenter.y + lensR * 0.70f),
                    end = Offset(lensCenter.x + lensR * 1.45f, lensCenter.y + lensR * 1.45f),
                    strokeWidth = 4.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Crumbly dark dots visible inside lens
                drawCircle(color = tertiary, radius = h * 0.03f, center = Offset(lensCenter.x - lensR * 0.28f, lensCenter.y + lensR * 0.12f))
                drawCircle(color = secondary, radius = h * 0.038f, center = Offset(lensCenter.x + lensR * 0.20f, lensCenter.y - lensR * 0.10f))
                drawCircle(color = primary, radius = h * 0.025f, center = Offset(lensCenter.x + lensR * 0.10f, lensCenter.y + lensR * 0.32f))

                // Gentle heat / airflow curl above mound
                drawWaveLine(
                    startX = w * 0.68f,
                    endX = w * 0.78f,
                    centerY = h * 0.28f,
                    amplitude = h * 0.035f,
                    color = tertiary.copy(alpha = 0.65f),
                    strokeWidth = 2.dp.toPx()
                )
            }

            SetupGuideIllustration.COLLECT_FINISHED_COMPOST -> {
                // Rich finished compost mound
                val mound = Path().apply {
                    moveTo(w * 0.20f, h * 0.80f)
                    quadraticTo(w * 0.50f, h * 0.32f, w * 0.80f, h * 0.80f)
                    close()
                }
                drawPath(path = mound, color = secondary)
                drawCircle(color = tertiary, radius = h * 0.03f, center = Offset(w * 0.38f, h * 0.70f))
                drawCircle(color = tertiary, radius = h * 0.026f, center = Offset(w * 0.52f, h * 0.64f))
                drawCircle(color = secondaryContainer.copy(alpha = 0.7f), radius = h * 0.028f, center = Offset(w * 0.62f, h * 0.72f))

                // Healthy seedling sprouting from the finished compost
                drawLine(
                    color = primary,
                    start = Offset(w * 0.50f, h * 0.55f),
                    end = Offset(w * 0.50f, h * 0.22f),
                    strokeWidth = 3.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawGuideLeaf(
                    center = Offset(w * 0.41f, h * 0.29f),
                    length = w * 0.18f,
                    width = h * 0.10f,
                    angle = -26f,
                    color = primaryContainer,
                    veinColor = primary
                )
                drawGuideLeaf(
                    center = Offset(w * 0.59f, h * 0.27f),
                    length = w * 0.18f,
                    width = h * 0.10f,
                    angle = 26f,
                    color = primary,
                    veinColor = surface
                )
            }
        }
    }
}

private fun DrawScope.drawLayeredBin(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    radius: CornerRadius,
    layers: List<Color>,
    borderColor: Color,
    surfaceColor: Color
) {
    drawRoundRect(
        color = surfaceColor,
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = radius
    )
    val clip = Path().apply {
        addRoundRect(
            RoundRect(
                left = left,
                top = top,
                right = left + width,
                bottom = top + height,
                cornerRadius = radius
            )
        )
    }
    clipPath(clip) {
        val bandH = height / layers.size.toFloat()
        layers.forEachIndexed { index, color ->
            drawRect(
                color = color,
                topLeft = Offset(left, top + bandH * index),
                size = Size(width, bandH + 1f)
            )
        }
    }
    drawRoundRect(
        color = borderColor,
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = radius,
        style = Stroke(2.2.dp.toPx())
    )
}

private fun DrawScope.drawWaveLine(
    startX: Float,
    endX: Float,
    centerY: Float,
    amplitude: Float,
    color: Color,
    strokeWidth: Float
) {
    val midX = (startX + endX) / 2f
    val path = Path().apply {
        moveTo(startX, centerY)
        quadraticTo((startX + midX) / 2f, centerY - amplitude, midX, centerY)
        quadraticTo((midX + endX) / 2f, centerY + amplitude, endX, centerY)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawGuideLeaf(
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

private fun pointOnCircle(center: Offset, radius: Float, angleDeg: Double): Offset {
    val rad = angleDeg * PI / 180.0
    return Offset(
        x = center.x + (radius * cos(rad)).toFloat(),
        y = center.y + (radius * sin(rad)).toFloat()
    )
}

private fun DrawScope.drawArrowTip(
    tip: Offset,
    tangentAngleDeg: Double,
    sizePx: Float,
    color: Color
) {
    val a1 = (tangentAngleDeg + 150.0) * PI / 180.0
    val a2 = (tangentAngleDeg - 150.0) * PI / 180.0
    val path = Path().apply {
        moveTo(tip.x + (sizePx * cos(a1)).toFloat(), tip.y + (sizePx * sin(a1)).toFloat())
        lineTo(tip.x, tip.y)
        lineTo(tip.x + (sizePx * cos(a2)).toFloat(), tip.y + (sizePx * sin(a2)).toFloat())
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}
