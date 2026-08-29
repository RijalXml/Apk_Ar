package com.spatialquiz.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spatialquiz.app.handtracking.HandLandmarkType
import com.spatialquiz.app.handtracking.HandResult
import com.spatialquiz.app.spatial.FloatingPanelState
import com.spatialquiz.app.spatial.InteractiveTarget
import com.spatialquiz.app.spatial.SpatialInteractionController

/**
 * 3D Floating Glassmorphic Panel with dynamic spatial perspective and glowing border.
 */
@Composable
fun GlassPanel(
    panelState: FloatingPanelState,
    modifier: Modifier = Modifier,
    targetId: String = "quiz_card",
    interactionController: SpatialInteractionController? = null,
    borderColor: Color = Color(0xFF00F0FF),
    glowColor: Color = Color(0x3300F0FF),
    cornerRadius: Dp = 24.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val scaleAnim = remember { Animatable(1.0f) }

    LaunchedEffect(panelState.isGrabbed) {
        scaleAnim.animateTo(
            targetValue = if (panelState.isGrabbed) 1.035f else 1.0f,
            animationSpec = tween(150, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                translationX = panelState.positionOffset.x
                translationY = panelState.positionOffset.y
                rotationX = panelState.rotationX
                rotationY = panelState.rotationY
                rotationZ = panelState.rotationZ
                scaleX = scaleAnim.value
                scaleY = scaleAnim.value
                cameraDistance = 12f * density
            }
            .shadow(
                elevation = if (panelState.isGrabbed) 28.dp else 16.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = Color(0xFF00F0FF),
                spotColor = Color(0xFF9D4EDD)
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xEE0D1527),
                        Color(0xCC090E1A)
                    )
                )
            )
            .border(
                BorderStroke(
                    width = if (panelState.isGrabbed) 2.5.dp else 1.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            borderColor.copy(alpha = if (panelState.isGrabbed) 1.0f else 0.8f),
                            Color(0x449D4EDD),
                            borderColor.copy(alpha = 0.3f)
                        )
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .drawBehind {
                // Subtle holographic ambient grid in glass background
                val gridSpacing = 32.dp.toPx()
                val stepX = (size.width / gridSpacing).toInt()
                val stepY = (size.height / gridSpacing).toInt()
                for (i in 0..stepX) {
                    val x = i * gridSpacing
                    drawLine(
                        color = Color(0x0D00F0FF),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1f
                    )
                }
                for (j in 0..stepY) {
                    val y = j * gridSpacing
                    drawLine(
                        color = Color(0x0D00F0FF),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }
            }
            .padding(16.dp),
        content = content
    )
}

/**
 * Top Drag Handle for moving floating spatial windows
 */
@Composable
fun SpatialDragHandle(
    id: String = "drag_handle",
    interactionController: SpatialInteractionController,
    isGrabbed: Boolean = false,
    title: String = "FLOATING SPATIAL PANEL",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .onGloballyPositioned { coordinates ->
                interactionController.registerTarget(
                    InteractiveTarget(
                        id = id,
                        bounds = coordinates.boundsInRoot(),
                        isDragHandle = true,
                        onClick = {}
                    )
                )
            }
            .clip(RoundedCornerShape(12.dp))
            .background(if (isGrabbed) Color(0x44FFB703) else Color(0x2200F0FF))
            .border(
                1.dp,
                if (isGrabbed) Color(0xFFFFB703) else Color(0x3300F0FF),
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(if (isGrabbed) Color(0xFFFFB703) else Color(0x8800F0FF))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isGrabbed) "🤏 DRAGGING..." else "🖐 $title",
                color = if (isGrabbed) Color(0xFFFFB703) else Color(0xAA00F0FF),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}

/**
 * Holographic Interactive Spatial Button
 */
@Composable
fun SpatialButton(
    id: String,
    text: String,
    onClick: () -> Unit,
    interactionController: SpatialInteractionController,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    accentColor: Color = Color(0xFF00F0FF),
    icon: @Composable (() -> Unit)? = null
) {
    var isHovered by remember { mutableStateOf(false) }

    LaunchedEffect(interactionController.hoveredTargetId) {
        interactionController.hoveredTargetId.collect { hoveredId ->
            isHovered = (hoveredId == id)
        }
    }

    val glowAlpha by rememberInfiniteTransition(label = "btn_glow").animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Box(
        modifier = modifier
            .onGloballyPositioned { coordinates ->
                interactionController.registerTarget(
                    InteractiveTarget(
                        id = id,
                        bounds = coordinates.boundsInRoot(),
                        isDragHandle = false,
                        onClick = onClick
                    )
                )
            }
            .clip(RoundedCornerShape(14.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = when {
                        isHovered -> listOf(accentColor.copy(alpha = 0.45f), Color(0x559D4EDD))
                        isHighlighted -> listOf(accentColor.copy(alpha = 0.30f), Color(0x339D4EDD))
                        else -> listOf(Color(0x1F00F0FF), Color(0x150F172A))
                    }
                )
            )
            .border(
                width = if (isHovered) 2.dp else 1.2.dp,
                color = when {
                    isHovered -> accentColor.copy(alpha = glowAlpha)
                    isHighlighted -> accentColor
                    else -> Color(0x4400F0FF)
                },
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag(id),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                icon()
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = if (isHovered) Color.White else accentColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }
    }
}

/**
 * Overlay visualizing real-time detected hand landmarks & skeleton bones.
 */
@Composable
fun SpatialHandOverlay(
    handResult: HandResult,
    screenWidth: Float,
    screenHeight: Float,
    isPinching: Boolean,
    modifier: Modifier = Modifier
) {
    if (!handResult.isDetected) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val landmarks = handResult.landmarks

        fun getPoint(type: HandLandmarkType): Offset? {
            val pt = landmarks[type] ?: return null
            return Offset(pt.x * screenWidth, pt.y * screenHeight)
        }

        // Bone connections
        val bonePairs = listOf(
            // Thumb
            HandLandmarkType.WRIST to HandLandmarkType.THUMB_CMC,
            HandLandmarkType.THUMB_CMC to HandLandmarkType.THUMB_MCP,
            HandLandmarkType.THUMB_MCP to HandLandmarkType.THUMB_IP,
            HandLandmarkType.THUMB_IP to HandLandmarkType.THUMB_TIP,
            // Index
            HandLandmarkType.WRIST to HandLandmarkType.INDEX_MCP,
            HandLandmarkType.INDEX_MCP to HandLandmarkType.INDEX_PIP,
            HandLandmarkType.INDEX_PIP to HandLandmarkType.INDEX_DIP,
            HandLandmarkType.INDEX_DIP to HandLandmarkType.INDEX_TIP,
            // Middle
            HandLandmarkType.WRIST to HandLandmarkType.MIDDLE_MCP,
            HandLandmarkType.MIDDLE_MCP to HandLandmarkType.MIDDLE_PIP,
            HandLandmarkType.MIDDLE_PIP to HandLandmarkType.MIDDLE_DIP,
            HandLandmarkType.MIDDLE_DIP to HandLandmarkType.MIDDLE_TIP,
            // Ring
            HandLandmarkType.WRIST to HandLandmarkType.RING_MCP,
            HandLandmarkType.RING_MCP to HandLandmarkType.RING_PIP,
            HandLandmarkType.RING_PIP to HandLandmarkType.RING_DIP,
            HandLandmarkType.RING_DIP to HandLandmarkType.RING_TIP,
            // Pinky
            HandLandmarkType.WRIST to HandLandmarkType.PINKY_MCP,
            HandLandmarkType.PINKY_MCP to HandLandmarkType.PINKY_PIP,
            HandLandmarkType.PINKY_PIP to HandLandmarkType.PINKY_DIP,
            HandLandmarkType.PINKY_DIP to HandLandmarkType.PINKY_TIP
        )

        // Draw bone connection lines with neon cyan glow
        for ((startType, endType) in bonePairs) {
            val p1 = getPoint(startType)
            val p2 = getPoint(endType)
            if (p1 != null && p2 != null) {
                drawLine(
                    color = Color(0x5500F0FF),
                    start = p1,
                    end = p2,
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // Draw landmark nodes
        for ((type, pt) in landmarks) {
            val offset = Offset(pt.x * screenWidth, pt.y * screenHeight)
            val isKeyTip = type == HandLandmarkType.INDEX_TIP || type == HandLandmarkType.THUMB_TIP
            val radius = if (isKeyTip) 7.dp.toPx() else 4.dp.toPx()
            val color = when {
                type == HandLandmarkType.INDEX_TIP -> Color(0xFF00F0FF)
                type == HandLandmarkType.THUMB_TIP -> if (isPinching) Color(0xFFFF007F) else Color(0xFFFFB703)
                type == HandLandmarkType.WRIST -> Color(0xFF9D4EDD)
                else -> Color(0xAA00F0FF)
            }

            drawCircle(
                color = color,
                center = offset,
                radius = radius
            )
            drawCircle(
                color = Color.White,
                center = offset,
                radius = radius * 0.35f
            )
        }

        // Draw pinch distance indicator line between index tip and thumb tip
        val indexTip = getPoint(HandLandmarkType.INDEX_TIP)
        val thumbTip = getPoint(HandLandmarkType.THUMB_TIP)
        if (indexTip != null && thumbTip != null) {
            drawLine(
                color = if (isPinching) Color(0xFFFF007F) else Color(0x88FFB703),
                start = indexTip,
                end = thumbTip,
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            )
        }
    }
}

/**
 * Top Spatial HUD Bar displaying Live Tracking Status, Camera Controls & Modes.
 */
@Composable
fun SpatialHUD(
    isBackCamera: Boolean,
    isTorchOn: Boolean,
    isHandDetected: Boolean,
    fps: Float,
    isSimulatedMode: Boolean,
    onToggleCamera: () -> Unit,
    onToggleTorch: () -> Unit,
    onToggleSimulated: () -> Unit,
    onResetPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp),
        color = Color(0xBB0B0F19),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0x3300F0FF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Live Tracking Status Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isHandDetected) Color(0x2206D6A0) else Color(0x22EF476F))
                    .border(
                        1.dp,
                        if (isHandDetected) Color(0xFF06D6A0) else Color(0xFFEF476F),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isHandDetected) Color(0xFF06D6A0) else Color(0xFFEF476F))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isHandDetected) "HAND TRACKED (${fps.toInt()} FPS)" else "SEARCHING HAND...",
                    color = if (isHandDetected) Color(0xFF06D6A0) else Color(0xFFEF476F),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Controls: Lens Switch (Back/Front), Torch, Reset Card, Simulator Mode
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleCamera,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Cameraswitch,
                        contentDescription = "Switch Camera",
                        tint = if (isBackCamera) Color(0xFF00F0FF) else Color(0xFFFFB703),
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (isBackCamera) {
                    IconButton(
                        onClick = onToggleTorch,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isTorchOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = "Toggle Torch",
                            tint = if (isTorchOn) Color(0xFFFFB703) else Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onResetPanel,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset Panel Position",
                        tint = Color(0xFF00F0FF),
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onToggleSimulated,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (isSimulatedMode) Icons.Default.TouchApp else Icons.Default.PanTool,
                        contentDescription = "Simulated / Real Hand Mode",
                        tint = if (isSimulatedMode) Color(0xFFFF007F) else Color(0xAAFFFFFF),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Camera Permission Request Card
 */
@Composable
fun CameraPermissionCard(
    onRequestPermission: () -> Unit,
    onUseSimulatedMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B14))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = Color(0xEE0F172A),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, Color(0xFF00F0FF)),
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0x2200F0FF))
                        .border(1.5.dp, Color(0xFF00F0FF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Camera Required",
                        tint = Color(0xFF00F0FF),
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Camera Access Required",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Spatial Quiz uses real-time computer vision through your camera to track hand gestures (pointing & pinch) to control 3D floating quiz windows.",
                    fontSize = 13.sp,
                    color = Color(0xCCFFFFFF),
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onRequestPermission,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F0FF)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("allow_camera_button")
                ) {
                    Text(
                        text = "Allow Camera Access",
                        color = Color(0xFF070B14),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onUseSimulatedMode,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("simulated_mode_button")
                ) {
                    Text(
                        text = "Use Simulated Touch/Pointer Mode",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
