package com.spatialquiz.app.quiz

class ScoreManager {

    var currentScore: Int = 0
        private set

    var currentStreak: Int = 0
        private set

    var maxStreak: Int = 0
        private set

    var correctCount: Int = 0
        private set

    private var quizStartTime: Long = 0L

    fun startSession() {
        currentScore = 0
        currentStreak = 0
        maxStreak = 0
        correctCount = 0
        quizStartTime = System.currentTimeMillis()
    }

    fun recordAnswer(isCorrect: Boolean, timeTakenSec: Float): Int {
        if (isCorrect) {
            correctCount++
            currentStreak++
            if (currentStreak > maxStreak) {
                maxStreak = currentStreak
            }

            val basePoints = 100
            val speedBonus = ((15f - timeTakenSec).coerceAtLeast(0f) * 4f).toInt()
            val multiplier = when {
                currentStreak >= 4 -> 2.0f
                currentStreak == 3 -> 1.5f
                currentStreak == 2 -> 1.2f
                else -> 1.0f
            }

            val earned = ((basePoints + speedBonus) * multiplier).toInt()
            currentScore += earned
            return earned
        } else {
            currentStreak = 0
            return 0
        }
    }

    fun generateSummary(totalQuestions: Int, userAnswers: List<UserAnswer>): QuizSummary {
        val accuracy = if (totalQuestions > 0) (correctCount.toFloat() / totalQuestions) * 100f else 0f
        val timeSpent = (System.currentTimeMillis() - quizStartTime) / 1000L

        val rank = when {
            accuracy >= 90f -> "🌌 Spatial Computing Maestro"
            accuracy >= 75f -> "🥽 Visionary Spatialist"
            accuracy >= 60f -> "⚡ Holographic Explorer"
            else -> "🌱 Spatial Apprentice"
        }

        return QuizSummary(
            totalQuestions = totalQuestions,
            correctAnswers = correctCount,
            score = currentScore,
            maxStreak = maxStreak,
            accuracyPercent = accuracy,
            rankTitle = rank,
            timeSpentSeconds = timeSpent,
            answersReview = userAnswers
        )
    }
}
