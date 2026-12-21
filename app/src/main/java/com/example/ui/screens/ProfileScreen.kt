package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CatalogData
import com.example.data.ProgressionMath
import com.example.ui.MainUiState
import com.example.ui.components.ObsidianCard
import com.example.ui.components.TagBadge
import com.example.ui.components.formatComma
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberDim
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCoralDim
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentCyanDim
import com.example.ui.theme.AccentVolt
import com.example.ui.theme.AccentVoltDim
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnAccentVolt
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceHigh

@Composable
fun ProfileScreen(
    uiState: MainUiState,
    onUpdateProfile: (
        name: String,
        age: Int,
        isInSchool: Boolean,
        schoolClassOrStatus: String,
        heightCm: Int,
        weightKg: Int,
        fitnessLevel: String,
        goals: List<String>,
        currencySymbol: String,
        isAllowanceUnder18: Boolean,
        budgetAmount: Int,
        budgetPeriod: String,
        dailyStepTarget: Int
    ) -> Unit,
    onSimulateMissedDay: () -> Unit,
    onRedoOnboarding: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile ?: return
    var showEditDialog by remember { mutableStateOf(false) }
    var showSimulatePenaltyConfirm by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Profile", style = MaterialTheme.typography.displaySmall)
                OutlinedButton(
                    onClick = { showEditDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, OutlineSubtle),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("edit_profile_button")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Edit")
                }
            }
        }

        // Identity Card
        item {
            ObsidianCard(borderColor = AccentVolt.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(AccentVoltDim),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = profile.name.take(1).uppercase(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = AccentVolt
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.name, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "${profile.age} yrs · ${profile.schoolClassOrStatus}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TagBadge(
                                text = "LVL ${profile.level} · ${ProgressionMath.rankTitle(profile.level)}",
                                color = AccentVolt,
                                background = AccentVoltDim
                            )
                            TagBadge(
                                text = profile.fitnessLevel,
                                color = AccentCyan,
                                background = AccentCyanDim
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileMetricBox("Height", "${profile.heightCm} cm", Modifier.weight(1f))
                    ProfileMetricBox("Weight", "${profile.weightKg} kg", Modifier.weight(1f))
                    ProfileMetricBox(
                        label = if (profile.isAllowanceUnder18) "Allowance" else "Budget",
                        value = "${profile.currencySymbol}${profile.budgetAmount}/${profile.budgetPeriod.take(2)}",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Goals: ${profile.goalsCsv}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Level Bonus Roadmap
        item {
            ObsidianCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Level Bonus Points", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                val nextLevels = listOf(profile.level + 1, profile.level + 2, profile.level + 3)
                nextLevels.forEach { lvl ->
                    val xpNeeded = ProgressionMath.xpRequiredForLevel(lvl)
                    val bonus = ProgressionMath.levelUpPointBonus(lvl)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Level $lvl · ${ProgressionMath.rankTitle(lvl)}", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${formatComma(xpNeeded)} total XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TagBadge(
                            text = "+$bonus pts",
                            color = AccentAmber,
                            background = AccentAmberDim
                        )
                    }
                }
            }
        }

        // Day Controls & Missed Day Rule Test
        item {
            ObsidianCard(
                containerColor = AccentCoralDim.copy(alpha = 0.7f),
                borderColor = AccentCoral.copy(alpha = 0.45f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AccentCoral, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Iron Rule: Missed Day", style = MaterialTheme.typography.titleMedium, color = AccentCoral)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "If you leave a day inactive, Ascend automatically adds +10,000 penalty steps and resets unspent points to 0. All ${uiState.unlockedSkills.size} unlocked skills stay safe!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { showSimulatePenaltyConfirm = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AccentCoral),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("simulate_missed_day_button")
                ) {
                    Text("Test Missed Day Penalty", color = AccentCoral)
                }
            }
        }

        // Reset Onboarding
        item {
            OutlinedButton(
                onClick = { showResetConfirm = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("redo_onboarding_button")
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(8.dp))
                Text("Reset Data & Redo Onboarding", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (showSimulatePenaltyConfirm) {
        AlertDialog(
            onDismissRequest = { showSimulatePenaltyConfirm = false },
            containerColor = SurfaceCard,
            title = { Text("Apply Missed Day Penalty?", color = AccentCoral) },
            text = {
                Text(
                    "This immediately removes your ${profile.totalPoints} unspent points, adds +10,000 penalty steps to today's target, and keeps all ${uiState.unlockedSkills.size} unlocked skills intact.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSimulatePenaltyConfirm = false
                        onSimulateMissedDay()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCoral, contentColor = ObsidianBg)
                ) {
                    Text("Apply Penalty")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSimulatePenaltyConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = SurfaceCard,
            title = { Text("Reset Everything?") },
            text = {
                Text(
                    "This clears your local Room database profile, tasks, skills, and history and restarts onboarding.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onRedoOnboarding()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCoral, contentColor = ObsidianBg)
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showEditDialog) {
        EditProfileDialog(
            uiState = uiState,
            onDismiss = { showEditDialog = false },
            onSave = { name, age, inSchool, status, h, w, fit, goals, cur, under18, budget, period, steps ->
                onUpdateProfile(name, age, inSchool, status, h, w, fit, goals, cur, under18, budget, period, steps)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun ProfileMetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceHigh
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditProfileDialog(
    uiState: MainUiState,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        age: Int,
        isInSchool: Boolean,
        schoolClassOrStatus: String,
        heightCm: Int,
        weightKg: Int,
        fitnessLevel: String,
        goals: List<String>,
        currencySymbol: String,
        isAllowanceUnder18: Boolean,
        budgetAmount: Int,
        budgetPeriod: String,
        dailyStepTarget: Int
    ) -> Unit
) {
    val p = uiState.profile ?: return
    var name by remember { mutableStateOf(p.name) }
    var ageText by remember { mutableStateOf(p.age.toString()) }
    var schoolStatus by remember { mutableStateOf(p.schoolClassOrStatus) }
    var heightText by remember { mutableStateOf(p.heightCm.toString()) }
    var weightText by remember { mutableStateOf(p.weightKg.toString()) }
    var fitness by remember { mutableStateOf(p.fitnessLevel) }
    var currency by remember { mutableStateOf(p.currencySymbol) }
    var budgetPeriod by remember { mutableStateOf(p.budgetPeriod) }
    var budgetText by remember { mutableStateOf(p.budgetAmount.toString()) }
    var stepTarget by remember { mutableIntStateOf(p.dailyStepTarget) }
    val goals = remember { mutableStateListOf(*p.goalsList.toTypedArray()) }

    val parsedAge = ageText.toIntOrNull()?.coerceIn(10, 90) ?: p.age
    val under18 = parsedAge < 18

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = { Text("Edit Profile") },
        text = {
            LazyColumn(
                modifier = Modifier.height(360.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentVolt, unfocusedBorderColor = OutlineSubtle),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { if (it.length <= 2) ageText = it.filter(Char::isDigit) },
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentVolt, unfocusedBorderColor = OutlineSubtle),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = budgetText,
                            onValueChange = { if (it.length <= 6) budgetText = it.filter(Char::isDigit) },
                            label = { Text(if (under18) "Allowance ($currency)" else "Budget ($currency)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentAmber, unfocusedBorderColor = OutlineSubtle),
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { if (it.length <= 3) heightText = it.filter(Char::isDigit) },
                            label = { Text("Height cm") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentVolt, unfocusedBorderColor = OutlineSubtle),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { if (it.length <= 3) weightText = it.filter(Char::isDigit) },
                            label = { Text("Weight kg") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentVolt, unfocusedBorderColor = OutlineSubtle),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Text("Class / Status", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CatalogData.schoolClassOptions.forEach { opt ->
                            FilterChip(
                                selected = schoolStatus == opt,
                                onClick = { schoolStatus = opt },
                                label = { Text(opt) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentVoltDim, selectedLabelColor = AccentVolt)
                            )
                        }
                    }
                }
                item {
                    Text("Fitness Level", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CatalogData.fitnessLevels.forEach { lvl ->
                            FilterChip(
                                selected = fitness == lvl,
                                onClick = { fitness = lvl },
                                label = { Text(lvl) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentCyanDim, selectedLabelColor = AccentCyan)
                            )
                        }
                    }
                }
                item {
                    Text("Currency & Period", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("₹", "$").forEach { sym ->
                            FilterChip(
                                selected = currency == sym,
                                onClick = { currency = sym },
                                label = { Text(sym) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentAmberDim, selectedLabelColor = AccentAmber)
                            )
                        }
                        listOf("Weekly", "Monthly").forEach { per ->
                            FilterChip(
                                selected = budgetPeriod == per,
                                onClick = { budgetPeriod = per },
                                label = { Text(per) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentAmberDim, selectedLabelColor = AccentAmber)
                            )
                        }
                    }
                }
                item {
                    Text("Usual Daily Steps", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(6000, 8000, 10000, 12000).forEach { target ->
                            FilterChip(
                                selected = stepTarget == target,
                                onClick = { stepTarget = target },
                                label = { Text("${target / 1000}k") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentVoltDim, selectedLabelColor = AccentVolt)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name.trim().ifEmpty { p.name },
                        parsedAge,
                        schoolStatus != "Not in school",
                        schoolStatus,
                        heightText.toIntOrNull()?.coerceIn(100, 230) ?: p.heightCm,
                        weightText.toIntOrNull()?.coerceIn(25, 220) ?: p.weightKg,
                        fitness,
                        goals.toList().ifEmpty { p.goalsList },
                        currency,
                        under18,
                        budgetText.toIntOrNull()?.coerceAtLeast(0) ?: p.budgetAmount,
                        budgetPeriod,
                        stepTarget
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentVolt, contentColor = OnAccentVolt)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
