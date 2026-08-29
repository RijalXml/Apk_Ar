package com.spatialquiz.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spatialquiz.app.quiz.QuizCategory
import com.spatialquiz.app.quiz.QuizManager
import com.spatialquiz.app.spatial.InteractiveTarget
import com.spatialquiz.app.spatial.PanelDockPosition
import com.spatialquiz.app.spatial.PanelManager
import com.spatialquiz.app.spatial.SpatialInteractionController

@Composable
fun HomeScreen(
    quizManager: QuizManager,
    panelManager: PanelManager,
    interactionController: SpatialInteractionController,
    screenWidth: Float,
    screenHeight: Float,
    modifier: Modifier = Modifier
) {
    val panelState by panelManager.panelState.collectAsState()
    val sessionState by quizManager.sessionState.collectAsState()

    GlassPanel(
        panelState = panelState,
        interactionController = interactionController,
        modifier = modifier.widthIn(max = 540.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Drag Handle
            SpatialDragHandle(
                id = "home_drag_handle",
                interactionController = interactionController,
                isGrabbed = panelState.isGrabbed,
                title = "SPATIAL QUIZ • MAIN HUB"
            )

            Spacer(modifier = Modifier.height(14.dp))

            // App Title & Tagline
            Text(
                text = "SPATIAL QUIZ",
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Control floating cards with your camera & hand gestures",
                fontSize = 12.sp,
                color = Color(0xBB00F0FF),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
            )

            // Category Selection Matrix
            Text(
                text = "CHOOSE MISSION TOPIC",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xAAFFFFFF),
                letterSpacing = 1.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, bottom = 8.dp)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val categories = QuizCategory.values()
                for (cat in categories) {
                    val isSelected = sessionState.selectedCategory == cat
                    val targetId = "cat_btn_${cat.name}"

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { coords ->
                                interactionController.registerTarget(
                                    InteractiveTarget(
                                        id = targetId,
                                        bounds = coords.boundsInRoot(),
                                        isDragHandle = false,
                                        onClick = { quizManager.selectCategory(cat) }
                                    )
                                )
                            }
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) Color(cat.colorHex).copy(alpha = 0.25f)
                                else Color(0x11FFFFFF)
                            )
                            .border(
                                1.dp,
                                if (isSelected) Color(cat.colorHex) else Color(0x22FFFFFF),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { quizManager.selectCategory(cat) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = cat.icon, fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = cat.title,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else Color(0xDDFFFFFF)
                                )
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(cat.colorHex))
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Gesture Tutorial Info Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x1800F0FF))
                    .border(1.dp, Color(0x3300F0FF), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "☝", fontSize = 18.sp)
                        Text(text = "Point", fontSize = 10.sp, color = Color(0xCC00F0FF), fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🤏", fontSize = 18.sp)
                        Text(text = "Pinch to Select/Drag", fontSize = 10.sp, color = Color(0xCCFFB703), fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "⏳", fontSize = 18.sp)
                        Text(text = "Hold 1s to Click", fontSize = 10.sp, color = Color(0xCC06D6A0), fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action: Start Quiz
            SpatialButton(
                id = "start_quiz_btn",
                text = "LAUNCH SPATIAL QUIZ 🚀",
                onClick = { quizManager.startQuiz(count = 6) },
                interactionController = interactionController,
                modifier = Modifier.fillMaxWidth(),
                isHighlighted = true,
                accentColor = Color(0xFF00F0FF)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Docking Preset Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = "Dock: [ Left ]",
                    fontSize = 11.sp,
                    color = Color(0x88FFFFFF),
                    modifier = Modifier
                        .clickable { panelManager.dockTo(PanelDockPosition.LEFT, screenWidth, screenHeight) }
                        .padding(4.dp)
                )
                Text(
                    text = "[ Center ]",
                    fontSize = 11.sp,
                    color = Color(0x88FFFFFF),
                    modifier = Modifier
                        .clickable { panelManager.resetToCenter() }
                        .padding(4.dp)
                )
                Text(
                    text = "[ Right ]",
                    fontSize = 11.sp,
                    color = Color(0x88FFFFFF),
                    modifier = Modifier
                        .clickable { panelManager.dockTo(PanelDockPosition.RIGHT, screenWidth, screenHeight) }
                        .padding(4.dp)
                )
            }
        }
    }
}
