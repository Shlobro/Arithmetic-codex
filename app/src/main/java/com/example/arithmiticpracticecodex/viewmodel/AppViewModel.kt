package com.example.arithmiticpracticecodex.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.arithmiticpracticecodex.data.UserProgressRepository
import com.example.arithmiticpracticecodex.domain.QuestionGenerator
import com.example.arithmiticpracticecodex.domain.SessionInsights
import com.example.arithmiticpracticecodex.model.DifficultyLevel
import com.example.arithmiticpracticecodex.model.GameMode
import com.example.arithmiticpracticecodex.model.Operation
import com.example.arithmiticpracticecodex.model.PracticeSettings
import com.example.arithmiticpracticecodex.model.PracticeSummary
import com.example.arithmiticpracticecodex.model.PracticeSummary.EndReason
import com.example.arithmiticpracticecodex.model.QuestionResult
import com.example.arithmiticpracticecodex.model.SessionStatus
import com.example.arithmiticpracticecodex.ui.state.AppUiState
import com.example.arithmiticpracticecodex.ui.state.HomeUiState
import com.example.arithmiticpracticecodex.ui.state.PracticeUiState
import com.example.arithmiticpracticecodex.ui.state.RewardTier
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = UserProgressRepository.from(application)
    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private val questionSeed = AtomicInteger(0)
    private var timerJob: Job? = null
    private var questionStartTime: Long = 0L
    private val random = Random(System.currentTimeMillis())

    init {
        observeProgress()
    }

    private fun observeProgress() {
        viewModelScope.launch {
            repository.progress.collect { progress ->
                val streakMessage = when {
                    progress.currentStreak >= 10 -> "${progress.currentStreak}-day legend!"
                    progress.currentStreak >= 5 -> "${progress.currentStreak}-day streak!"
                    progress.currentStreak >= 1 -> "Keep climbing: ${progress.currentStreak}-day streak."
                    else -> "Start a streak today!"
                }
                val rewardTiers = listOf(
                    RewardTier("Bronze Brain", 1500, progress.totalPoints >= 1500),
                    RewardTier("Silver Strategist", 5000, progress.totalPoints >= 5000),
                    RewardTier("Golden Guru", 12000, progress.totalPoints >= 12000),
                    RewardTier("Platinum Prodigy", 20000, progress.totalPoints >= 20000)
                )

                _uiState.update { current ->
                    val tunedPractice = if (current.practice.settings != null && current.practice.status != SessionStatus.IN_PROGRESS) {
                        val baseSettings = current.practice.settings!!
                        val adjusted = applyLevelScaling(baseSettings, progress.level)
                        if (adjusted != baseSettings) {
                            current.practice.copy(
                                settings = adjusted,
                                questionGoal = adjusted.questionTarget,
                                livesRemaining = adjusted.lives,
                                timeRemainingSeconds = adjusted.timeLimitSeconds
                            )
                        } else {
                            current.practice
                        }
                    } else {
                        current.practice
                    }

                    val updatedHome = current.home.copy(
                        progress = progress,
                        featuredMode = pickFeaturedMode(progress.gamesPlayed),
                        recommendedDifficulty = difficultyForLevel(progress.level),
                        streakMessage = streakMessage,
                        rewardTiers = rewardTiers,
                        weeklyProgress = progress.totalPoints % current.home.weeklyGoal,
                        globalScore = progress.globalScore,
                        isLoading = false
                    )
                    current.copy(home = updatedHome, practice = tunedPractice)
                }
            }
        }
    }    private fun pickFeaturedMode(gamesPlayed: Int): GameMode {
        return when {
            gamesPlayed < 3 -> GameMode.Classic
            gamesPlayed % 5 == 0 -> GameMode.Lightning
            gamesPlayed % 3 == 0 -> GameMode.Timed
            gamesPlayed % 2 == 0 -> GameMode.MissingNumber
            else -> GameMode.Survival
        }
    }
    private fun operationsFor(mode: GameMode, difficulty: DifficultyLevel): Set<Operation> = when (mode) {
        GameMode.Classic -> when (difficulty) {
            DifficultyLevel.FOUNDATION -> setOf(Operation.ADDITION, Operation.SUBTRACTION)
            DifficultyLevel.CHALLENGE -> setOf(Operation.ADDITION, Operation.SUBTRACTION, Operation.MULTIPLICATION)
            DifficultyLevel.MASTERY -> setOf(Operation.ADDITION, Operation.SUBTRACTION, Operation.MULTIPLICATION, Operation.DIVISION)
        }
        GameMode.Timed, GameMode.Survival -> setOf(Operation.ADDITION, Operation.SUBTRACTION, Operation.MULTIPLICATION, Operation.DIVISION)
        GameMode.MissingNumber -> setOf(Operation.ADDITION, Operation.SUBTRACTION, Operation.MULTIPLICATION)
        GameMode.Lightning -> setOf(Operation.ADDITION, Operation.SUBTRACTION, Operation.MULTIPLICATION)
    }

    private fun difficultyForLevel(level: Int): DifficultyLevel = when {
        level >= 12 -> DifficultyLevel.MASTERY
        level >= 5 -> DifficultyLevel.CHALLENGE
        else -> DifficultyLevel.FOUNDATION
    }

    private fun perQuestionTimeFor(level: Int, baseSeconds: Int): Int {
        val reduction = ((level - 1) / 3)
        return (baseSeconds - reduction).coerceAtLeast(5)
    }

    private fun sessionTimeLimitFor(mode: GameMode, level: Int): Int? {
        val base = mode.defaultTimeLimit ?: return null
        val reduction = ((level - 1) / 3) * 5
        val floor = when (mode) {
            GameMode.Lightning -> 45
            GameMode.MissingNumber -> 50
            GameMode.Timed -> 60
            else -> base
        }
        return (base - reduction).coerceAtLeast(floor)
    }

    private fun applyLevelScaling(settings: PracticeSettings, level: Int): PracticeSettings {
        val targetDifficulty = difficultyForLevel(level)
        val perQuestion = perQuestionTimeFor(level, targetDifficulty.baseTimePerQuestionSeconds)
        val sessionTime = sessionTimeLimitFor(settings.mode, level)
        val operations = settings.operations
        val allowNegatives = targetDifficulty.allowNegativeResults
        val includeMultDiv = operations.contains(Operation.MULTIPLICATION) || operations.contains(Operation.DIVISION)
        return settings.copy(
            difficulty = targetDifficulty,
            operations = operations,
            allowNegativeIntermediate = allowNegatives,
            includeMultiplicationAndDivision = includeMultDiv,
            timeLimitSeconds = sessionTime,
            perQuestionTimeLimitSeconds = perQuestion
        )
    }


    private fun calculateGlobalScoreDelta(
        totalQuestions: Int,
        accuracy: Float,
        averageAnswerMillis: Long?,
        comboMax: Int,
        bestStreak: Int,
        endReason: PracticeSummary.EndReason,
        totalElapsedMillis: Long
    ): Int {
        if (totalQuestions == 0) return 0
        val accuracyComponent = ((accuracy * 200f) - 100f).roundToInt()
        val inferredAverage = if (averageAnswerMillis != null) {
            averageAnswerMillis
        } else if (totalQuestions > 0 && totalElapsedMillis > 0) {
            totalElapsedMillis / totalQuestions
        } else {
            null
        }
        val speedComponent = inferredAverage?.let { millis ->
            when {
                millis <= 3_000L -> 45
                millis <= 5_000L -> 20
                millis <= 8_000L -> 0
                else -> -35
            }
        } ?: 0
        val completionBonus = when (endReason) {
            PracticeSummary.EndReason.COMPLETED_ALL -> 40
            PracticeSummary.EndReason.TIMER_ELAPSED -> 15
            PracticeSummary.EndReason.OUT_OF_LIVES -> -15
            PracticeSummary.EndReason.MANUAL_EXIT -> -30
        }
        val comboComponent = comboMax * 3
        val streakComponent = bestStreak * 2
        val delta = accuracyComponent + speedComponent + comboComponent + streakComponent + completionBonus
        return delta.coerceIn(-200, 250)
    }

    fun prepareMode(modeId: String) {
        val mode = GameMode.byId(modeId)
        val defaultSettings = defaultSettingsForMode(mode)
        timerJob?.cancel()
        questionStartTime = 0L
        _uiState.update { state ->
            state.copy(
                practice = PracticeUiState(
                    status = SessionStatus.NOT_STARTED,
                    settings = defaultSettings,
                    questionIndex = 0,
                    questionGoal = defaultSettings.questionTarget,
                    livesRemaining = defaultSettings.lives,
                    timeRemainingSeconds = defaultSettings.timeLimitSeconds,
                    sessionSummary = null
                )
            )
        }
    }

    private fun defaultSettingsForMode(mode: GameMode): PracticeSettings {
        val playerLevel = _uiState.value.home.progress.level
        val difficulty = difficultyForLevel(playerLevel)
        val operations = operationsFor(mode, difficulty)
        val questionGoal = when (mode) {
            GameMode.Survival -> 999
            GameMode.Timed -> mode.defaultQuestionGoal
            else -> mode.defaultQuestionGoal
        }
        val lives = if (mode == GameMode.Survival) 3 else 5
        val timeLimit = if (mode.supportsTimeLimit) sessionTimeLimitFor(mode, playerLevel) else null
        val perQuestion = perQuestionTimeFor(playerLevel, difficulty.baseTimePerQuestionSeconds)
        val includeMultDiv = operations.contains(Operation.MULTIPLICATION) || operations.contains(Operation.DIVISION)
        return PracticeSettings(
            mode = mode,
            difficulty = difficulty,
            questionTarget = questionGoal,
            timeLimitSeconds = timeLimit,
            perQuestionTimeLimitSeconds = perQuestion,
            operations = operations,
            allowNegativeIntermediate = difficulty.allowNegativeResults,
            includeMultiplicationAndDivision = includeMultDiv,
            includeWordPuzzles = mode == GameMode.MissingNumber || mode == GameMode.Lightning,
            lives = lives,
            enableComboTimer = mode != GameMode.Classic,
            allowCustomNumberRange = false,
            customRange = null
        )
    }

    fun updatePracticeSettings(transform: (PracticeSettings) -> PracticeSettings) {
        val currentSettings = _uiState.value.practice.settings ?: return
        val updated = transform(currentSettings)
        _uiState.update { state ->
            val tuned = if (state.practice.status != SessionStatus.IN_PROGRESS) {
                applyLevelScaling(updated, state.home.progress.level)
            } else {
                updated
            }
            state.copy(
                practice = state.practice.copy(
                    settings = tuned,
                    questionGoal = tuned.questionTarget,
                    livesRemaining = tuned.lives,
                    timeRemainingSeconds = tuned.timeLimitSeconds
                )
            )
        }
    }

    fun toggleOperation(operation: Operation) {
        updatePracticeSettings { settings ->
            val nextOperations = settings.operations.toMutableSet().also { set ->
                if (set.contains(operation)) {
                    set.remove(operation)
                } else {
                    set.add(operation)
                }
                if (set.isEmpty()) set.add(Operation.ADDITION)
            }
            settings.copy(operations = nextOperations)
        }
    }

    fun adjustQuestionGoal(goal: Int) {
        updatePracticeSettings { settings ->
            settings.copy(questionTarget = goal.coerceIn(5, 200))
        }
    }

    fun adjustTimeLimit(seconds: Int?) {
        updatePracticeSettings { settings ->
            settings.copy(timeLimitSeconds = seconds?.coerceAtLeast(30))
        }
    }

    fun toggleAllowNegatives() {
        updatePracticeSettings { settings ->
            settings.copy(allowNegativeIntermediate = !settings.allowNegativeIntermediate)
        }
    }

    fun toggleComboTimer() {
        updatePracticeSettings { settings ->
            settings.copy(enableComboTimer = !settings.enableComboTimer)
        }
    }

    fun setDifficulty(@Suppress("UNUSED_PARAMETER") level: DifficultyLevel) {
        val progressLevel = _uiState.value.home.progress.level
        val autoDifficulty = difficultyForLevel(progressLevel)
        _uiState.update { state ->
            val adjustedPractice = if (state.practice.status != SessionStatus.IN_PROGRESS && state.practice.settings != null) {
                val tuned = applyLevelScaling(state.practice.settings!!, progressLevel)
                state.practice.copy(
                    settings = tuned,
                    questionGoal = tuned.questionTarget,
                    livesRemaining = tuned.lives,
                    timeRemainingSeconds = tuned.timeLimitSeconds
                )
            } else {
                state.practice
            }
            state.copy(
                home = state.home.copy(recommendedDifficulty = autoDifficulty),
                practice = adjustedPractice
            )
        }
    }

    fun startSession() {
        val settings = _uiState.value.practice.settings ?: return
        val initialQuestion = QuestionGenerator.generateQuestion(settings, 0, random = random)
        questionStartTime = System.currentTimeMillis()
        timerJob?.cancel()
        if (settings.timeLimitSeconds != null) {
            startTimer(settings.timeLimitSeconds)
        }
        _uiState.update { state ->
            state.copy(
                practice = state.practice.copy(
                    status = SessionStatus.IN_PROGRESS,
                    settings = settings,
                    currentQuestion = initialQuestion,
                    questionIndex = 1,
                    questionGoal = settings.questionTarget,
                    answeredQuestions = emptyList(),
                    streak = 0,
                    combo = 0,
                    bestStreak = 0,
                    points = 0,
                    livesRemaining = settings.lives,
                    timeRemainingSeconds = settings.timeLimitSeconds,
                    totalElapsedMillis = 0L,
                    lastAnswerCorrect = null,
                    celebrationActive = false,
                    sessionSummary = null
                )
            )
        }
    }

    private fun startTimer(totalSeconds: Int) {
        timerJob = viewModelScope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                delay(1000L)
                remaining -= 1
                val shouldStop = _uiState.value.practice.status != SessionStatus.IN_PROGRESS
                if (shouldStop) {
                    return@launch
                }
                _uiState.update { state ->
                    val practice = state.practice
                    state.copy(
                        practice = practice.copy(
                            timeRemainingSeconds = remaining,
                            totalElapsedMillis = (totalSeconds - remaining).toLong() * 1000L
                        )
                    )
                }
            }
            finishSession(EndReason.TIMER_ELAPSED)
        }
    }

    fun submitAnswer(answer: String) {
        val practiceState = _uiState.value.practice
        val settings = practiceState.settings ?: return
        val question = practiceState.currentQuestion ?: return
        if (practiceState.status != SessionStatus.IN_PROGRESS) return
        val now = System.currentTimeMillis()
        val elapsed = now - questionStartTime
        questionStartTime = now
        val isCorrect = question.isCorrect(answer)
        val basePoints = if (isCorrect) 120 else -60
        val difficultyMultiplier = settings.difficulty.scoreMultiplier
        val comboMultiplier = if (isCorrect) (1f + (practiceState.combo * 0.12f)) else 0f
        val speedBonus = if (isCorrect && question.timeLimitSeconds != null) {
            val spare = (question.timeLimitSeconds * 1000 - elapsed).coerceAtLeast(0L)
            (spare / 250).toInt()
        } else 0
        val modeBonus = when (settings.mode) {
            GameMode.Lightning -> if (isCorrect) 40 else -20
            GameMode.Survival -> if (isCorrect) 25 else -15
            GameMode.Timed -> if (isCorrect) 30 else -30
            else -> if (isCorrect) 10 else -10
        }
        val awarded = if (isCorrect) {
            ((basePoints + modeBonus + speedBonus) * difficultyMultiplier + (comboMultiplier * 100)).roundToInt()
        } else basePoints + modeBonus
        val finalAward = (awarded).coerceAtLeast(if (isCorrect) 40 else -90)

        val updatedPoints = (practiceState.points + finalAward).coerceAtLeast(0)
        val newStreak = if (isCorrect) practiceState.streak + 1 else 0
        val newCombo = if (isCorrect) practiceState.combo + 1 else 0
        val newBest = maxOf(practiceState.bestStreak, newStreak)
        val newLives = if (!isCorrect && settings.mode == GameMode.Survival) practiceState.livesRemaining - 1 else practiceState.livesRemaining
        val updatedElapsedMillis = practiceState.totalElapsedMillis + elapsed

        val result = QuestionResult(
            question = question,
            userAnswer = answer,
            isCorrect = isCorrect,
            timeSpentMillis = elapsed,
            pointsAwarded = finalAward
        )

        val updatedAnswers = practiceState.answeredQuestions + result
        val reachedGoal = settings.mode != GameMode.Timed && settings.mode != GameMode.Survival && updatedAnswers.size >= settings.questionTarget
        val outOfLives = settings.mode == GameMode.Survival && newLives <= 0

        val nextQuestionIndex = updatedAnswers.size
        val nextQuestion = if (!reachedGoal && !outOfLives) {
            QuestionGenerator.generateQuestion(settings, questionSeed.incrementAndGet() + nextQuestionIndex, newCombo, random)
        } else null

        _uiState.update { state ->
            state.copy(
                practice = state.practice.copy(
                    currentQuestion = nextQuestion,
                    questionIndex = if (nextQuestion != null) nextQuestionIndex + 1 else nextQuestionIndex,
                    answeredQuestions = updatedAnswers,
                    streak = newStreak,
                    combo = newCombo,
                    bestStreak = newBest,
                    points = updatedPoints,
                    livesRemaining = newLives,
                    lastAnswerCorrect = isCorrect,
                    celebrationActive = isCorrect && (newCombo % 5 == 0),
                    totalElapsedMillis = updatedElapsedMillis
                )
            )
        }

        if (reachedGoal) {
            finishSession(EndReason.COMPLETED_ALL)
        } else if (outOfLives) {
            finishSession(EndReason.OUT_OF_LIVES)
        }
    }

    fun skipQuestion() {
        val practiceState = _uiState.value.practice
        val settings = practiceState.settings ?: return
        val question = practiceState.currentQuestion ?: return
        if (practiceState.status != SessionStatus.IN_PROGRESS) return
        val now = System.currentTimeMillis()
        val elapsed = now - questionStartTime
        questionStartTime = now

        val result = QuestionResult(
            question = question,
            userAnswer = "",
            isCorrect = false,
            timeSpentMillis = elapsed,
            pointsAwarded = -40
        )

        val updatedAnswers = practiceState.answeredQuestions + result
        val updatedElapsedMillis = practiceState.totalElapsedMillis + elapsed
        val nextQuestionIndex = updatedAnswers.size
        val reachedGoal = settings.mode != GameMode.Timed && settings.mode != GameMode.Survival && updatedAnswers.size >= settings.questionTarget

        val nextQuestion = if (!reachedGoal) {
            val seed = questionSeed.incrementAndGet() + nextQuestionIndex
            QuestionGenerator.generateQuestion(settings, seed, 0, random)
        } else null
        _uiState.update { state ->
            state.copy(
                practice = state.practice.copy(
                    currentQuestion = nextQuestion,
                    questionIndex = if (nextQuestion != null) nextQuestionIndex + 1 else nextQuestionIndex,
                    answeredQuestions = updatedAnswers,
                    streak = 0,
                    combo = 0,
                    lastAnswerCorrect = false,
                    totalElapsedMillis = updatedElapsedMillis,
                    points = (practiceState.points - 40).coerceAtLeast(0)
                )
            )
        }

        if (reachedGoal) {
            finishSession(EndReason.COMPLETED_ALL)
        }
    }

    fun finishSession(reason: EndReason = EndReason.MANUAL_EXIT) {
        timerJob?.cancel()
        val practiceState = _uiState.value.practice
        val settings = practiceState.settings ?: return
        if (practiceState.sessionSummary != null && practiceState.status == SessionStatus.COMPLETED) {
            return
        }
        val answered = practiceState.answeredQuestions
        val correct = answered.count { it.isCorrect }
        val total = answered.size
        val accuracy = if (total == 0) 0f else correct.toFloat() / total.toFloat()
        val fastest = answered.filter { it.isCorrect }.minOfOrNull { it.timeSpentMillis }
        val average = if (answered.isNotEmpty()) {
            answered.sumOf { it.timeSpentMillis } / answered.size
        } else null
        val comboMax = answered.fold(0 to 0) { acc, item ->
            val (currentCombo, maxCombo) = acc
            if (item.isCorrect) {
                val newCombo = currentCombo + 1
                newCombo to maxOf(maxCombo, newCombo)
            } else {
                0 to maxCombo
            }
        }.second
        val focusPoints = SessionInsights.buildFocusPoints(answered)
        val globalDelta = calculateGlobalScoreDelta(total, accuracy, average, comboMax, practiceState.bestStreak, reason, practiceState.totalElapsedMillis)
        val summary = PracticeSummary(
            settings = settings,
            totalQuestions = total,
            correctAnswers = correct,
            streakRecord = practiceState.bestStreak,
            pointsEarned = practiceState.points,
            accuracy = accuracy,
            fastestAnswerMillis = fastest,
            averageAnswerMillis = average,
            endedBy = reason,
            comboMax = comboMax,
            globalScoreDelta = globalDelta,
            focusPoints = focusPoints
        )
        _uiState.update { state ->
            state.copy(
                practice = state.practice.copy(
                    status = SessionStatus.COMPLETED,
                    sessionSummary = summary,
                    currentQuestion = null,
                    celebrationActive = false
                )
            )
        }

        val xpEarned = calculateXp(summary)
        viewModelScope.launch {
            repository.recordSession(summary, xpEarned, (practiceState.totalElapsedMillis / 1000L).toInt(), globalDelta)
        }
    }

    fun resetSession() {
        timerJob?.cancel()
        _uiState.update { state ->
            state.copy(practice = PracticeUiState())
        }
    }

    private fun calculateXp(summary: PracticeSummary): Int {
        val base = summary.pointsEarned / 5
        val accuracyBoost = (summary.accuracy * 120).roundToInt()
        val streakBoost = summary.streakRecord * 15
        val comboBoost = summary.comboMax * 10
        return (base + accuracyBoost + streakBoost + comboBoost).coerceAtLeast(80)
    }

    companion object {
        fun provideFactory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.AndroidViewModelFactory(application) {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
                        @Suppress("UNCHECKED_CAST")
                        return AppViewModel(application) as T
                    }
                    return super.create(modelClass)
                }
            }
    }
}




