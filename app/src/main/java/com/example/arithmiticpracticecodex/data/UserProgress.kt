package com.example.arithmiticpracticecodex.data

data class UserProgress(
    val xp: Int = 0,
    val totalPoints: Int = 0,
    val totalQuestionsAnswered: Int = 0,
    val totalCorrectAnswers: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val gamesPlayed: Int = 0,
    val lastActiveEpochDay: Long = 0L,
    val bestScoreByMode: Map<String, Int> = emptyMap(),
    val totalTimedSeconds: Int = 0,
    val globalScore: Int = 0
) {
    val accuracy: Float
        get() = if (totalQuestionsAnswered == 0) 1f else totalCorrectAnswers.toFloat() / totalQuestionsAnswered

    val level: Int
        get() = (xp / XP_PER_LEVEL) + 1

    val xpIntoLevel: Int
        get() = xp % XP_PER_LEVEL

    fun bestScoreForMode(modeId: String): Int = bestScoreByMode[modeId] ?: 0

    companion object {
        const val XP_PER_LEVEL: Int = 750
    }
}
