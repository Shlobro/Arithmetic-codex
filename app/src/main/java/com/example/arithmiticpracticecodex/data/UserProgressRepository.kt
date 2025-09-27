package com.example.arithmiticpracticecodex.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.arithmiticpracticecodex.model.GameMode
import com.example.arithmiticpracticecodex.model.PracticeSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneId

class UserProgressRepository private constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val xp = intPreferencesKey("xp")
        val totalPoints = intPreferencesKey("total_points")
        val totalQuestions = intPreferencesKey("total_questions")
        val totalCorrect = intPreferencesKey("total_correct")
        val currentStreak = intPreferencesKey("current_streak")
        val longestStreak = intPreferencesKey("longest_streak")
        val gamesPlayed = intPreferencesKey("games_played")
        val lastActiveDay = longPreferencesKey("last_active_day")
        val totalTimedSeconds = intPreferencesKey("total_timed_seconds")
        val bestScoreClassic = intPreferencesKey("best_score_${GameMode.Classic.id}")
        val bestScoreTimed = intPreferencesKey("best_score_${GameMode.Timed.id}")
        val bestScoreMissing = intPreferencesKey("best_score_${GameMode.MissingNumber.id}")
        val bestScoreSurvival = intPreferencesKey("best_score_${GameMode.Survival.id}")
        val bestScoreLightning = intPreferencesKey("best_score_${GameMode.Lightning.id}")
        val lastComboRecord = intPreferencesKey("last_combo_record")
        val weeklyGoalProgress = intPreferencesKey("weekly_goal_progress")
        val globalScore = intPreferencesKey("global_score")
        val preferredDifficulty = stringPreferencesKey("preferred_difficulty")
    }

    private val bestScoreMapKeys = mapOf(
        GameMode.Classic.id to Keys.bestScoreClassic,
        GameMode.Timed.id to Keys.bestScoreTimed,
        GameMode.MissingNumber.id to Keys.bestScoreMissing,
        GameMode.Survival.id to Keys.bestScoreSurvival,
        GameMode.Lightning.id to Keys.bestScoreLightning
    )

    val progress: Flow<UserProgress> = dataStore.data.map { prefs ->
        val bestMap = bestScoreMapKeys.mapValues { (modeId, key) -> prefs[key] ?: 0 }
        UserProgress(
            xp = prefs[Keys.xp] ?: 0,
            totalPoints = prefs[Keys.totalPoints] ?: 0,
            totalQuestionsAnswered = prefs[Keys.totalQuestions] ?: 0,
            totalCorrectAnswers = prefs[Keys.totalCorrect] ?: 0,
            currentStreak = prefs[Keys.currentStreak] ?: 0,
            longestStreak = prefs[Keys.longestStreak] ?: 0,
            gamesPlayed = prefs[Keys.gamesPlayed] ?: 0,
            lastActiveEpochDay = prefs[Keys.lastActiveDay] ?: 0L,
            bestScoreByMode = bestMap,
            totalTimedSeconds = prefs[Keys.totalTimedSeconds] ?: 0,
            globalScore = prefs[Keys.globalScore] ?: 0
        )
    }

    suspend fun recordSession(summary: PracticeSummary, xpEarned: Int, totalTimeSeconds: Int, globalScoreDelta: Int) {
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        dataStore.edit { prefs ->
            val previousDay = prefs[Keys.lastActiveDay] ?: today
            val currentStreak = when {
                previousDay == today -> prefs[Keys.currentStreak] ?: 1
                previousDay == today - 1 -> (prefs[Keys.currentStreak] ?: 0) + 1
                else -> 1
            }
            val longest = prefs[Keys.longestStreak] ?: 0
            prefs[Keys.currentStreak] = currentStreak
            prefs[Keys.longestStreak] = maxOf(longest, currentStreak)
            prefs[Keys.lastActiveDay] = today

            prefs[Keys.xp] = (prefs[Keys.xp] ?: 0) + xpEarned
            prefs[Keys.totalPoints] = (prefs[Keys.totalPoints] ?: 0) + summary.pointsEarned
            prefs[Keys.totalQuestions] = (prefs[Keys.totalQuestions] ?: 0) + summary.totalQuestions
            prefs[Keys.totalCorrect] = (prefs[Keys.totalCorrect] ?: 0) + summary.correctAnswers
            prefs[Keys.gamesPlayed] = (prefs[Keys.gamesPlayed] ?: 0) + 1
            prefs[Keys.totalTimedSeconds] = (prefs[Keys.totalTimedSeconds] ?: 0) + totalTimeSeconds
            val currentGlobalScore = prefs[Keys.globalScore] ?: 0
            prefs[Keys.globalScore] = (currentGlobalScore + globalScoreDelta).coerceAtLeast(0)

            bestScoreMapKeys[summary.settings.mode.id]?.let { key ->
                val currentBest = prefs[key] ?: 0
                if (summary.pointsEarned > currentBest) {
                    prefs[key] = summary.pointsEarned
                }
            }
        }
    }

    companion object {
        private val Context.userProgressDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_progress")

        fun from(context: Context): UserProgressRepository = UserProgressRepository(context.userProgressDataStore)
    }
}
