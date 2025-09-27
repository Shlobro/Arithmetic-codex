package com.example.arithmiticpracticecodex.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.arithmiticpracticecodex.model.GameMode
import com.example.arithmiticpracticecodex.ui.components.LevelProgressRing
import com.example.arithmiticpracticecodex.ui.state.HomeUiState
import com.example.arithmiticpracticecodex.ui.theme.CardGradientEnd
import com.example.arithmiticpracticecodex.ui.theme.CardGradientStart
import com.example.arithmiticpracticecodex.ui.theme.ElectricViolet

@Composable
fun ProgressScreen(
    state: HomeUiState,
    onBack: () -> Unit
) {
    val modes = listOf(
        GameMode.Classic,
        GameMode.Timed,
        GameMode.MissingNumber,
        GameMode.Survival,
        GameMode.Lightning
    )
    LazyColumn(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Row(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(CardGradientStart, CardGradientEnd)))
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    LevelProgressRing(
                        level = state.progress.level,
                        progress = state.progress.xpIntoLevel / com.example.arithmiticpracticecodex.data.UserProgress.XP_PER_LEVEL.toFloat(),
                        indicatorColor = Color.White,
                        trackColor = Color.White.copy(alpha = 0.2f)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Lifetime mastery", style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.SemiBold))
                        Text("${state.progress.totalPoints} total points", style = MaterialTheme.typography.bodyMedium.copy(color = Color.White))
                        Text("Global score: ${state.globalScore}", style = MaterialTheme.typography.bodyMedium.copy(color = Color.White))
                        Text("${state.progress.gamesPlayed} sessions - ${(state.progress.accuracy * 100).toInt()}% accuracy", style = MaterialTheme.typography.labelLarge.copy(color = Color.White.copy(alpha = 0.85f)))
                    }
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Mode records", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                }
            }
        }
        items(modes) { mode ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(modifier = Modifier.padding(20.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(mode.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                        Text(mode.tagline, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("${state.progress.bestScoreForMode(mode.id)} pts", style = MaterialTheme.typography.titleMedium.copy(color = ElectricViolet, fontWeight = FontWeight.Bold))
                }
            }
        }
        item {
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet, contentColor = Color.White)
            ) {
                Text("Back to home")
            }
        }
    }
}
