package com.kandy.pocketguard.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Nothing OS Segmented Block Progress Bar.
 * Consists of discrete blocks that light up according to progress.
 */
@Composable
fun NDotProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    barHeight: Dp = 10.dp,
    totalBlocks: Int = 20,
    blockSpacing: Dp = 3.dp,
    unlitColor: Color = Color(0xFF222228)
) {
    val clampedProgress = progress.coerceAtLeast(0f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
    ) {
        val totalWidth = size.width
        val barHeightPx = size.height
        val spacingPx = blockSpacing.toPx()
        val availableWidth = totalWidth - (spacingPx * (totalBlocks - 1))
        val blockWidthPx = (availableWidth / totalBlocks).coerceAtLeast(1f)

        val litCount = (clampedProgress * totalBlocks).toInt().coerceIn(0, totalBlocks)

        for (i in 0 until totalBlocks) {
            val isLit = i < litCount
            val blockColor = if (isLit) color else unlitColor
            val x = i * (blockWidthPx + spacingPx)

            drawRoundRect(
                color = blockColor,
                topLeft = Offset(x, 0f),
                size = Size(blockWidthPx, barHeightPx),
                cornerRadius = CornerRadius(barHeightPx * 0.3f, barHeightPx * 0.3f)
            )
        }
    }
}
