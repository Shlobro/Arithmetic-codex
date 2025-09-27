package com.example.arithmiticpracticecodex.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.arithmiticpracticecodex.ui.theme.ClassicModeColor
import com.example.arithmiticpracticecodex.ui.theme.LightningModeColor
import com.example.arithmiticpracticecodex.ui.theme.MissingModeColor
import com.example.arithmiticpracticecodex.ui.theme.SurvivalModeColor
import com.example.arithmiticpracticecodex.ui.theme.TimedModeColor

sealed class GameMode(
    val id: String,
    val title: String,
    val tagline: String,
    val description: String,
    val primaryColor: Color,
    val icon: ImageVector,
    val supportsTimeLimit: Boolean,
    val supportsQuestionTarget: Boolean,
    val defaultQuestionGoal: Int,
    val defaultTimeLimit: Int?
) {
    data object Classic : GameMode(
        id = "classic",
        title = "Classic Drills",
        tagline = "Build unstoppable fundamentals",
        description = "Sharpen your core skills with adaptive question sets that respond to your streaks.",
        primaryColor = ClassicModeColor,
        icon = Icons.Rounded.Calculate,
        supportsTimeLimit = false,
        supportsQuestionTarget = true,
        defaultQuestionGoal = 15,
        defaultTimeLimit = null
    )

    data object Timed : GameMode(
        id = "timed",
        title = "Timed Blitz",
        tagline = "Race against the countdown",
        description = "Stack up combos while the timer ticks. Earn bonus points for finishing questions with time to spare.",
        primaryColor = TimedModeColor,
        icon = Icons.Rounded.HourglassBottom,
        supportsTimeLimit = true,
        supportsQuestionTarget = false,
        defaultQuestionGoal = 40,
        defaultTimeLimit = 90
    )

    data object MissingNumber : GameMode(
        id = "missing",
        title = "Missing Number",
        tagline = "Fill in the mystery value",
        description = "Equations reveal the answer but hide the setup. Reconstruct the originals to win streak multipliers.",
        primaryColor = MissingModeColor,
        icon = Icons.Rounded.Psychology,
        supportsTimeLimit = true,
        supportsQuestionTarget = true,
        defaultQuestionGoal = 12,
        defaultTimeLimit = 80
    )

    data object Survival : GameMode(
        id = "survival",
        title = "Survival Streak",
        tagline = "Three strikes and it's over",
        description = "Stay alive as questions escalate in difficulty. Every perfect streak heals a strike.",
        primaryColor = SurvivalModeColor,
        icon = Icons.Rounded.SportsMma,
        supportsTimeLimit = false,
        supportsQuestionTarget = true,
        defaultQuestionGoal = 999,
        defaultTimeLimit = null
    )

    data object Lightning : GameMode(
        id = "lightning",
        title = "Lightning Ladder",
        tagline = "Layered operations, instant feedback",
        description = "Multi-step arithmetic that tests planning, order of operations, and precision under pressure.",
        primaryColor = LightningModeColor,
        icon = Icons.Rounded.Bolt,
        supportsTimeLimit = true,
        supportsQuestionTarget = true,
        defaultQuestionGoal = 10,
        defaultTimeLimit = 75
    )

    companion object {
        val all: List<GameMode>
            get() = listOf(Classic, Timed, MissingNumber, Survival, Lightning)
        fun byId(id: String?): GameMode = when (id) {
            Classic.id -> Classic
            Timed.id -> Timed
            MissingNumber.id -> MissingNumber
            Survival.id -> Survival
            Lightning.id -> Lightning
            else -> Classic
        }
    }
}
