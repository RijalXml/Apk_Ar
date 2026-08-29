package com.spatialquiz.app.spatial

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.spatialquiz.app.handtracking.SpatialGestureData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SpatialCursorState(
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val isVisible: Boolean = false,
    val isPinching: Boolean = false,
    val isHovering: Boolean = false,
    val isGrabbing: Boolean = false,
    val dwellProgress: Float = 0f,
    val trailPoints: List<Offset> = emptyList()
)

class SpatialCursorManager {
    private val _cursorState = MutableStateFlow(SpatialCursorState())
    val cursorState: StateFlow<SpatialCursorState> = _cursorState.asStateFlow()

    private val maxTrail = 8
    private val trailHistory = ArrayDeque<Offset>()

    fun updateFromGesture(gesture: SpatialGestureData, screenWidth: Float, screenHeight: Float) {
        if (!gesture.isHandPresent) {
            trailHistory.clear()
            _cursorState.value = _cursorState.value.copy(
                isVisible = false,
                isPinching = false,
                isGrabbing = false,
                dwellProgress = 0f,
                trailPoints = emptyList()
            )
            return
        }

        val px = gesture.pointerX * screenWidth
        val py = gesture.pointerY * screenHeight
        val currentOffset = Offset(px, py)

        trailHistory.addFirst(currentOffset)
        if (trailHistory.size > maxTrail) {
            trailHistory.removeLast()
        }

        _cursorState.value = SpatialCursorState(
            x = gesture.pointerX,
            y = gesture.pointerY,
            isVisible = true,
            isPinching = gesture.isPinching,
            isHovering = gesture.gestureState == com.spatialquiz.app.handtracking.GestureState.HOVER,
            isGrabbing = gesture.gestureState == com.spatialquiz.app.handtracking.GestureState.GRABBING ||
                    gesture.gestureState == com.spatialquiz.app.handtracking.GestureState.DRAGGING,
            dwellProgress = gesture.dwellProgress,
            trailPoints = trailHistory.toList()
        )
    }
}

/**
 * Holographic Virtual Hand Pointer / Spatial Cursor
 */
@Composable
fun SpatialCursorView(
    cursorState: SpatialCursorState,
    screenWidth: Float,
    screenHeight: Float,
    modifier: Modifier = Modifier
) {
    if (!cursorState.isVisible) return

    val scaleAnim = remember { Animatable(1.0f) }

    LaunchedEffect(cursorState.isPinching) {
        if (cursorState.isPinching) {
            scaleAnim.animateTo(0.85f, tween(120, easing = FastOutSlowInEasing))
        } else {
            scaleAnim.animateTo(1.0f, tween(180, easing = FastOutSlowInEasing))
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val centerX = cursorState.x * screenWidth
        val centerY = cursorState.y * screenHeight
        val center = Offset(centerX, centerY)

        // Draw cursor trailing glow line
        val trail = cursorState.trailPoints
        for (i in 0 until trail.size - 1) {
            val p1 = trail[i]
            val p2 = trail[i + 1]
            val alpha = (1f - (i.toFloat() / trail.size)) * 0.45f
            drawLine(
                color = Color(0xFF00F0FF).copy(alpha = alpha),
                start = p1,
                end = p2,
                strokeWidth = (trail.size - i).toFloat() * 1.5f,
                cap = StrokeCap.Round
            )
        }

        val baseRadius = (if (cursorState.isGrabbing) 24.dp else 16.dp).toPx() * scaleAnim.value

        // Outer ambient glow ring
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    if (cursorState.isPinching) Color(0x99FF007F) else Color(0x8000F0FF),
                    Color.Transparent
                ),
                center = center,
                radius = baseRadius * 2.5f
            ),
            center = center,
            radius = baseRadius * 2.5f
        )

        // Core pointer dot
        val coreColor = when {
            cursorState.isGrabbing -> Color(0xFFFFB703) // Grab amber
            cursorState.isPinching -> Color(0xFFFF2A85) // Pinch neon pink
            else -> Color(0xFF00F0FF) // Cyber cyan
        }

        drawCircle(
            color = coreColor,
            center = center,
            radius = baseRadius * 0.55f
        )

        // Inner white hot spot
        drawCircle(
            color = Color.White,
            center = center,
            radius = baseRadius * 0.22f
        )

        // Outer targeting reticle ring
        drawCircle(
            color = coreColor.copy(alpha = 0.85f),
            center = center,
            radius = baseRadius,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Dwell / Hold progress arc around cursor
        if (cursorState.dwellProgress > 0.05f) {
            val sweepAngle = cursorState.dwellProgress * 360f
            drawArc(
                color = Color(0xFF00FF88),
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = Offset(centerX - baseRadius * 1.5f, centerY - baseRadius * 1.5f),
                size = androidx.compose.ui.geometry.Size(baseRadius * 3f, baseRadius * 3f),
                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}
