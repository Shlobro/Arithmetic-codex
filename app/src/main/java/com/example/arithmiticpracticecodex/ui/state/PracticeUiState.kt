package com.example.arithmiticpracticecodex.ui.state

import com.example.arithmiticpracticecodex.model.PracticeQuestion
import com.example.arithmiticpracticecodex.model.PracticeSettings
import com.example.arithmiticpracticecodex.model.PracticeSummary
import com.example.arithmiticpracticecodex.model.QuestionResult
import com.example.arithmiticpracticecodex.model.SessionStatus

data class PracticeUiState(
    val status: SessionStatus = SessionStatus.NOT_STARTED,
    val settings: PracticeSettings? = null,
    val currentQuestion: PracticeQuestion? = null,
    val questionIndex: Int = 0,
    val questionGoal: Int = 0,
    val answeredQuestions: List<QuestionResult> = emptyList(),
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val combo: Int = 0,
    val points: Int = 0,
    val livesRemaining: Int = 3,
    val timeRemainingSeconds: Int? = null,
    val totalElapsedMillis: Long = 0L,
    val lastAnswerCorrect: Boolean? = null,
    val celebrationActive: Boolean = false,
    val sessionSummary: PracticeSummary? = null
)
