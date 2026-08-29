package com.spatialquiz.app.quiz

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AppScreen {
    HOME,
    PLAYING,
    RESULT
}

enum class AnswerState {
    UNANSWERED,
    CORRECT,
    WRONG
}

data class QuizSessionState(
    val screen: AppScreen = AppScreen.HOME,
    val selectedCategory: QuizCategory? = null,
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val answerState: AnswerState = AnswerState.UNANSWERED,
    val earnedPointsLastQuestion: Int = 0,
    val timeRemainingSeconds: Int = 20,
    val isTimerActive: Boolean = false,
    val score: Int = 0,
    val streak: Int = 0,
    val userAnswers: List<UserAnswer> = emptyList(),
    val quizSummary: QuizSummary? = null
) {
    val currentQuestion: Question?
        get() = if (currentIndex in questions.indices) questions[currentIndex] else null

    val progress: Float
        get() = if (questions.isNotEmpty()) (currentIndex + 1).toFloat() / questions.size else 0f
}

class QuizManager(
    private val repository: QuestionRepository,
    private val scoreManager: ScoreManager,
    private val scope: CoroutineScope
) {
    private val _sessionState = MutableStateFlow(QuizSessionState())
    val sessionState: StateFlow<QuizSessionState> = _sessionState.asStateFlow()

    private var timerJob: Job? = null
    private var questionStartTime: Long = 0L

    fun selectCategory(category: QuizCategory?) {
        _sessionState.value = _sessionState.value.copy(selectedCategory = category)
    }

    fun startQuiz(count: Int = 6) {
        val selected = _sessionState.value.selectedCategory
        val loaded = repository.getQuestions(category = selected, count = count)
        scoreManager.startSession()

        _sessionState.value = QuizSessionState(
            screen = AppScreen.PLAYING,
            selectedCategory = selected,
            questions = loaded,
            currentIndex = 0,
            selectedOptionIndex = null,
            answerState = AnswerState.UNANSWERED,
            timeRemainingSeconds = 20,
            score = 0,
            streak = 0,
            userAnswers = emptyList(),
            quizSummary = null
        )

        startTimer()
    }

    fun selectOption(index: Int) {
        val state = _sessionState.value
        if (state.screen != AppScreen.PLAYING || state.answerState != AnswerState.UNANSWERED) return

        val question = state.currentQuestion ?: return
        val isCorrect = index == question.correctIndex
        val elapsedSec = ((System.currentTimeMillis() - questionStartTime) / 1000f).coerceAtLeast(0.5f)

        stopTimer()

        val earned = scoreManager.recordAnswer(isCorrect, elapsedSec)
        val newAnswer = UserAnswer(
            questionId = question.id,
            selectedIndex = index,
            isCorrect = isCorrect,
            timeTakenSeconds = elapsedSec
        )

        val updatedAnswers = state.userAnswers + newAnswer

        _sessionState.value = state.copy(
            selectedOptionIndex = index,
            answerState = if (isCorrect) AnswerState.CORRECT else AnswerState.WRONG,
            earnedPointsLastQuestion = earned,
            score = scoreManager.currentScore,
            streak = scoreManager.currentStreak,
            userAnswers = updatedAnswers
        )
    }

    fun nextQuestion() {
        val state = _sessionState.value
        if (state.currentIndex + 1 < state.questions.size) {
            _sessionState.value = state.copy(
                currentIndex = state.currentIndex + 1,
                selectedOptionIndex = null,
                answerState = AnswerState.UNANSWERED,
                earnedPointsLastQuestion = 0,
                timeRemainingSeconds = 20
            )
            startTimer()
        } else {
            finishQuiz()
        }
    }

    fun previousQuestion() {
        val state = _sessionState.value
        if (state.currentIndex > 0) {
            _sessionState.value = state.copy(
                currentIndex = state.currentIndex - 1,
                selectedOptionIndex = null,
                answerState = AnswerState.UNANSWERED,
                timeRemainingSeconds = 20
            )
            startTimer()
        }
    }

    private fun finishQuiz() {
        stopTimer()
        val summary = scoreManager.generateSummary(
            totalQuestions = _sessionState.value.questions.size,
            userAnswers = _sessionState.value.userAnswers
        )
        _sessionState.value = _sessionState.value.copy(
            screen = AppScreen.RESULT,
            quizSummary = summary
        )
    }

    fun returnToHome() {
        stopTimer()
        _sessionState.value = QuizSessionState(screen = AppScreen.HOME)
    }

    private fun startTimer() {
        stopTimer()
        questionStartTime = System.currentTimeMillis()
        _sessionState.value = _sessionState.value.copy(
            timeRemainingSeconds = 20,
            isTimerActive = true
        )

        timerJob = scope.launch {
            for (sec in 20 downTo 0) {
                _sessionState.value = _sessionState.value.copy(timeRemainingSeconds = sec)
                if (sec == 0) {
                    // Time's up: treat as wrong if unanswered
                    if (_sessionState.value.answerState == AnswerState.UNANSWERED) {
                        selectOption(-1)
                    }
                    break
                }
                delay(1000L)
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }
}
