package com.spatialquiz.app.handtracking

import android.graphics.RectF

/**
 * 21 Standard Hand Landmarks
 */
enum class HandLandmarkType {
    WRIST,
    THUMB_CMC,
    THUMB_MCP,
    THUMB_IP,
    THUMB_TIP,
    INDEX_MCP,
    INDEX_PIP,
    INDEX_DIP,
    INDEX_TIP,
    MIDDLE_MCP,
    MIDDLE_PIP,
    MIDDLE_DIP,
    MIDDLE_TIP,
    RING_MCP,
    RING_PIP,
    RING_DIP,
    RING_TIP,
    PINKY_MCP,
    PINKY_PIP,
    PINKY_DIP,
    PINKY_TIP
}

/**
 * Normalized 3D coordinate point [0.0..1.0]
 */
data class LandmarkPoint(
    val x: Float,
    val y: Float,
    val z: Float = 0f,
    val confidence: Float = 1.0f
) {
    fun distanceTo(other: LandmarkPoint): Float {
        val dx = x - other.x
        val dy = y - other.y
        val dz = z - other.z
        return kotlin.math.sqrt(dx * dx + dy * dy + dz * dz)
    }

    fun lerp(target: LandmarkPoint, factor: Float): LandmarkPoint {
        return LandmarkPoint(
            x = x + (target.x - x) * factor,
            y = y + (target.y - y) * factor,
            z = z + (target.z - z) * factor,
            confidence = target.confidence
        )
    }
}

/**
 * Complete result of hand tracking frame
 */
data class HandResult(
    val isDetected: Boolean = false,
    val landmarks: Map<HandLandmarkType, LandmarkPoint> = emptyMap(),
    val boundingBox: RectF = RectF(),
    val isLeftHand: Boolean = false,
    val confidence: Float = 0f,
    val timestamp: Long = System.currentTimeMillis(),
    val fps: Float = 0f
) {
    val wrist: LandmarkPoint? get() = landmarks[HandLandmarkType.WRIST]
    val thumbTip: LandmarkPoint? get() = landmarks[HandLandmarkType.THUMB_TIP]
    val indexTip: LandmarkPoint? get() = landmarks[HandLandmarkType.INDEX_TIP]
    val middleTip: LandmarkPoint? get() = landmarks[HandLandmarkType.MIDDLE_TIP]
    val ringTip: LandmarkPoint? get() = landmarks[HandLandmarkType.RING_TIP]
    val pinkyTip: LandmarkPoint? get() = landmarks[HandLandmarkType.PINKY_TIP]
    val indexMcp: LandmarkPoint? get() = landmarks[HandLandmarkType.INDEX_MCP]
    val palmCenter: LandmarkPoint?
        get() {
            val w = wrist ?: return null
            val i = indexMcp ?: return null
            val m = landmarks[HandLandmarkType.MIDDLE_MCP] ?: return null
            return LandmarkPoint(
                x = (w.x + i.x + m.x) / 3f,
                y = (w.y + i.y + m.y) / 3f,
                z = (w.z + i.z + m.z) / 3f
            )
        }

    // Pinch distance between thumb tip and index tip in normalized space
    val pinchDistance: Float
        get() {
            val thumb = thumbTip ?: return 1f
            val index = indexTip ?: return 1f
            return thumb.distanceTo(index)
        }
}
