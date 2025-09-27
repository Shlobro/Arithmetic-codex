package com.example.arithmiticpracticecodex.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.arithmiticpracticecodex.model.GameMode
import com.example.arithmiticpracticecodex.model.Operation
import com.example.arithmiticpracticecodex.ui.state.PracticeUiState
import com.example.arithmiticpracticecodex.ui.theme.ElectricViolet
import com.example.arithmiticpracticecodex.ui.theme.RoyalPurple

@Composable
fun ModeDetailScreen(
    mode: GameMode,
    practiceState: PracticeUiState,
    onUpdateQuestionTarget: (Int) -> Unit,
    onToggleOperation: (Operation) -> Unit,
    onToggleNegatives: () -> Unit,
    onToggleComboTimer: () -> Unit,
    onStart: () -> Unit
) {
    val settings = practiceState.settings
    if (settings == null) {
        Text("Preparing settings...", modifier = Modifier.padding(24.dp))
        return
    }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        ModeBanner(mode)
        SettingsCard(title = "Session pacing") {
            Text("Difficulty scales with your level for this mode.", style = MaterialTheme.typography.bodyMedium)
            Text("Current difficulty: ${settings.difficulty.displayName}", style = MaterialTheme.typography.bodyMedium)
            settings.perQuestionTimeLimitSeconds?.let { perQuestion ->
                Text("Per question limit: ${perQuestion}s", style = MaterialTheme.typography.labelLarge)
            }
            settings.timeLimitSeconds?.let { total ->
                Text("Session timer: ${total}s", style = MaterialTheme.typography.labelLarge)
            }
        }
        SettingsCard(title = "Question target") {
            var sliderValue by remember(settings.questionTarget) { mutableFloatStateOf(settings.questionTarget.toFloat()) }
            Slider(
                value = sliderValue,
                onValueChange = { value ->
                    sliderValue = value
                    onUpdateQuestionTarget(value.toInt())
                },
                valueRange = 5f..200f,
                steps = 195
            )
            Text("${settings.questionTarget} questions", style = MaterialTheme.typography.bodyMedium)
        }
        SettingsCard(title = "Operations focus") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Operation.values().forEach { op ->
                    val selected = settings.operations.contains(op)
                    AssistChip(
                        onClick = { onToggleOperation(op) },
                        label = { Text(op.symbol) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (selected) ElectricViolet else Color.White.copy(alpha = 0.12f),
                            labelColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }
        }
        SettingsCard(title = "Advanced tweaks") {
            SettingToggleRow(
                label = "Allow negatives",
                description = "Unlock questions that dip below zero for deeper fluency.",
                checked = settings.allowNegativeIntermediate,
                onCheckedChange = { onToggleNegatives() }
            )
            SettingToggleRow(
                label = "Combo timer",
                description = "Maintain streaks to boost score multipliers.",
                checked = settings.enableComboTimer,
                onCheckedChange = { onToggleComboTimer() }
            )
            if (mode == GameMode.Survival) {
                Text("Lives per run: ${settings.lives}", style = MaterialTheme.typography.bodySmall)
            }
        }
        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet, contentColor = Color.White)
        ) {
            Text("Launch session")
        }
    }
}

@Composable
private fun ModeBanner(mode: GameMode) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(mode.primaryColor, RoyalPurple.copy(alpha = 0.7f))
                    )
                )
                .padding(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(mode.title, style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.SemiBold))
                Text(mode.description, style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.85f)))
                Text("Recommended play: ${mode.tagline}", style = MaterialTheme.typography.labelLarge.copy(color = Color.White.copy(alpha = 0.75f)))
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = MaterialTheme.colorScheme.run { androidx.compose.material3.CardDefaults.cardColors(containerColor = surface.copy(alpha = 0.88f)) },
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            content()
        }
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
            Text(description, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

