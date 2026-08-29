package com.spatialquiz.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spatialquiz.app.quiz.AnswerState
import com.spatialquiz.app.quiz.QuizManager
import com.spatialquiz.app.spatial.InteractiveTarget
import com.spatialquiz.app.spatial.PanelManager
import com.spatialquiz.app.spatial.SpatialInteractionController

@Composable
fun QuizScreen(
    quizManager: QuizManager,
    panelManager: PanelManager,
    interactionController: SpatialInteractionController,
    screenWidth: Float,
    screenHeight: Float,
    modifier: Modifier = Modifier
) {
    val panelState by panelManager.panelState.collectAsState()
    val sessionState by quizManager.sessionState.collectAsState()
    val question = sessionState.currentQuestion ?: return

    GlassPanel(
        panelState = panelState,
        interactionController = interactionController,
        modifier = modifier.widthIn(max = 560.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Drag Handle for moving Question Card
            SpatialDragHandle(
                id = "quiz_drag_handle",
                interactionController = interactionController,
                isGrabbed = panelState.isGrabbed,
                title = "SOAL ${sessionState.currentIndex + 1} / ${sessionState.questions.size}"
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Header Row: Category Badge, Score & Streak
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Chip
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(question.category.colorHex).copy(alpha = 0.2f))
                        .border(1.dp, Color(question.category.colorHex).copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = question.category.icon, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = question.category.title,
                        color = Color(question.category.colorHex),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Score & Streak Counter
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (sessionState.streak > 1) {
                        Text(
                            text = "🔥 ${sessionState.streak}x",
                            color = Color(0xFFFFB703),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                    Text(
                        text = "Score: ${sessionState.score}",
                        color = Color(0xFF00F0FF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Time Gauge Bar
            LinearProgressIndicator(
                progress = { (sessionState.timeRemainingSeconds.toFloat() / 20f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
                color = when {
                    sessionState.timeRemainingSeconds <= 5 -> Color(0xFFEF476F)
                    sessionState.timeRemainingSeconds <= 10 -> Color(0xFFFFB703)
                    else -> Color(0xFF00F0FF)
                },
                trackColor = Color(0x33FFFFFF)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Question Prompt Box
            Text(
                text = question.questionText,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                lineHeight = 22.sp,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Multiple Choice Options List
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                question.options.forEachIndexed { index, optionText ->
                    val optionLetter = ('A' + index).toString()
                    val targetId = "option_choice_$index"

                    var isHovered by remember { mutableStateOf(false) }

                    LaunchedEffect(interactionController.hoveredTargetId) {
                        interactionController.hoveredTargetId.collect { hoveredId ->
                            isHovered = (hoveredId == targetId)
                        }
                    }

                    val isSelected = sessionState.selectedOptionIndex == index
                    val isRevealed = sessionState.answerState != AnswerState.UNANSWERED
                    val isCorrectChoice = index == question.correctIndex

                    val (bgColor, borderColor, textColor) = when {
                        isRevealed && isCorrectChoice -> Triple(
                            Color(0x4406D6A0),
                            Color(0xFF06D6A0),
                            Color(0xFF06D6A0)
                        )
                        isRevealed && isSelected && !isCorrectChoice -> Triple(
                            Color(0x44EF476F),
                            Color(0xFFEF476F),
                            Color(0xFFEF476F)
                        )
                        isHovered -> Triple(
                            Color(0x3300F0FF),
                            Color(0xFF00F0FF),
                            Color.White
                        )
                        isSelected -> Triple(
                            Color(0x3300F0FF),
                            Color(0xFF00F0FF),
                            Color.White
                        )
                        else -> Triple(
                            Color(0x14FFFFFF),
                            Color(0x28FFFFFF),
                            Color(0xEEFFFFFF)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { coords ->
                                interactionController.registerTarget(
                                    InteractiveTarget(
                                        id = targetId,
                                        bounds = coords.boundsInRoot(),
                                        isDragHandle = false,
                                        onClick = {
                                            if (sessionState.answerState == AnswerState.UNANSWERED) {
                                                quizManager.selectOption(index)
                                            }
                                        }
                                    )
                                )
                            }
                            .clip(RoundedCornerShape(12.dp))
                            .background(bgColor)
                            .border(1.2.dp, borderColor, RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    if (sessionState.answerState == AnswerState.UNANSWERED) {
                                        quizManager.selectOption(index)
                                    }
                                }
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag(targetId)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Option Letter Badge
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (isHovered || isSelected) Color(0x3300F0FF) else Color(0x22FFFFFF))
                                    .border(1.dp, borderColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = optionLetter,
                                    color = textColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = optionText,
                                color = textColor,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected || isHovered) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )

                            if (isRevealed) {
                                if (isCorrectChoice) {
                                    Text(text = "✓", color = Color(0xFF06D6A0), fontWeight = FontWeight.Black, fontSize = 16.sp)
                                } else if (isSelected) {
                                    Text(text = "✗", color = Color(0xFFEF476F), fontWeight = FontWeight.Black, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Explanation Reveal Card
            AnimatedVisibility(
                visible = sessionState.answerState != AnswerState.UNANSWERED,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(200))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x22090E1A))
                        .border(1.dp, Color(0x3300F0FF), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = if (sessionState.answerState == AnswerState.CORRECT) "✨ Benar! (+${sessionState.earnedPointsLastQuestion} pts)" else "⚠️ Kurang Tepat",
                        color = if (sessionState.answerState == AnswerState.CORRECT) Color(0xFF06D6A0) else Color(0xFFEF476F),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = question.explanation,
                        fontSize = 12.sp,
                        color = Color(0xCCFFFFFF),
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Navigation Controls: Prev & Next
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (sessionState.currentIndex > 0) {
                    SpatialButton(
                        id = "prev_question_btn",
                        text = "◀ PREV",
                        onClick = { quizManager.previousQuestion() },
                        interactionController = interactionController,
                        accentColor = Color(0xAAFFFFFF),
                        modifier = Modifier.weight(0.45f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }

                SpatialButton(
                    id = "next_question_btn",
                    text = if (sessionState.currentIndex + 1 < sessionState.questions.size) "NEXT QUESTION ➔" else "VIEW RESULT 🏆",
                    onClick = { quizManager.nextQuestion() },
                    interactionController = interactionController,
                    isHighlighted = true,
                    accentColor = Color(0xFF00F0FF),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
