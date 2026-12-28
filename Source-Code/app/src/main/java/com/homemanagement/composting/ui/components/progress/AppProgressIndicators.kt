package com.homemanagement.composting.ui.components.progress

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.ui.theme.ComponentSizes

/**
 * Circular progress indicator with themed colors.
 * Pass [progress] (0f..1f) for a determinate indicator, or null for indeterminate.
 */
@Composable
fun AppCircularProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    size: Dp = ComponentSizes.progressIndicator,
    strokeWidth: Dp = 4.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.primaryContainer
) {
    val clampedProgress = progress?.coerceIn(0f, 1f)
    if (clampedProgress == null) {
        CircularProgressIndicator(
            modifier = modifier.size(size),
            color = color,
            strokeWidth = strokeWidth,
            trackColor = trackColor
        )
    } else {
        CircularProgressIndicator(
            progress = { clampedProgress },
            modifier = modifier.size(size),
            color = color,
            strokeWidth = strokeWidth,
            trackColor = trackColor
        )
    }
}

/**
 * Linear progress indicator with themed colors.
 * Pass [progress] (0f..1f) for a determinate indicator, or null for indeterminate.
 */
@Composable
fun AppLinearProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.primaryContainer
) {
    val clampedProgress = progress?.coerceIn(0f, 1f)
    if (clampedProgress == null) {
        LinearProgressIndicator(
            modifier = modifier.fillMaxWidth(),
            color = color,
            trackColor = trackColor
        )
    } else {
        LinearProgressIndicator(
            progress = { clampedProgress },
            modifier = modifier.fillMaxWidth(),
            color = color,
            trackColor = trackColor
        )
    }
}
