package com.spatialquiz.app.quiz

enum class QuizCategory(val title: String, val icon: String, val colorHex: Long) {
    SPATIAL_COMPUTING("Spatial Computing", "🥽", 0xFF00F0FF),
    AI_AND_TECH("AI & Innovation", "🤖", 0xFF9D4EDD),
    SCIENCE_AND_SPACE("Cosmos & Science", "🚀", 0xFFFF007F),
    LOGIC_AND_MATH("Logic & Brain", "⚡", 0xFFFFB703),
    GENERAL_KNOWLEDGE("World Wonders", "🌍", 0xFF06D6A0)
}

enum class Difficulty {
    EASY,
    MEDIUM,
    HARD
}

data class Question(
    val id: Int,
    val category: QuizCategory,
    val questionText: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val difficulty: Difficulty = Difficulty.MEDIUM
)

data class UserAnswer(
    val questionId: Int,
    val selectedIndex: Int,
    val isCorrect: Boolean,
    val timeTakenSeconds: Float
)

data class QuizSummary(
    val totalQuestions: Int,
    val correctAnswers: Int,
    val score: Int,
    val maxStreak: Int,
    val accuracyPercent: Float,
    val rankTitle: String,
    val timeSpentSeconds: Long,
    val answersReview: List<UserAnswer>
)
