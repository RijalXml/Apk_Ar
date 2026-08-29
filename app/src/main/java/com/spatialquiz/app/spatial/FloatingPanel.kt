package com.spatialquiz.app.spatial

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

enum class PanelDockPosition {
    CENTER,
    LEFT,
    RIGHT,
    TOP,
    BOTTOM,
    CUSTOM
}

/**
 * State representing a 3D Floating Window in Spatial Computing space.
 */
data class FloatingPanelState(
    val id: String = "quiz_card",
    val positionOffset: Offset = Offset(0f, 0f),
    val targetOffset: Offset = Offset(0f, 0f),
    val rotationX: Float = 0f,
    val rotationY: Float = 0f,
    val rotationZ: Float = 0f,
    val depthZ: Float = 0f,
    val scale: Float = 1.0f,
    val isGrabbed: Boolean = false,
    val isHovered: Boolean = false,
    val dockPosition: PanelDockPosition = PanelDockPosition.CENTER,
    val boundsInScreen: Rect = Rect.Zero
) {
    fun updatePosition(deltaX: Float, deltaY: Float, screenWidth: Float, screenHeight: Float): FloatingPanelState {
        val maxOffsetX = screenWidth * 0.40f
        val maxOffsetY = screenHeight * 0.35f

        val newX = (positionOffset.x + deltaX).coerceIn(-maxOffsetX, maxOffsetX)
        val newY = (positionOffset.y + deltaY).coerceIn(-maxOffsetY, maxOffsetY)

        // Dynamic 3D tilt based on drag inertia and position on screen
        val targetRotY = (newX / maxOffsetX) * 16f
        val targetRotX = -(newY / maxOffsetY) * 12f

        return copy(
            positionOffset = Offset(newX, newY),
            targetOffset = Offset(newX, newY),
            rotationX = targetRotX,
            rotationY = targetRotY,
            scale = if (isGrabbed) 1.03f else 1.0f,
            dockPosition = PanelDockPosition.CUSTOM
        )
    }

    fun resetToCenter(): FloatingPanelState {
        return copy(
            positionOffset = Offset(0f, 0f),
            targetOffset = Offset(0f, 0f),
            rotationX = 0f,
            rotationY = 0f,
            rotationZ = 0f,
            scale = 1.0f,
            isGrabbed = false,
            dockPosition = PanelDockPosition.CENTER
        )
    }

    fun dockTo(position: PanelDockPosition, screenWidth: Float, screenHeight: Float): FloatingPanelState {
        val (ox, oy, rx, ry) = when (position) {
            PanelDockPosition.CENTER -> listOf(0f, 0f, 0f, 0f)
            PanelDockPosition.LEFT -> listOf(-screenWidth * 0.25f, 0f, 0f, 12f)
            PanelDockPosition.RIGHT -> listOf(screenWidth * 0.25f, 0f, 0f, -12f)
            PanelDockPosition.TOP -> listOf(0f, -screenHeight * 0.20f, -10f, 0f)
            PanelDockPosition.BOTTOM -> listOf(0f, screenHeight * 0.20f, 10f, 0f)
            PanelDockPosition.CUSTOM -> listOf(positionOffset.x, positionOffset.y, rotationX, rotationY)
        }

        return copy(
            positionOffset = Offset(ox, oy),
            targetOffset = Offset(ox, oy),
            rotationX = rx,
            rotationY = ry,
            dockPosition = position
        )
    }
}
