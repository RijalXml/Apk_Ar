package com.spatialquiz.app

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ui.theme.MyApplicationTheme
import com.spatialquiz.app.camera.CameraController
import com.spatialquiz.app.camera.CameraPreview
import com.spatialquiz.app.handtracking.HandTracker
import com.spatialquiz.app.handtracking.SpatialGestureDetector
import com.spatialquiz.app.quiz.AppScreen
import com.spatialquiz.app.quiz.QuestionRepository
import com.spatialquiz.app.quiz.QuizManager
import com.spatialquiz.app.quiz.ScoreManager
import com.spatialquiz.app.spatial.PanelManager
import com.spatialquiz.app.spatial.SpatialCursorManager
import com.spatialquiz.app.spatial.SpatialCursorView
import com.spatialquiz.app.spatial.SpatialInteractionController
import com.spatialquiz.app.ui.CameraPermissionCard
import com.spatialquiz.app.ui.HomeScreen
import com.spatialquiz.app.ui.QuizScreen
import com.spatialquiz.app.ui.ResultScreen
import com.spatialquiz.app.ui.SpatialHUD
import com.spatialquiz.app.ui.SpatialHandOverlay

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme(darkTheme = true) {
                SpatialQuizApp()
            }
        }
    }
}

@Composable
fun SpatialQuizApp() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Subsystems initialization
    val handTracker = remember { HandTracker() }
    val gestureDetector = remember { SpatialGestureDetector() }
    val panelManager = remember { PanelManager() }
    val cursorManager = remember { SpatialCursorManager() }
    val cameraController = remember { CameraController(context, handTracker) }
    val interactionController = remember {
        SpatialInteractionController(context, panelManager, cursorManager)
    }

    val questionRepository = remember { QuestionRepository() }
    val scoreManager = remember { ScoreManager() }
    val quizManager = remember {
        QuizManager(questionRepository, scoreManager, coroutineScope)
    }

    // Camera permission handling
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var isSimulatedMode by remember { mutableStateOf(!hasCameraPermission) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (isGranted) {
            isSimulatedMode = false
            handTracker.isSimulatedMode = false
        }
    }

    // Configure HandTracker orientation
    LaunchedEffect(isLandscape) {
        handTracker.isLandscapeHorizontal = isLandscape
    }

    // Reactive streams
    val handResult by handTracker.handResult.collectAsState()
    val gestureData by gestureDetector.gestureFlow.collectAsState()
    val cursorState by cursorManager.cursorState.collectAsState()
    val sessionState by quizManager.sessionState.collectAsState()
    val isBackCamera by cameraController.isBackCamera.collectAsState()
    val isTorchOn by cameraController.isTorchOn.collectAsState()

    DisposableEffect(Unit) {
        onDispose {
            cameraController.shutdown()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFF070B14)
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val screenWidthPx = constraints.maxWidth.toFloat()
            val screenHeightPx = constraints.maxHeight.toFloat()

            // Pass real-time hand landmarks to gesture engine
            LaunchedEffect(handResult) {
                gestureDetector.processHand(handResult)
            }

            // Pass detected gestures to spatial interaction controller
            LaunchedEffect(gestureData) {
                interactionController.processInteraction(
                    gesture = gestureData,
                    screenWidth = screenWidthPx,
                    screenHeight = screenHeightPx
                )
            }

            if (!hasCameraPermission && !isSimulatedMode) {
                CameraPermissionCard(
                    onRequestPermission = {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                    onUseSimulatedMode = {
                        isSimulatedMode = true
                        handTracker.isSimulatedMode = true
                        handTracker.updateSimulatedHand(0.5f, 0.5f, false)
                    }
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        // Touch fallback & Simulated spatial pointer gesture detection
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    if (isSimulatedMode) {
                                        val nx = offset.x / screenWidthPx
                                        val ny = offset.y / screenHeightPx
                                        handTracker.updateSimulatedHand(nx, ny, false)
                                    }
                                },
                                onDrag = { change, _ ->
                                    if (isSimulatedMode) {
                                        val nx = change.position.x / screenWidthPx
                                        val ny = change.position.y / screenHeightPx
                                        handTracker.updateSimulatedHand(nx, ny, false)
                                    }
                                }
                            )
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = { offset ->
                                    if (isSimulatedMode) {
                                        val nx = offset.x / screenWidthPx
                                        val ny = offset.y / screenHeightPx
                                        handTracker.updateSimulatedHand(nx, ny, true)
                                        tryAwaitRelease()
                                        handTracker.updateSimulatedHand(nx, ny, false)
                                    }
                                }
                            )
                        }
                ) {
                    // 1. Live Camera Feed (or simulated cosmic dark backdrop)
                    if (hasCameraPermission && !isSimulatedMode) {
                        CameraPreview(
                            cameraController = cameraController,
                            modifier = Modifier.fillMaxSize(),
                            showGridOverlay = true
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF070B14))
                        )
                    }

                    // 2. Real-time Hand Skeleton Overlay
                    SpatialHandOverlay(
                        handResult = handResult,
                        screenWidth = screenWidthPx,
                        screenHeight = screenHeightPx,
                        isPinching = gestureData.isPinching,
                        modifier = Modifier.fillMaxSize()
                    )

                    // 3. Main Floating Spatial Window Content
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 70.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = sessionState.screen,
                            transitionSpec = {
                                fadeIn(animationSpec = androidx.compose.animation.core.tween(220)) togetherWith
                                        fadeOut(animationSpec = androidx.compose.animation.core.tween(180))
                            },
                            label = "spatial_screen_switch"
                        ) { screen ->
                            when (screen) {
                                AppScreen.HOME -> HomeScreen(
                                    quizManager = quizManager,
                                    panelManager = panelManager,
                                    interactionController = interactionController,
                                    screenWidth = screenWidthPx,
                                    screenHeight = screenHeightPx
                                )

                                AppScreen.PLAYING -> QuizScreen(
                                    quizManager = quizManager,
                                    panelManager = panelManager,
                                    interactionController = interactionController,
                                    screenWidth = screenWidthPx,
                                    screenHeight = screenHeightPx
                                )

                                AppScreen.RESULT -> ResultScreen(
                                    quizManager = quizManager,
                                    panelManager = panelManager,
                                    interactionController = interactionController
                                )
                            }
                        }
                    }

                    // 4. Virtual Index Pointer / Spatial Cursor
                    SpatialCursorView(
                        cursorState = cursorState,
                        screenWidth = screenWidthPx,
                        screenHeight = screenHeightPx,
                        modifier = Modifier.fillMaxSize()
                    )

                    // 5. Top Spatial HUD
                    SpatialHUD(
                        isBackCamera = isBackCamera,
                        isTorchOn = isTorchOn,
                        isHandDetected = handResult.isDetected,
                        fps = handResult.fps,
                        isSimulatedMode = isSimulatedMode,
                        onToggleCamera = { cameraController.toggleCameraLens() },
                        onToggleTorch = { cameraController.toggleTorch() },
                        onToggleSimulated = {
                            val newMode = !isSimulatedMode
                            isSimulatedMode = newMode
                            handTracker.isSimulatedMode = newMode
                            if (newMode) {
                                handTracker.updateSimulatedHand(0.5f, 0.5f, false)
                            }
                        },
                        onResetPanel = { panelManager.resetToCenter() },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .systemBarsPadding()
                    )
                }
            }
        }
    }
}
