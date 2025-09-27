package com.example.arithmiticpracticecodex.model

data class PracticeQuestion(
    val id: Long,
    val prompt: String,
    val displayExpression: String,
    val correctAnswer: Int,
    val operations: List<Operation>,
    val operands: List<Int>,
    val missingOperandIndex: Int? = null,
    val multiStepBreakdown: List<String> = emptyList(),
    val hint: String? = null,
    val timeLimitSeconds: Int? = null,
    val difficultyLevel: DifficultyLevel
) {
    fun isCorrect(answerText: String): Boolean {
        val cleaned = answerText.trim()
        val numeric = cleaned.toIntOrNull() ?: return false
        return numeric == correctAnswer
    }
}

data class QuestionResult(
    val question: PracticeQuestion,
    val userAnswer: String,
    val isCorrect: Boolean,
    val timeSpentMillis: Long,
    val pointsAwarded: Int
)

enum class SessionStatus {
    NOT_STARTED,
    IN_PROGRESS,
    COMPLETED,
    ABANDONED
}

data class PracticeSummary(
    val settings: PracticeSettings,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val streakRecord: Int,
    val pointsEarned: Int,
    val accuracy: Float,
    val fastestAnswerMillis: Long?,
    val averageAnswerMillis: Long?,
    val endedBy: EndReason,
    val comboMax: Int,
    val globalScoreDelta: Int = 0,
    val focusPoints: List<FocusPoint> = emptyList()
) {
    enum class EndReason {
        COMPLETED_ALL,
        TIMER_ELAPSED,
        OUT_OF_LIVES,
        MANUAL_EXIT
    }

    data class FocusPoint(
        val expression: String,
        val correctAnswer: String,
        val givenAnswer: String,
        val hint: String?,
        val reason: FocusReason,
        val timeSpentMillis: Long
    )

    enum class FocusReason {
        INCORRECT,
        SLOW
    }
}
