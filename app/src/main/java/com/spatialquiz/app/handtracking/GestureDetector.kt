package com.spatialquiz.app.handtracking

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.sqrt

/**
 * State machine representing spatial hand interaction stages
 */
enum class GestureState {
    IDLE,
    HOVER,
    PINCH_START,
    GRABBING,
    DRAGGING,
    PINCH_RELEASE
}

data class SpatialGestureData(
    val gestureState: GestureState = GestureState.IDLE,
    val isPointing: Boolean = false,
    val isPinching: Boolean = false,
    val pinchDistance: Float = 1.0f,
    val pointerX: Float = 0.5f,
    val pointerY: Float = 0.5f,
    val rawX: Float = 0.5f,
    val rawY: Float = 0.5f,
    val dragDeltaX: Float = 0f,
    val dragDeltaY: Float = 0f,
    val dwellProgress: Float = 0f,
    val isDwellTriggered: Boolean = false,
    val confidence: Float = 0f,
    val isHandPresent: Boolean = false
)

class SpatialGestureDetector {

    private val _gestureFlow = MutableStateFlow(SpatialGestureData())
    val gestureFlow: StateFlow<SpatialGestureData> = _gestureFlow.asStateFlow()

    // Calibration constants
    private val PINCH_ENTER_THRESHOLD = 0.078f
    private val PINCH_EXIT_THRESHOLD = 0.098f
    private val DRAG_MOVEMENT_THRESHOLD = 0.008f
    private val DWELL_TIME_MS = 900L
    private val DWELL_RADIUS = 0.045f

    // Internal state
    private var isCurrentlyPinching = false
    private var grabOriginX = 0.5f
    private var grabOriginY = 0.5f
    private var prevPointerX = 0.5f
    private var prevPointerY = 0.5f
    private var smoothedPointerX = 0.5f
    private var smoothedPointerY = 0.5f

    // Dwell timer state
    private var dwellAnchorX = 0.5f
    private var dwellAnchorY = 0.5f
    private var dwellStartTime = 0L
    private var dwellFired = false

    fun processHand(handResult: HandResult) {
        if (!handResult.isDetected) {
            isCurrentlyPinching = false
            dwellStartTime = 0L
            dwellFired = false
            _gestureFlow.value = _gestureFlow.value.copy(
                gestureState = GestureState.IDLE,
                isPointing = false,
                isPinching = false,
                isHandPresent = false,
                dwellProgress = 0f,
                isDwellTriggered = false
            )
            return
        }

        val indexTip = handResult.indexTip ?: return
        val thumbTip = handResult.thumbTip ?: return

        val rawIndexX = indexTip.x
        val rawIndexY = indexTip.y

        // Exponential smoothing for cursor (removes hand tremors)
        val alpha = 0.40f
        smoothedPointerX = smoothedPointerX + alpha * (rawIndexX - smoothedPointerX)
        smoothedPointerY = smoothedPointerY + alpha * (rawIndexY - smoothedPointerY)

        val pinchDist = handResult.pinchDistance

        // Pinch Hysteresis
        val wasPinching = isCurrentlyPinching
        if (!isCurrentlyPinching && pinchDist < PINCH_ENTER_THRESHOLD) {
            isCurrentlyPinching = true
        } else if (isCurrentlyPinching && pinchDist > PINCH_EXIT_THRESHOLD) {
            isCurrentlyPinching = false
        }

        // Gesture state transitions
        var newState = _gestureFlow.value.gestureState
        var dragDeltaX = 0f
        var dragDeltaY = 0f

        if (isCurrentlyPinching) {
            if (!wasPinching) {
                newState = GestureState.PINCH_START
                grabOriginX = smoothedPointerX
                grabOriginY = smoothedPointerY
            } else {
                val dx = smoothedPointerX - grabOriginX
                val dy = smoothedPointerY - grabOriginY
                val distFromGrab = sqrt(dx * dx + dy * dy)

                if (distFromGrab > DRAG_MOVEMENT_THRESHOLD || newState == GestureState.DRAGGING) {
                    newState = GestureState.DRAGGING
                    dragDeltaX = smoothedPointerX - prevPointerX
                    dragDeltaY = smoothedPointerY - prevPointerY
                } else {
                    newState = GestureState.GRABBING
                }
            }
        } else {
            if (wasPinching) {
                newState = GestureState.PINCH_RELEASE
            } else {
                newState = GestureState.HOVER
            }
        }

        // Dwell click calculation (hover without moving triggers click)
        val now = System.currentTimeMillis()
        val dwellDist = sqrt(
            (smoothedPointerX - dwellAnchorX) * (smoothedPointerX - dwellAnchorX) +
            (smoothedPointerY - dwellAnchorY) * (smoothedPointerY - dwellAnchorY)
        )

        var dwellProgress = 0f
        var isDwellTriggered = false

        if (dwellDist > DWELL_RADIUS || isCurrentlyPinching) {
            dwellAnchorX = smoothedPointerX
            dwellAnchorY = smoothedPointerY
            dwellStartTime = now
            dwellFired = false
        } else {
            val elapsed = now - dwellStartTime
            if (elapsed in 100..DWELL_TIME_MS) {
                dwellProgress = (elapsed.toFloat() / DWELL_TIME_MS).coerceIn(0f, 1f)
            } else if (elapsed > DWELL_TIME_MS && !dwellFired) {
                dwellProgress = 1f
                isDwellTriggered = true
                dwellFired = true
            }
        }

        prevPointerX = smoothedPointerX
        prevPointerY = smoothedPointerY

        _gestureFlow.value = SpatialGestureData(
            gestureState = newState,
            isPointing = true,
            isPinching = isCurrentlyPinching,
            pinchDistance = pinchDist,
            pointerX = smoothedPointerX,
            pointerY = smoothedPointerY,
            rawX = rawIndexX,
            rawY = rawIndexY,
            dragDeltaX = dragDeltaX,
            dragDeltaY = dragDeltaY,
            dwellProgress = dwellProgress,
            isDwellTriggered = isDwellTriggered,
            confidence = handResult.confidence,
            isHandPresent = true
        )
    }
}
