package com.example.overlay

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.CrosshairStyle
import com.example.model.PanelUiState
import com.example.state.PanelStateHolder

@Composable
fun FloatingHudOverlay() {
    val state by PanelStateHolder.state.collectAsStateWithLifecycle()
    if (!state.fovEnabled && !state.crosshairEnabled) return

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)

        if (state.fovEnabled) {
            drawFovRing(center = center, state = state)
        }

        if (state.crosshairEnabled) {
            drawCrosshair(center = center, state = state)
        }
    }
}

fun DrawScope.drawFovRing(center: Offset, state: PanelUiState) {
    val fovColor = Color(state.fovColorArgb)
    val radiusPx = (state.aimFov * 0.55f).dp.toPx()
        .coerceAtMost((size.minDimension / 2f) - 8f)
    val strokePx = state.fovStrokeDp.dp.toPx()

    // Soft outer neon halo
    drawCircle(
        color = fovColor.copy(alpha = 0.24f),
        radius = radiusPx,
        center = center,
        style = Stroke(width = strokePx * 2.8f),
    )

    // Crisp main FOV ring
    drawCircle(
        color = fovColor.copy(alpha = 0.92f),
        radius = radiusPx,
        center = center,
        style = Stroke(width = strokePx),
    )
}

fun DrawScope.drawCrosshair(center: Offset, state: PanelUiState) {
    val color = Color(state.crosshairColorArgb)
    val halfSizePx = (state.crosshairSizeDp / 2f).dp.toPx()
    val strokePx = 2.2.dp.toPx()
    val glowColor = color.copy(alpha = 0.28f)

    when (state.crosshairStyle) {
        CrosshairStyle.CLASSIC_PLUS -> {
            val gap = halfSizePx * 0.25f
            drawCrossLines(center, halfSizePx, gap, glowColor, strokePx * 2.2f)
            drawCrossLines(center, halfSizePx, gap, color, strokePx)
            drawCircle(color = color, radius = 2.dp.toPx(), center = center)
        }

        CrosshairStyle.TACTICAL_DOT -> {
            val dotRadius = (halfSizePx * 0.28f).coerceAtLeast(3.dp.toPx())
            drawCircle(color = glowColor, radius = dotRadius * 1.8f, center = center)
            drawCircle(color = color, radius = dotRadius, center = center)
            drawCircle(
                color = Color.Black.copy(alpha = 0.55f),
                radius = dotRadius,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        CrosshairStyle.X_RETICLE -> {
            val diag = halfSizePx * 0.78f
            val gap = diag * 0.26f
            drawDiagonalX(center, diag, gap, glowColor, strokePx * 2.2f)
            drawDiagonalX(center, diag, gap, color, strokePx)
            drawCircle(color = color, radius = 2.dp.toPx(), center = center)
        }

        CrosshairStyle.CIRCLE_CROSS -> {
            val ringRadius = halfSizePx * 0.65f
            drawCircle(
                color = glowColor,
                radius = ringRadius,
                center = center,
                style = Stroke(width = strokePx * 2f),
            )
            drawCircle(
                color = color,
                radius = ringRadius,
                center = center,
                style = Stroke(width = strokePx * 0.9f),
            )
            val gap = ringRadius * 0.45f
            drawCrossLines(center, halfSizePx, gap, glowColor, strokePx * 2f)
            drawCrossLines(center, halfSizePx, gap, color, strokePx)
            drawCircle(color = color, radius = 2.dp.toPx(), center = center)
        }

        CrosshairStyle.DIAMOND -> {
            val diamond = Path().apply {
                moveTo(center.x, center.y - halfSizePx)
                lineTo(center.x + halfSizePx, center.y)
                lineTo(center.x, center.y + halfSizePx)
                lineTo(center.x - halfSizePx, center.y)
                close()
            }
            drawPath(
                path = diamond,
                color = glowColor,
                style = Stroke(width = strokePx * 2.2f),
            )
            drawPath(
                path = diamond,
                color = color,
                style = Stroke(width = strokePx),
            )
            drawCircle(color = color, radius = 2.5.dp.toPx(), center = center)
        }
    }
}

private fun DrawScope.drawCrossLines(
    center: Offset,
    extent: Float,
    gap: Float,
    color: Color,
    strokeWidth: Float,
) {
    drawLine(
        color = color,
        start = Offset(center.x - extent, center.y),
        end = Offset(center.x - gap, center.y),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = color,
        start = Offset(center.x + gap, center.y),
        end = Offset(center.x + extent, center.y),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = color,
        start = Offset(center.x, center.y - extent),
        end = Offset(center.x, center.y - gap),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = color,
        start = Offset(center.x, center.y + gap),
        end = Offset(center.x, center.y + extent),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawDiagonalX(
    center: Offset,
    extent: Float,
    gap: Float,
    color: Color,
    strokeWidth: Float,
) {
    drawLine(
        color = color,
        start = Offset(center.x - extent, center.y - extent),
        end = Offset(center.x - gap, center.y - gap),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = color,
        start = Offset(center.x + gap, center.y + gap),
        end = Offset(center.x + extent, center.y + extent),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = color,
        start = Offset(center.x + extent, center.y - extent),
        end = Offset(center.x + gap, center.y - gap),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = color,
        start = Offset(center.x - gap, center.y + gap),
        end = Offset(center.x - extent, center.y + extent),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
    )
}
