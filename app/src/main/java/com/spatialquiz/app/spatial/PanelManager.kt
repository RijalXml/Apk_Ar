package com.spatialquiz.app.spatial

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages spatial card position, spring physics, and screen containment.
 */
class PanelManager {

    private val _panelState = MutableStateFlow(FloatingPanelState())
    val panelState: StateFlow<FloatingPanelState> = _panelState.asStateFlow()

    fun updateDrag(deltaX: Float, deltaY: Float, screenWidth: Float, screenHeight: Float) {
        _panelState.value = _panelState.value.updatePosition(
            deltaX = deltaX * screenWidth * 1.2f,
            deltaY = deltaY * screenHeight * 1.2f,
            screenWidth = screenWidth,
            screenHeight = screenHeight
        )
    }

    fun setGrabbed(isGrabbed: Boolean) {
        _panelState.value = _panelState.value.copy(
            isGrabbed = isGrabbed,
            scale = if (isGrabbed) 1.04f else 1.0f
        )
    }

    fun setHovered(isHovered: Boolean) {
        _panelState.value = _panelState.value.copy(isHovered = isHovered)
    }

    fun resetToCenter() {
        _panelState.value = _panelState.value.resetToCenter()
    }

    fun dockTo(position: PanelDockPosition, screenWidth: Float, screenHeight: Float) {
        _panelState.value = _panelState.value.dockTo(position, screenWidth, screenHeight)
    }

    fun updateBounds(bounds: Rect) {
        _panelState.value = _panelState.value.copy(boundsInScreen = bounds)
    }
}
