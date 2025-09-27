package com.example.arithmiticpracticecodex.domain

import com.example.arithmiticpracticecodex.model.PracticeSummary
import com.example.arithmiticpracticecodex.model.QuestionResult

private const val DEFAULT_MAX_FOCUS_POINTS = 3
private const val DEFAULT_SLOW_THRESHOLD_MILLIS = 8_000L

object SessionInsights {
    fun buildFocusPoints(
        results: List<QuestionResult>,
        maxItems: Int = DEFAULT_MAX_FOCUS_POINTS,
        slowThresholdMillis: Long = DEFAULT_SLOW_THRESHOLD_MILLIS
    ): List<PracticeSummary.FocusPoint> {
        if (results.isEmpty() || maxItems <= 0) return emptyList()

        val focusPoints = mutableListOf<PracticeSummary.FocusPoint>()
        val seenQuestionIds = mutableSetOf<Long>()

        fun append(result: QuestionResult, reason: PracticeSummary.FocusReason) {
            if (seenQuestionIds.add(result.question.id) && focusPoints.size < maxItems) {
                focusPoints += result.toFocusPoint(reason)
            }
        }

        results
            .filter { !it.isCorrect }
            .sortedByDescending { it.timeSpentMillis }
            .forEach { result -> append(result, PracticeSummary.FocusReason.INCORRECT) }

        if (focusPoints.size < maxItems) {
            results
                .filter { it.isCorrect && it.timeSpentMillis >= slowThresholdMillis }
                .sortedByDescending { it.timeSpentMillis }
                .forEach { result -> append(result, PracticeSummary.FocusReason.SLOW) }
        }

        return focusPoints
    }

    private fun QuestionResult.toFocusPoint(reason: PracticeSummary.FocusReason): PracticeSummary.FocusPoint {
        val givenAnswerText = if (userAnswer.isBlank()) "Skipped" else userAnswer.trim()
        return PracticeSummary.FocusPoint(
            expression = question.displayExpression,
            correctAnswer = question.correctAnswer.toString(),
            givenAnswer = givenAnswerText,
            hint = question.hint,
            reason = reason,
            timeSpentMillis = timeSpentMillis
        )
    }
}
