package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogData
import com.example.data.DailyTaskEntity
import com.example.data.ProgressionMath
import com.example.data.UnlockedSkillEntity
import com.example.ui.MainUiState
import com.example.ui.components.ObsidianCard
import com.example.ui.components.PenaltyAlertBanner
import com.example.ui.components.PointsPill
import com.example.ui.components.RadialStepGauge
import com.example.ui.components.SystemStatBar
import com.example.ui.components.TagBadge
import com.example.ui.components.WeeklyXpBarChart
import com.example.ui.components.formatComma
import com.example.ui.components.systemVoidGrid
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberDim
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentCyanDim
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.AccentVolt
import com.example.ui.theme.AccentVoltDim
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnAccentVolt
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceHigh
import kotlinx.coroutines.delay

@Composable
fun DashboardScreen(
    uiState: MainUiState,
    onToggleTask: (DailyTaskEntity) -> Unit,
    onAddTask: (title: String, category: String, points: Int) -> Unit,
    onDeleteTask: (Int) -> Unit,
    onAddSteps: (Int) -> Unit,
    onLogUrge: (trigger: String, intensity: Int, usedTimer: Boolean, note: String) -> Unit,
    onOpenSkillDetail: (UnlockedSkillEntity) -> Unit,
    onNavigateToSkills: () -> Unit,
    onNavigateToFoods: () -> Unit,
    onNavigateToFace: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile ?: return
    val (xpInLevel, xpForNext) = ProgressionMath.xpProgressWithinLevel(profile.totalXp, profile.level)
    val xpRatio = (xpInLevel.toFloat() / xpForNext.toFloat()).coerceIn(0f, 1f)
    val requiredSteps = profile.requiredStepsToday
    val stepsRatio = (profile.currentDaySteps.toFloat() / requiredSteps.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)

    // Dynamic Solo Leveling RPG attributes computed from real progress
    val statStr = 10 + (profile.totalTasksCompleted / 2) + uiState.unlockedSkills.size * 2
    val statAgi = 10 + (profile.currentDaySteps / 2000) + profile.currentStreak
    val statSta = 10 + (profile.longestStreak * 2)
    val statInt = 10 + (uiState.unlockedSkills.size * 3) + (uiState.faceScanHistory.size * 2)
    val statSen = 10 + (profile.urgesControlledTotal * 2)

    var showAddTaskDialog by remember { mutableStateOf(false) }
    var showUrgeDialog by remember { mutableStateOf(false) }
    var showCustomStepsDialog by remember { mutableStateOf(false) }
    var showPenaltyExplainDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .systemVoidGrid(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header greeting & points pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hey, ${profile.name}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TagBadge(
                            text = profile.schoolClassOrStatus,
                            color = AccentCyan,
                            background = AccentCyanDim
                        )
                        if (profile.currentStreak > 0) {
                            TagBadge(
                                text = "${profile.currentStreak}d streak",
                                color = AccentAmber,
                                background = AccentAmberDim
                            )
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                PointsPill(points = profile.totalPoints)
            }
        }

        // Solo Leveling inspired STATUS Window
        item {
            ObsidianCard(
                borderColor = AccentVolt,
                headerTitle = "Status",
                headerIcon = Icons.Rounded.TrendingUp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "Name: ${profile.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Level: ${profile.level}  ·  ${ProgressionMath.rankTitle(profile.level)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentCyan
                        )
                        Text(
                            text = "Class: ${profile.schoolClassOrStatus}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ObsidianBg.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text("LVL UP BONUS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "+${ProgressionMath.levelUpPointBonus(profile.level + 1)} PTS",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = AccentAmber
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                SystemStatBar(
                    label = "XP",
                    valueText = "$xpInLevel / $xpForNext",
                    progress = xpRatio,
                    color = AccentVolt
                )
                Spacer(Modifier.height(6.dp))
                SystemStatBar(
                    label = "STEPS",
                    valueText = "${profile.currentDaySteps / 1000}k / ${requiredSteps / 1000}k",
                    progress = stepsRatio,
                    color = if (profile.penaltyStepsDue > 0) AccentCoral else AccentCyan
                )
                Spacer(Modifier.height(6.dp))
                SystemStatBar(
                    label = "FOCUS",
                    valueText = "${uiState.tasksDoneToday} / ${uiState.tasks.size}",
                    progress = if (uiState.tasks.isEmpty()) 0f else uiState.tasksDoneToday.toFloat() / uiState.tasks.size.toFloat(),
                    color = AccentViolet
                )

                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(OutlineSubtle)
                )
                Spacer(Modifier.height(10.dp))

                // Classic 2-Column Solo Leveling Attributes Block
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("STR   $statStr", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text("AGI   $statAgi", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text("STA   $statSta", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("INT   $statInt", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text("SEN   $statSen", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text(
                            text = "FACE  ${uiState.latestFaceScan?.overallScore?.toString() ?: "—"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentViolet,
                            modifier = Modifier.clickable { onNavigateToFace() }
                        )
                    }
                }
            }
        }

        // Penalty Banner if missed day debt exists
        if (profile.penaltyStepsDue > 0) {
            item {
                PenaltyAlertBanner(
                    penaltyStepsDue = profile.penaltyStepsDue,
                    onInfoClick = { showPenaltyExplainDialog = true }
                )
            }
        }

        // Daily Steps Card (Usual + Penalty)
        item {
            val required = profile.requiredStepsToday
            val stepProgress = profile.currentDaySteps.toFloat() / required.toFloat().coerceAtLeast(1f)
            val isPenalty = profile.penaltyStepsDue > 0
            ObsidianCard(
                borderColor = if (isPenalty) AccentCoral.copy(alpha = 0.45f) else OutlineSubtle
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadialStepGauge(
                        progress = stepProgress,
                        isPenaltyActive = isPenalty,
                        centerValue = "${(stepProgress * 100).toInt().coerceAtMost(100)}%",
                        centerLabel = "STEPS"
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.DirectionsWalk,
                                contentDescription = null,
                                tint = if (isPenalty) AccentCoral else AccentVolt,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Daily Steps",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${formatComma(profile.currentDaySteps)} / ${formatComma(required)}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (isPenalty) {
                                "Base ${profile.dailyStepTarget / 1000}k + ${profile.penaltyStepsDue / 1000}k penalty"
                            } else {
                                "Goal reward: +${ProgressionMath.STEP_GOAL_POINTS_BONUS} pts"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isPenalty) AccentCoral else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(500, 1000, 2500).forEach { delta ->
                        OutlinedButton(
                            onClick = { onAddSteps(delta) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, OutlineSubtle),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("add_steps_$delta")
                        ) {
                            Text(
                                text = "+$delta",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isPenalty) AccentCoral else AccentVolt,
                                maxLines = 1
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { showCustomStepsDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, OutlineSubtle),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("add_steps_custom")
                    ) {
                        Text(
                            text = "Custom",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Urge Control Quick Shield Card
        item {
            ObsidianCard(
                borderColor = AccentCyan.copy(alpha = 0.4f),
                containerColor = SurfaceCard
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AccentCyanDim),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Urge Control Shield",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${profile.urgesControlledTotal} total resisted · ${uiState.urgesResistedToday} today",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { showUrgeDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentCyan,
                            contentColor = ObsidianBg
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("urge_control_button")
                    ) {
                        Text("Resist", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Daily Tasks Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Daily Quests",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "${uiState.tasksDoneToday} of ${uiState.tasks.size} completed today",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { showAddTaskDialog = true },
                    modifier = Modifier.testTag("add_task_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(AccentVoltDim),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.cd_add_task),
                            tint = AccentVolt,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Task Items
        items(uiState.tasks, key = { it.id }) { task ->
            DailyTaskRow(
                task = task,
                onToggle = { onToggleTask(task) },
                onDelete = { onDeleteTask(task.id) }
            )
        }

        // Unlocked Skills Carousel
        item {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Unlocked Skills (${uiState.unlockedSkills.size})",
                    style = MaterialTheme.typography.headlineSmall
                )
                TextButton(
                    onClick = onNavigateToSkills,
                    modifier = Modifier.testTag("see_all_skills_button")
                ) {
                    Text("Skill Lab", color = AccentCyan)
                }
            }

            if (uiState.unlockedSkills.isEmpty()) {
                ObsidianCard(borderColor = OutlineSubtle) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "No skills unlocked yet",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Spend points in the Skill Lab to unlock AI tutorials built for your body.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    uiState.unlockedSkills.forEach { skill ->
                        Surface(
                            onClick = { onOpenSkillDetail(skill) },
                            shape = RoundedCornerShape(18.dp),
                            color = SurfaceCard,
                            border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .width(205.dp)
                                .testTag("dashboard_skill_${skill.skillKey}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                TagBadge(
                                    text = skill.category,
                                    color = AccentCyan,
                                    background = AccentCyanDim
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = skill.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${skill.estimatedMinutes} min · Practiced ${skill.practiceCount}×",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Weekly Progress Statistics Card
        item {
            Spacer(Modifier.height(4.dp))
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = AccentVolt,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Weekly XP Progress",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    TextButton(onClick = onNavigateToFoods) {
                        Text("Treat Shop", color = AccentAmber)
                    }
                }
                Spacer(Modifier.height(10.dp))
                WeeklyXpBarChart(activityList = uiState.weeklyActivity)
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMiniTile(
                        label = "Quests Done",
                        value = "${profile.totalTasksCompleted}",
                        color = AccentVolt,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniTile(
                        label = "Urges Won",
                        value = "${profile.urgesControlledTotal}",
                        color = AccentCyan,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniTile(
                        label = "Best Streak",
                        value = "${profile.longestStreak}d",
                        color = AccentAmber,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniTile(
                        label = "Missed",
                        value = "${profile.missedDaysCount}",
                        color = if (profile.missedDaysCount > 0) AccentCoral else AccentViolet,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showAddTaskDialog) {
        AddTaskDialog(
            onDismiss = { showAddTaskDialog = false },
            onAdd = { title, cat, pts ->
                onAddTask(title, cat, pts)
                showAddTaskDialog = false
            }
        )
    }

    if (showUrgeDialog) {
        UrgeControlDialog(
            onDismiss = { showUrgeDialog = false },
            onConfirm = { trigger, intensity, usedTimer, note ->
                onLogUrge(trigger, intensity, usedTimer, note)
                showUrgeDialog = false
            }
        )
    }

    if (showCustomStepsDialog) {
        CustomStepsDialog(
            onDismiss = { showCustomStepsDialog = false },
            onConfirm = { steps ->
                onAddSteps(steps)
                showCustomStepsDialog = false
            }
        )
    }

    if (showPenaltyExplainDialog) {
        AlertDialog(
            onDismissRequest = { showPenaltyExplainDialog = false },
            containerColor = SurfaceCard,
            title = { Text("Missed Day Penalty", color = AccentCoral) },
            text = {
                Text(
                    "Each missed day adds +10,000 penalty steps to your usual goal and removes all unspent points. " +
                        "All unlocked AI skills stay permanently safe! Smash today's combined step target (${formatComma(profile.requiredStepsToday)} steps) to clear the debt.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = { showPenaltyExplainDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentVolt, contentColor = OnAccentVolt)
                ) {
                    Text("Got it")
                }
            }
        )
    }
}

@Composable
private fun DailyTaskRow(
    task: DailyTaskEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (task.isCompletedToday) AccentVoltDim.copy(alpha = 0.45f) else SurfaceCard,
        label = "task_bg"
    )
    val border by animateColorAsState(
        targetValue = if (task.isCompletedToday) AccentVolt.copy(alpha = 0.5f) else OutlineSubtle,
        label = "task_border"
    )

    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_item_${task.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (task.isCompletedToday) AccentVolt else SurfaceHigh),
                contentAlignment = Alignment.Center
            ) {
                if (task.isCompletedToday) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Completed",
                        tint = OnAccentVolt,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        textDecoration = if (task.isCompletedToday) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (task.isCompletedToday) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onBackground
                    }
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TagBadge(
                        text = task.category,
                        color = AccentCyan,
                        background = AccentCyanDim
                    )
                    Text(
                        text = "+${task.pointsReward} pts · +${task.xpReward} XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (task.isCompletedToday) AccentVolt else AccentAmber
                    )
                }
            }
            if (task.isCustom) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_task),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatMiniTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceHigh
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = color,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddTaskDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Fitness") }
    var points by remember { mutableIntStateOf(35) }
    val categories = listOf("Fitness", "Study", "Discipline", "Health", "Mind", "Focus")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = { Text("Add Daily Quest") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task name") },
                    placeholder = { Text("e.g. 50 jump squats") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentVolt,
                        unfocusedBorderColor = OutlineSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Category", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentVoltDim,
                                selectedLabelColor = AccentVolt
                            )
                        )
                    }
                }
                Text("Points Reward", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(20, 35, 50, 75).forEach { pts ->
                        FilterChip(
                            selected = points == pts,
                            onClick = { points = pts },
                            label = { Text("+$pts") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentAmberDim,
                                selectedLabelColor = AccentAmber
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(title, category, points) },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = AccentVolt, contentColor = OnAccentVolt)
            ) {
                Text("Add Quest")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UrgeControlDialog(
    onDismiss: () -> Unit,
    onConfirm: (trigger: String, intensity: Int, usedTimer: Boolean, note: String) -> Unit
) {
    var selectedTrigger by remember { mutableStateOf(CatalogData.urgeTriggers.first()) }
    var intensity by remember { mutableIntStateOf(2) }
    var note by remember { mutableStateOf("") }
    var timerRunning by remember { mutableStateOf(false) }
    var timerCompleted by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(30) }

    LaunchedEffect(timerRunning) {
        if (timerRunning) {
            while (secondsLeft > 0) {
                delay(1000)
                secondsLeft -= 1
            }
            timerRunning = false
            timerCompleted = true
        }
    }

    val expectedPts = (when (intensity) {
        3 -> 65
        2 -> 45
        else -> 30
    }) + (if (timerCompleted) 20 else 0)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = AccentCyan)
                Spacer(Modifier.width(8.dp))
                Text("Conquer an Urge")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Pause, breathe, and claim your discipline points.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Optional 30s Breathe & Hold Focus Timer for +20 bonus pts
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (timerCompleted) AccentVoltDim else AccentCyanDim,
                    border = BorderStroke(1.dp, if (timerCompleted) AccentVolt else AccentCyan.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !timerRunning && !timerCompleted) { timerRunning = true }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (timerCompleted) Icons.Rounded.Check else Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = if (timerCompleted) AccentVolt else AccentCyan
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    timerCompleted -> "30s Breathe Hold Complete! (+20 bonus)"
                                    timerRunning -> "Breathe slowly... ${secondsLeft}s left"
                                    else -> "Tap for 30s Breathe Timer (+20 pts)"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (timerCompleted) AccentVolt else AccentCyan
                            )
                        }
                    }
                }

                Text("What urge did you beat?", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CatalogData.urgeTriggers.forEach { trigger ->
                        FilterChip(
                            selected = selectedTrigger == trigger,
                            onClick = { selectedTrigger = trigger },
                            label = { Text(trigger) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentCyanDim,
                                selectedLabelColor = AccentCyan
                            )
                        )
                    }
                }

                Text("Strength", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1 to "Mild", 2 to "Strong", 3 to "Intense").forEach { (lvl, label) ->
                        FilterChip(
                            selected = intensity == lvl,
                            onClick = { intensity = lvl },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentVoltDim,
                                selectedLabelColor = AccentVolt
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Quick note (optional)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentCyan,
                        unfocusedBorderColor = OutlineSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedTrigger, intensity, timerCompleted, note) },
                colors = ButtonDefaults.buttonColors(containerColor = AccentVolt, contentColor = OnAccentVolt),
                modifier = Modifier.testTag("confirm_urge_button")
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Claim +$expectedPts pts")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun CustomStepsDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val parsed = input.toIntOrNull() ?: 0
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = { Text("Log Steps") },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { if (it.length <= 6) input = it.filter(Char::isDigit) },
                label = { Text("Steps walked") },
                placeholder = { Text("e.g. 4000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentVolt,
                    unfocusedBorderColor = OutlineSubtle
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(parsed) },
                enabled = parsed > 0,
                colors = ButtonDefaults.buttonColors(containerColor = AccentVolt, contentColor = OnAccentVolt)
            ) {
                Text("Add Steps")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
