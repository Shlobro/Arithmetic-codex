package com.example.arithmiticpracticecodex.model

enum class DifficultyLevel(
    val displayName: String,
    val operandRange: IntRange,
    val allowNegativeResults: Boolean,
    val description: String,
    val baseTimePerQuestionSeconds: Int,
    val scoreMultiplier: Float
) {
    FOUNDATION(
        displayName = "Foundation",
        operandRange = 0..12,
        allowNegativeResults = false,
        description = "Perfect for warming up with core addition and subtraction facts.",
        baseTimePerQuestionSeconds = 20,
        scoreMultiplier = 1.0f
    ),
    CHALLENGE(
        displayName = "Challenge",
        operandRange = -20..50,
        allowNegativeResults = true,
        description = "Mix of all four operations with two-digit numbers and divisibility twists.",
        baseTimePerQuestionSeconds = 16,
        scoreMultiplier = 1.35f
    ),
    MASTERY(
        displayName = "Mastery",
        operandRange = -60..120,
        allowNegativeResults = true,
        description = "Multi-step arithmetic, larger numbers, and speedy mental math expectations.",
        baseTimePerQuestionSeconds = 12,
        scoreMultiplier = 1.75f
    );
}
