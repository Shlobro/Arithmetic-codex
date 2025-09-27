package com.example.arithmiticpracticecodex.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.arithmiticpracticecodex.data.UserProgress
import com.example.arithmiticpracticecodex.model.DifficultyLevel
import com.example.arithmiticpracticecodex.model.GameMode
import com.example.arithmiticpracticecodex.ui.components.LevelProgressRing
import com.example.arithmiticpracticecodex.ui.components.ModeCard
import com.example.arithmiticpracticecodex.ui.components.StatChip
import com.example.arithmiticpracticecodex.ui.state.HomeUiState
import com.example.arithmiticpracticecodex.ui.theme.CardGradientStart
import com.example.arithmiticpracticecodex.ui.theme.ElectricViolet
import com.example.arithmiticpracticecodex.ui.theme.MidnightBlue
import com.example.arithmiticpracticecodex.ui.theme.SunsetOrange

@Composable
fun HomeScreen(
    state: HomeUiState,
    onModeSelected: (GameMode) -> Unit,
    onOpenProgress: () -> Unit,
    onQuickPlay: (GameMode) -> Unit
) {
    val featuredMode = state.featuredMode
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MidnightBlue.copy(alpha = 0.9f), CardGradientStart.copy(alpha = 0.6f))
                )
            )
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                HeroSection(
                    progress = state.progress,
                    streakMessage = state.streakMessage,
                    globalScore = state.globalScore,
                    currentDifficulty = state.recommendedDifficulty,
                    onOpenProgress = onOpenProgress,
                    onQuickPlay = { onQuickPlay(featuredMode) },
                    featuredMode = featuredMode
                )
            }
            items(GameMode.all) { mode ->
                ModeCard(
                    mode = mode,
                    bestScore = state.progress.bestScoreForMode(mode.id),
                    isFeatured = mode.id == featuredMode.id,
                    onClick = { onModeSelected(mode) }
                )
            }
            item { Spacer(modifier = Modifier.height(60.dp)) }
        }
    }
}

@Composable
private fun HeroSection(
    progress: UserProgress,
    streakMessage: String,
    globalScore: Int,
    currentDifficulty: DifficultyLevel,
    onOpenProgress: () -> Unit,
    onQuickPlay: () -> Unit,
    featuredMode: GameMode
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(32.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(ElectricViolet, SunsetOrange.copy(alpha = 0.85f))
                    )
                )
                .padding(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    LevelProgressRing(
                        level = progress.level,
                        progress = progress.xpIntoLevel / UserProgress.XP_PER_LEVEL.toFloat(),
                        indicatorColor = Color.White,
                        trackColor = Color.White.copy(alpha = 0.2f)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Daily Momentum",
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            streakMessage,
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.9f))
                        )
                        Text(
                            "Adaptive difficulty: ${currentDifficulty.displayName}",
                            style = MaterialTheme.typography.labelLarge.copy(color = Color.White.copy(alpha = 0.8f))
                        )
                        val remaining = (UserProgress.XP_PER_LEVEL - progress.xpIntoLevel).coerceAtLeast(0)
                        Text(
                            "Next reward in $remaining XP",
                            style = MaterialTheme.typography.labelLarge.copy(color = Color.White.copy(alpha = 0.8f))
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    StatChip(
                        icon = Icons.Rounded.ShowChart,
                        label = "${(progress.accuracy * 100).toInt()}% accuracy",
                        containerColor = Color.White.copy(alpha = 0.15f),
                        contentColor = Color.White
                    )
                    StatChip(
                        icon = Icons.Rounded.Leaderboard,
                        label = "Global $globalScore",
                        containerColor = Color.White.copy(alpha = 0.15f),
                        contentColor = Color.White
                    )
                    StatChip(
                        icon = Icons.Rounded.FitnessCenter,
                        label = "${progress.totalPoints} pts",
                        containerColor = Color.White.copy(alpha = 0.15f),
                        contentColor = Color.White
                    )
                }
                Button(
                    onClick = onQuickPlay,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ElectricViolet)
                ) {
                    Icon(imageVector = Icons.Rounded.Bolt, contentDescription = null)
                    Text("Quick play: ${featuredMode.title}", modifier = Modifier.padding(start = 6.dp))
                }
                Button(
                    onClick = onOpenProgress,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f), contentColor = Color.White)
                ) {
                    Icon(imageVector = Icons.Rounded.FitnessCenter, contentDescription = null)
                    Text("View progress", modifier = Modifier.padding(start = 6.dp))
                }
            }
        }
    }
}
