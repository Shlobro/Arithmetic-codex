package com.example.arithmiticpracticecodex.ui.state

import com.example.arithmiticpracticecodex.data.UserProgress
import com.example.arithmiticpracticecodex.model.DifficultyLevel
import com.example.arithmiticpracticecodex.model.GameMode

data class RewardTier(
    val label: String,
    val thresholdPoints: Int,
    val unlocked: Boolean
)

data class HomeUiState(
    val progress: UserProgress = UserProgress(),
    val featuredMode: GameMode = GameMode.Classic,
    val recommendedDifficulty: DifficultyLevel = DifficultyLevel.FOUNDATION,
    val streakMessage: String = "",
    val weeklyGoal: Int = 3000,
    val weeklyProgress: Int = 0,
    val rewardTiers: List<RewardTier> = emptyList(),
    val globalScore: Int = 0,
    val isLoading: Boolean = true,
    val preferredOperations: Set<String> = emptySet()
)

