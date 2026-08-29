package com.spatialquiz.app.spatial

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.spatialquiz.app.handtracking.GestureState
import com.spatialquiz.app.handtracking.SpatialGestureData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class InteractiveTarget(
    val id: String,
    val bounds: Rect,
    val isDragHandle: Boolean = false,
    val onClick: () -> Unit
)

class SpatialInteractionController(
    private val context: Context,
    private val panelManager: PanelManager,
    private val cursorManager: SpatialCursorManager
) {
    private val targets = mutableMapOf<String, InteractiveTarget>()

    private val _hoveredTargetId = MutableStateFlow<String?>(null)
    val hoveredTargetId: StateFlow<String?> = _hoveredTargetId.asStateFlow()

    private val _activeDragTargetId = MutableStateFlow<String?>(null)
    val activeDragTargetId: StateFlow<String?> = _activeDragTargetId.asStateFlow()

    private var wasPinchingLastFrame = false
    private var lastClickTime = 0L

    private val vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun registerTarget(target: InteractiveTarget) {
        targets[target.id] = target
    }

    fun unregisterTarget(id: String) {
        targets.remove(id)
    }

    fun clearTargets() {
        targets.clear()
    }

    private fun triggerHaptic(strong: Boolean = false) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = if (strong) {
                    VibrationEffect.createOneShot(45, VibrationEffect.DEFAULT_AMPLITUDE)
                } else {
                    VibrationEffect.createOneShot(20, 150)
                }
                vibrator?.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(if (strong) 45L else 20L)
            }
        } catch (_: Exception) {}
    }

    fun processInteraction(
        gesture: SpatialGestureData,
        screenWidth: Float,
        screenHeight: Float
    ) {
        cursorManager.updateFromGesture(gesture, screenWidth, screenHeight)

        if (!gesture.isHandPresent) {
            _hoveredTargetId.value = null
            _activeDragTargetId.value = null
            panelManager.setGrabbed(false)
            wasPinchingLastFrame = false
            return
        }

        val cursorPoint = Offset(gesture.pointerX * screenWidth, gesture.pointerY * screenHeight)

        // Find hovered target under cursor
        var foundTarget: InteractiveTarget? = null
        for (target in targets.values) {
            if (target.bounds.contains(cursorPoint)) {
                foundTarget = target
                break
            }
        }

        val currentHoverId = foundTarget?.id
        if (_hoveredTargetId.value != currentHoverId) {
            if (currentHoverId != null) {
                triggerHaptic(false)
            }
            _hoveredTargetId.value = currentHoverId
            panelManager.setHovered(foundTarget?.isDragHandle == true)
        }

        val isPinchingNow = gesture.isPinching
        val isPinchStart = isPinchingNow && !wasPinchingLastFrame
        val isPinchRelease = !isPinchingNow && wasPinchingLastFrame
        val now = System.currentTimeMillis()

        // Handle Card Dragging via Pinch
        if (isPinchStart) {
            if (foundTarget != null && foundTarget.isDragHandle) {
                _activeDragTargetId.value = foundTarget.id
                panelManager.setGrabbed(true)
                triggerHaptic(true)
            }
        }

        if (gesture.gestureState == GestureState.DRAGGING && _activeDragTargetId.value != null) {
            panelManager.updateDrag(gesture.dragDeltaX, gesture.dragDeltaY, screenWidth, screenHeight)
        }

        if (isPinchRelease) {
            if (_activeDragTargetId.value != null) {
                panelManager.setGrabbed(false)
                _activeDragTargetId.value = null
                triggerHaptic(false)
            }
        }

        // Handle Clicking via Pinch on non-drag buttons
        if (isPinchStart && foundTarget != null && !foundTarget.isDragHandle) {
            if (now - lastClickTime > 400L) {
                lastClickTime = now
                triggerHaptic(true)
                foundTarget.onClick()
            }
        }

        // Handle Clicking via Dwell / Hold
        if (gesture.isDwellTriggered && foundTarget != null && !foundTarget.isDragHandle) {
            if (now - lastClickTime > 600L) {
                lastClickTime = now
                triggerHaptic(true)
                foundTarget.onClick()
            }
        }

        wasPinchingLastFrame = isPinchingNow
    }
}
