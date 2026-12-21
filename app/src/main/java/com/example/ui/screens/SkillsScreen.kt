package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogData
import com.example.data.ProgressionMath
import com.example.data.SkillCatalogItem
import com.example.data.TutorialJsonCodec
import com.example.data.UnlockedSkillEntity
import com.example.ui.MainUiState
import com.example.ui.SkillGenUiState
import com.example.ui.components.ObsidianCard
import com.example.ui.components.PointsPill
import com.example.ui.components.TagBadge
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
fun SkillsScreen(
    uiState: MainUiState,
    skillGenState: SkillGenUiState,
    onBuySkill: (skillKey: String, title: String, category: String, cost: Int) -> Unit,
    onDismissError: () -> Unit,
    onOpenSkillDetail: (UnlockedSkillEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile ?: return
    var selectedCategory by remember { mutableStateOf("All") }
    var customSkillText by remember { mutableStateOf("") }
    var showCustomDialog by remember { mutableStateOf(false) }

    val unlockedKeys = remember(uiState.unlockedSkills) {
        uiState.unlockedSkills.associateBy { it.skillKey }
    }
    val filteredCatalog = remember(selectedCategory) {
        if (selectedCategory == "All") CatalogData.skillCatalog
        else CatalogData.skillCatalog.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.img_skills_banner),
                    contentDescription = stringResource(R.string.cd_skills_hero),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBg.copy(alpha = 0.25f),
                                    ObsidianBg.copy(alpha = 0.72f),
                                    ObsidianBg
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            TagBadge(
                                text = "AI BODY COACH",
                                color = AccentCyan,
                                background = AccentCyanDim
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Skill Lab",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        PointsPill(points = profile.totalPoints)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Tuned for ${profile.age}y · ${profile.heightCm}cm · ${profile.weightKg}kg · ${profile.fitnessLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Custom AI Skill Generator Prompt Card
        item {
            ObsidianCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                borderColor = AccentCyan.copy(alpha = 0.5f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = AccentCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Request Custom AI Skill",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Any move, drill, or routine personalized to your body.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { showCustomDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentCyan,
                            contentColor = ObsidianBg
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("custom_ai_skill_button")
                    ) {
                        Text("Create", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CatalogData.skillCategories.forEach { cat ->
                    val selected = selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentCyanDim,
                            selectedLabelColor = AccentCyan,
                            containerColor = SurfaceCard
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            selectedBorderColor = AccentCyan,
                            borderColor = OutlineSubtle
                        )
                    )
                }
            }
        }

        // Unlocked Skills section (if user owns custom ones not in filtered catalog)
        if (uiState.unlockedSkills.isNotEmpty() && selectedCategory == "All") {
            item {
                Text(
                    text = "Your Unlocked Vault (${uiState.unlockedSkills.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
            }
            items(uiState.unlockedSkills, key = { "unlocked_${it.id}" }) { skill ->
                Surface(
                    onClick = { onOpenSkillDetail(skill) },
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, AccentVolt.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("vault_skill_${skill.skillKey}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AccentVoltDim),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Unlocked",
                                tint = AccentVolt,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(skill.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${skill.category} · ${skill.estimatedMinutes} min · Kept permanently",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Open tutorial",
                            tint = AccentVolt
                        )
                    }
                }
            }
        }

        // Catalog Header
        item {
            Text(
                text = "Available AI Tutorials",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        items(filteredCatalog, key = { it.key }) { item ->
            val unlocked = unlockedKeys[item.key]
            val canAfford = profile.totalPoints >= item.pointsCost
            SkillCatalogCard(
                item = item,
                isUnlocked = unlocked != null,
                canAfford = canAfford,
                onClick = {
                    if (unlocked != null) {
                        onOpenSkillDetail(unlocked)
                    } else {
                        onBuySkill(item.key, item.title, item.category, item.pointsCost)
                    }
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }

    // Loading dialog while Gemini generates personalized body tutorial
    if (skillGenState is SkillGenUiState.Generating) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = SurfaceCard,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        color = AccentCyan,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text("Crafting Your Tutorial")
                }
            },
            text = {
                Text(
                    "Personalizing \"${skillGenState.skillTitle}\" for ${profile.age}y, ${profile.heightCm}cm, ${profile.weightKg}kg (${profile.fitnessLevel}). Saved offline once ready!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {}
        )
    }

    // Real error surfacing dialog with retry (zero points deducted!)
    if (skillGenState is SkillGenUiState.Error) {
        AlertDialog(
            onDismissRequest = onDismissError,
            containerColor = SurfaceCard,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = AccentCoral)
                    Spacer(Modifier.width(8.dp))
                    Text("AI Generation Failed", color = AccentCoral)
                }
            },
            text = {
                Text(skillGenState.message, style = MaterialTheme.typography.bodyMedium)
            },
            confirmButton = {
                Button(
                    onClick = {
                        onBuySkill(
                            skillGenState.skillKey,
                            skillGenState.skillTitle,
                            skillGenState.category,
                            skillGenState.pointsCost
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentVolt, contentColor = OnAccentVolt)
                ) {
                    Text("Retry")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissError) { Text("Close") }
            }
        )
    }

    // Custom AI skill input dialog
    if (showCustomDialog) {
        val customCost = 180
        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            containerColor = SurfaceCard,
            title = { Text("Custom AI Skill Tutorial") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Ask for any bodyweight skill, athletic drill, or flexibility move. Cost: $customCost pts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = customSkillText,
                        onValueChange = { customSkillText = it },
                        label = { Text("Skill name") },
                        placeholder = { Text("e.g. Archer Push-Up, Vertical Jump") },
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
                    onClick = {
                        val trimmed = customSkillText.trim()
                        val key = "custom_${trimmed.lowercase().replace(Regex("[^a-z0-9]+"), "_")}"
                        showCustomDialog = false
                        customSkillText = ""
                        onBuySkill(key, trimmed, "Calisthenics", customCost)
                    },
                    enabled = customSkillText.trim().length >= 3 && profile.totalPoints >= customCost,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = ObsidianBg)
                ) {
                    Text("Generate ($customCost pts)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SkillCatalogCard(
    item: SkillCatalogItem,
    isUnlocked: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(
            1.dp,
            when {
                isUnlocked -> AccentVolt.copy(alpha = 0.5f)
                canAfford -> OutlineSubtle
                else -> OutlineSubtle.copy(alpha = 0.5f)
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("skill_card_${item.key}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TagBadge(
                        text = item.category,
                        color = AccentCyan,
                        background = AccentCyanDim
                    )
                    TagBadge(
                        text = item.difficulty,
                        color = AccentAmber,
                        background = AccentAmberDim
                    )
                }
                if (isUnlocked) {
                    TagBadge(
                        text = "UNLOCKED",
                        color = AccentVolt,
                        background = AccentVoltDim
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (canAfford) Icons.Rounded.Bolt else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (canAfford) AccentVolt else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "${item.pointsCost} pts",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (canAfford) AccentVolt else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = item.shortDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SkillTutorialDetailScreen(
    skill: UnlockedSkillEntity,
    onBack: () -> Unit,
    onLogPractice: (UnlockedSkillEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val warmups = remember(skill.warmupCsv) {
        skill.warmupCsv.split("||").map { it.trim() }.filter { it.isNotEmpty() }
    }
    val steps = remember(skill.stepsJson) {
        TutorialJsonCodec.decodeSteps(skill.stepsJson)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("skill_detail_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = skill.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )
                Text(
                    text = "${skill.category} · ${skill.difficulty} · AI Body Tutorial",
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentCyan
                )
            }
            TagBadge(
                text = "${skill.practiceCount}× done",
                color = AccentVolt,
                background = AccentVoltDim,
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ObsidianCard(borderColor = AccentCyan.copy(alpha = 0.5f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Est. ${skill.estimatedMinutes} min session",
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentCyan
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = skill.overview,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AccentCyanDim
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = skill.bodyFitNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            if (warmups.isNotEmpty()) {
                item {
                    ObsidianCard {
                        Text("Warm-Up", style = MaterialTheme.typography.titleSmall, color = AccentAmber)
                        Spacer(Modifier.height(8.dp))
                        warmups.forEachIndexed { idx, w ->
                            Row(
                                modifier = Modifier.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "${idx + 1}.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AccentAmber,
                                    modifier = Modifier.width(20.dp)
                                )
                                Text(
                                    text = w,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Step-by-Step Progression",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(steps.indices.toList()) { idx ->
                val step = steps[idx]
                ObsidianCard(borderColor = OutlineSubtle) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(AccentVoltDim),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = AccentVolt
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(step.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = step.durationOrReps,
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentVolt
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = step.formCue,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = AccentAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Avoid: ${step.commonMistake}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                ObsidianCard(borderColor = AccentVolt.copy(alpha = 0.4f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = AccentVolt, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Level-Up Plan", style = MaterialTheme.typography.titleSmall, color = AccentVolt)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(skill.progressionTip, style = MaterialTheme.typography.bodySmall)
                }
            }

            item {
                ObsidianCard(containerColor = AccentCoralDim, borderColor = AccentCoral.copy(alpha = 0.4f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = AccentCoral, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Safety Note", style = MaterialTheme.typography.titleSmall, color = AccentCoral)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(skill.safetyNote, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Bottom Practice Action
        Surface(
            color = SurfaceCard,
            border = BorderStroke(1.dp, OutlineSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { onLogPractice(skill) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentVolt, contentColor = OnAccentVolt),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(52.dp)
                    .testTag("log_practice_button")
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Log Practice (+${ProgressionMath.SKILL_PRACTICE_POINTS} pts · +${ProgressionMath.SKILL_PRACTICE_XP} XP)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
