package com.example.arithmiticpracticecodex.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.arithmiticpracticecodex.model.GameMode
import com.example.arithmiticpracticecodex.ui.state.PracticeUiState
import com.example.arithmiticpracticecodex.ui.theme.CardGradientStart
import com.example.arithmiticpracticecodex.ui.theme.ElectricViolet
import com.example.arithmiticpracticecodex.ui.theme.MidnightBlue

@Composable
fun PracticeScreen(
    practiceState: PracticeUiState,
    onAnswer: (String) -> Unit,
    onSkip: () -> Unit,
    onEnd: () -> Unit,
    onAbandon: () -> Unit
) {
    val question = practiceState.currentQuestion
    var answerText by remember(question?.id) { mutableStateOf("") }

    BackHandler(enabled = practiceState.status == com.example.arithmiticpracticecodex.model.SessionStatus.IN_PROGRESS) {
        onAbandon()
    }

    LaunchedEffect(question?.id) {
        answerText = ""
    }

    val contentScrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightBlue.copy(alpha = 0.95f), CardGradientStart)))
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                if (answerText.isNotBlank()) {
                                    onAnswer(answerText)
                                    answerText = ""
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet, contentColor = Color.White)
                        ) {
                            Text("Submit")
                        }
                        Button(
                            onClick = {
                                onSkip()
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ElectricViolet)
                        ) {
                            Text("Skip")
                        }
                    }
                    TextButton(onClick = onEnd) {
                        Text("End run")
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .verticalScroll(contentScrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PracticeHeader(practiceState)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = when {
                                question == null -> "Get ready..."
                                question.missingOperandIndex != null -> "Complete the missing value"
                                else -> "Solve the problem"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = question?.displayExpression ?: "",
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp),
                            color = ElectricViolet,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        AnimatedVisibility(visible = question?.multiStepBreakdown?.isNotEmpty() == true) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Helpful breakdown", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                                question?.multiStepBreakdown?.forEach { step ->
                                    Text("- $step", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        AnimatedVisibility(visible = practiceState.lastAnswerCorrect == true, enter = fadeIn(), exit = fadeOut()) {
                            FeedbackBanner(text = "Nice! Keep the streak rolling.", color = Color(0xFF10B981))
                        }
                        AnimatedVisibility(visible = practiceState.lastAnswerCorrect == false, enter = fadeIn(tween(200)), exit = fadeOut(tween(200))) {
                            FeedbackBanner(text = "Shake it off. Focus on the next one!", color = Color(0xFFF97316))
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutlinedTextField(
                            value = answerText,
                            onValueChange = { value ->
                                val sanitized = buildString {
                                    value.forEachIndexed { index, c ->
                                        when {
                                            c.isDigit() -> append(c)
                                            c == '-' && index == 0 && !contains('-') -> append(c)
                                        }
                                    }
                                }
                                if (sanitized.length <= 6) {
                                    answerText = sanitized
                                }
                            },
                            label = { Text("Your answer") },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.Center),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Keypad(onKey = { key ->
                            when (key) {
                                "clear" -> answerText = ""
                                "del" -> if (answerText.isNotEmpty()) answerText = answerText.dropLast(1)
                                "neg" -> answerText = if (answerText.startsWith("-")) answerText.removePrefix("-") else "-$answerText"
                                else -> if (answerText.length < 6) answerText += key
                            }
                        })
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedbackBanner(text: String, color: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)), shape = RoundedCornerShape(18.dp)) {
        Text(text, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), color = color, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun PracticeHeader(state: PracticeUiState) {
    val settings = state.settings
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.18f)),
        shape = RoundedCornerShape(26.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Score: ${state.points}", style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.SemiBold))
                if (settings?.mode?.supportsQuestionTarget == true) {
                    Text(
                        "Q ${state.questionIndex}/${settings.questionTarget}",
                        style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                    )
                }
            }
            Divider(color = Color.White.copy(alpha = 0.15f))
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                StatBlock(title = "Streak", value = state.streak.toString())
                StatBlock(title = "Combo", value = state.combo.toString())
                if (settings?.mode == GameMode.Survival) {
                    StatBlock(title = "Lives", value = state.livesRemaining.toString())
                } else {
                    StatBlock(title = "Best", value = state.bestStreak.toString())
                }
                settings?.timeLimitSeconds?.let { limit ->
                    val remaining = state.timeRemainingSeconds ?: limit
                    StatBlock(title = "Timer", value = "$remaining s")
                }
            }
        }
    }
}

@Composable
private fun StatBlock(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
        Text(title, style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.7f)))
    }
}

@Composable
private fun Keypad(onKey: (String) -> Unit) {
    val keys = listOf(
        listOf("7", "8", "9"),
        listOf("4", "5", "6"),
        listOf("1", "2", "3"),
        listOf("neg", "0", "del")
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        keys.forEach { rowKeys ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                rowKeys.forEach { label ->
                    ElevatedButton(
                        onClick = { onKey(label) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.elevatedButtonColors(containerColor = Color.White.copy(alpha = 0.85f))
                    ) {
                        Text(
                            text = when (label) {
                                "neg" -> "+/-"
                                "del" -> "Del"
                                else -> label
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
        ElevatedButton(
            onClick = { onKey("clear") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.elevatedButtonColors(containerColor = Color.White.copy(alpha = 0.65f))
        ) {
            Text("Clear", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
