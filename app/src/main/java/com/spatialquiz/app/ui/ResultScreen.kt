package com.spatialquiz.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spatialquiz.app.quiz.QuizManager
import com.spatialquiz.app.spatial.PanelManager
import com.spatialquiz.app.spatial.SpatialInteractionController

@Composable
fun ResultScreen(
    quizManager: QuizManager,
    panelManager: PanelManager,
    interactionController: SpatialInteractionController,
    modifier: Modifier = Modifier
) {
    val panelState by panelManager.panelState.collectAsState()
    val sessionState by quizManager.sessionState.collectAsState()
    val summary = sessionState.quizSummary ?: return

    GlassPanel(
        panelState = panelState,
        interactionController = interactionController,
        modifier = modifier.widthIn(max = 520.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SpatialDragHandle(
                id = "result_drag_handle",
                interactionController = interactionController,
                isGrabbed = panelState.isGrabbed,
                title = "SPATIAL QUIZ • MISSION SUMMARY"
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Holographic Rank Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x339D4EDD))
                    .border(1.2.dp, Color(0xFF9D4EDD), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = summary.rankTitle,
                    color = Color(0xFF00F0FF),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Big Animated Score Circle
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(Color(0x2200F0FF))
                    .border(2.dp, Color(0xFF00F0FF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${summary.score}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = "TOTAL SCORE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xAA00F0FF),
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stats Matrix
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCard(
                    title = "ACCURACY",
                    value = "${summary.accuracyPercent.toInt()}%",
                    accentColor = if (summary.accuracyPercent >= 70) Color(0xFF06D6A0) else Color(0xFFFFB703)
                )
                StatCard(
                    title = "CORRECT",
                    value = "${summary.correctAnswers}/${summary.totalQuestions}",
                    accentColor = Color(0xFF00F0FF)
                )
                StatCard(
                    title = "BEST STREAK",
                    value = "${summary.maxStreak} 🔥",
                    accentColor = Color(0xFFFFB703)
                )
                StatCard(
                    title = "TIME",
                    value = "${summary.timeSpentSeconds}s",
                    accentColor = Color(0xFF9D4EDD)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons
            SpatialButton(
                id = "play_again_btn",
                text = "PLAY AGAIN 🚀",
                onClick = { quizManager.startQuiz(count = 6) },
                interactionController = interactionController,
                isHighlighted = true,
                accentColor = Color(0xFF00F0FF),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            SpatialButton(
                id = "home_btn",
                text = "BACK TO MAIN HUB 🏠",
                onClick = { quizManager.returnToHome() },
                interactionController = interactionController,
                accentColor = Color(0xAAFFFFFF),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    accentColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0x11FFFFFF))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = accentColor
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0x88FFFFFF)
        )
    }
}
