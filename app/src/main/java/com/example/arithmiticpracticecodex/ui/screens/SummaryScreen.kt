package com.example.arithmiticpracticecodex.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.arithmiticpracticecodex.model.PracticeSummary
import com.example.arithmiticpracticecodex.ui.theme.CardGradientEnd
import com.example.arithmiticpracticecodex.ui.theme.CardGradientStart
import com.example.arithmiticpracticecodex.ui.theme.ElectricViolet
import com.example.arithmiticpracticecodex.ui.theme.SunsetOrange

@Composable
fun SummaryScreen(
    summary: PracticeSummary?,
    globalScore: Int,
    onPlayAgain: () -> Unit,
    onReturnHome: () -> Unit
) {
    if (summary == null) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Session details not found.")
            Button(onClick = onReturnHome, modifier = Modifier.padding(top = 16.dp)) {
                Text("Back to home")
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Column(
                modifier = Modifier
                    .background(Brush.linearGradient(listOf(CardGradientStart, CardGradientEnd)))
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Great work!",
                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "You banked ${summary.pointsEarned} points",
                    style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
                )
                Text(
                    text = "Accuracy ${(summary.accuracy * 100).toInt()}% | Best streak ${summary.streakRecord}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.85f))
                )
                Text(
                    text = leaderboardLine(summary.globalScoreDelta, globalScore),
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.85f))
                )
                Text(
                    text = endReasonMessage(summary.endedBy),
                    style = MaterialTheme.typography.labelLarge.copy(color = Color.White.copy(alpha = 0.75f))
                )
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SummaryStatRow(label = "Questions", value = "${summary.correctAnswers}/${summary.totalQuestions}")
                SummaryStatRow(label = "Combo peak", value = summary.comboMax.toString())
                SummaryStatRow(label = "Fastest solve", value = summary.fastestAnswerMillis?.let { formatMillis(it) } ?: "--")
                SummaryStatRow(label = "Average pace", value = summary.averageAnswerMillis?.let { formatMillis(it) } ?: "--")
            }
        }
        if (summary.focusPoints.isNotEmpty()) {
            FocusReviewCard(points = summary.focusPoints)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onPlayAgain,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet, contentColor = Color.White)
            ) {
                Text("Run it again")
            }
            Button(
                onClick = onReturnHome,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ElectricViolet)
            ) {
                Text("Home")
            }
        }
    }
}

@Composable
private fun SummaryStatRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
        Divider(color = Color.LightGray.copy(alpha = 0.35f), thickness = 1.dp, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun FocusReviewCard(points: List<PracticeSummary.FocusPoint>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "Focus for the next run",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            points.forEachIndexed { index, point ->
                FocusPointRow(point)
                if (index != points.lastIndex) {
                    Divider(color = Color.LightGray.copy(alpha = 0.25f))
                }
            }
        }
    }
}

@Composable
private fun FocusPointRow(point: PracticeSummary.FocusPoint) {
    val (label, color) = when (point.reason) {
        PracticeSummary.FocusReason.INCORRECT -> "Revisit" to SunsetOrange
        PracticeSummary.FocusReason.SLOW -> "Speed up" to ElectricViolet
    }
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                point.expression,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
            )
            FocusReasonBadge(label = label, color = color)
        }
        Text(
            text = "You answered: ${point.givenAnswer}",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
        )
        Text(
            text = "Correct answer: ${point.correctAnswer}",
            style = MaterialTheme.typography.bodySmall
        )
        point.hint?.let {
            Text(
                text = "Hint: $it",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
            )
        }
        Text(
            text = "Time: ${formatMillis(point.timeSpentMillis)}",
            style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray)
        )
    }
}

@Composable
private fun FocusReasonBadge(label: String, color: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.SemiBold)
        )
    }
}

private fun formatMillis(millis: Long): String {
    if (millis <= 0L) return "0.0s"
    val seconds = millis / 1000.0
    return String.format("%.1fs", seconds)
}


private fun leaderboardLine(delta: Int, total: Int): String {
    val sign = if (delta >= 0) "+" else ""
    return "Global score: $total (${sign}${delta})"
}

private fun endReasonMessage(reason: PracticeSummary.EndReason): String = when (reason) {
    PracticeSummary.EndReason.COMPLETED_ALL -> "You conquered the full session."
    PracticeSummary.EndReason.TIMER_ELAPSED -> "Time wrapped up - take that momentum forward."
    PracticeSummary.EndReason.OUT_OF_LIVES -> "Survival run ended. Refuel and try again."
    PracticeSummary.EndReason.MANUAL_EXIT -> "Session saved. Jump back in when ready."
}
