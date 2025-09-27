package com.example.arithmiticpracticecodex.domain

import com.example.arithmiticpracticecodex.model.DifficultyLevel
import com.example.arithmiticpracticecodex.model.Operation
import com.example.arithmiticpracticecodex.model.PracticeQuestion
import com.example.arithmiticpracticecodex.model.PracticeSummary
import com.example.arithmiticpracticecodex.model.QuestionResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionInsightsTest {

    @Test
    fun buildFocusPoints_prioritizesIncorrectAnswers() {
        val results = listOf(
            createResult(
                id = 1L,
                expression = "3 + 5",
                correctAnswer = 8,
                userAnswer = "12",
                isCorrect = false,
                millis = 6_500L,
                hint = "Add the numbers"
            ),
            createResult(
                id = 2L,
                expression = "9 - 4",
                correctAnswer = 5,
                userAnswer = "5",
                isCorrect = true,
                millis = 3_000L
            ),
            createResult(
                id = 3L,
                expression = "7 x 2",
                correctAnswer = 14,
                userAnswer = "",
                isCorrect = false,
                millis = 2_000L,
                hint = "Think in pairs"
            )
        )

        val focusPoints = SessionInsights.buildFocusPoints(results)

        assertEquals(2, focusPoints.size)
        assertTrue(focusPoints.all { it.reason == PracticeSummary.FocusReason.INCORRECT })
        assertEquals("3 + 5", focusPoints[0].expression)
        assertEquals("Skipped", focusPoints[1].givenAnswer)
    }

    @Test
    fun buildFocusPoints_fallsBackToSlowAnswers() {
        val results = listOf(
            createResult(
                id = 10L,
                expression = "4 + 4",
                correctAnswer = 8,
                userAnswer = "8",
                isCorrect = true,
                millis = 12_000L
            ),
            createResult(
                id = 11L,
                expression = "12 - 5",
                correctAnswer = 7,
                userAnswer = "7",
                isCorrect = true,
                millis = 9_500L
            ),
            createResult(
                id = 12L,
                expression = "6 x 3",
                correctAnswer = 18,
                userAnswer = "18",
                isCorrect = true,
                millis = 3_500L
            )
        )

        val focusPoints = SessionInsights.buildFocusPoints(results, maxItems = 2, slowThresholdMillis = 5_000L)

        assertEquals(2, focusPoints.size)
        assertTrue(focusPoints.all { it.reason == PracticeSummary.FocusReason.SLOW })
        assertEquals("4 + 4", focusPoints[0].expression)
        assertEquals("8", focusPoints[0].correctAnswer)
    }

    private fun createResult(
        id: Long,
        expression: String,
        correctAnswer: Int,
        userAnswer: String,
        isCorrect: Boolean,
        millis: Long,
        hint: String? = null
    ): QuestionResult {
        val question = PracticeQuestion(
            id = id,
            prompt = "Solve",
            displayExpression = expression,
            correctAnswer = correctAnswer,
            operations = listOf(Operation.ADDITION),
            operands = listOf(0, 0),
            hint = hint,
            difficultyLevel = DifficultyLevel.FOUNDATION
        )
        return QuestionResult(
            question = question,
            userAnswer = userAnswer,
            isCorrect = isCorrect,
            timeSpentMillis = millis,
            pointsAwarded = 0
        )
    }
}
