package com.example.arithmiticpracticecodex.model

data class PracticeSettings(
    val mode: GameMode,
    val difficulty: DifficultyLevel,
    val questionTarget: Int,
    val timeLimitSeconds: Int?,
    val perQuestionTimeLimitSeconds: Int? = null,
    val operations: Set<Operation>,
    val allowNegativeIntermediate: Boolean,
    val includeMultiplicationAndDivision: Boolean,
    val includeWordPuzzles: Boolean,
    val lives: Int,
    val enableComboTimer: Boolean,
    val allowCustomNumberRange: Boolean,
    val customRange: IntRange? = null
) {
    val effectiveRange: IntRange
        get() = customRange ?: difficulty.operandRange
}
