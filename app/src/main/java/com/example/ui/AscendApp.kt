package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FaceRetouchingNatural
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.UnlockedSkillEntity
import com.example.ui.components.formatComma
import com.example.ui.components.systemVoidGrid
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FaceMaxingScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SkillTutorialDetailScreen
import com.example.ui.screens.SkillsScreen
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentVolt
import com.example.ui.theme.AccentVoltDim
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnAccentVolt
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceLowest
import com.example.ui.theme.TextMuted

enum class AscendTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", R.string.nav_dashboard, Icons.Rounded.Home, Icons.Outlined.Home),
    FACE("face", R.string.nav_face, Icons.Rounded.FaceRetouchingNatural, Icons.Outlined.FaceRetouchingNatural),
    SKILLS("skills", R.string.nav_skills, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    FOODS("foods", R.string.nav_rewards, Icons.Rounded.Fastfood, Icons.Outlined.Fastfood),
    PROFILE("profile", R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person)
}

@Composable
fun AscendApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val skillGenState by viewModel.skillGenState.collectAsStateWithLifecycle()
    val faceScanState by viewModel.faceScanState.collectAsStateWithLifecycle()
    val newlyUnlockedSkill by viewModel.newlyUnlockedSkill.collectAsStateWithLifecycle()
    val levelUpEvent by viewModel.levelUpEvent.collectAsStateWithLifecycle()
    val penaltyEvent by viewModel.penaltyReportEvent.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by remember { mutableStateOf(AscendTab.HOME) }
    var openSkillDetail by remember { mutableStateOf<UnlockedSkillEntity?>(null) }

    val liveSkillDetail = openSkillDetail?.let { detail ->
        uiState.unlockedSkills.firstOrNull { it.skillKey == detail.skillKey } ?: detail
    }

    LaunchedEffect(newlyUnlockedSkill) {
        if (newlyUnlockedSkill != null) {
            openSkillDetail = newlyUnlockedSkill
            viewModel.consumeNewlyUnlockedSkill()
        }
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    when {
        uiState.isLoading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBg)
                    .systemVoidGrid(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AccentVolt)
            }
        }

        uiState.profile == null -> {
            OnboardingScreen(
                onComplete = { name, age, inSchool, status, h, w, fit, goals, cur, under18, budget, period, steps, faceBitmap ->
                    viewModel.completeOnboarding(
                        name = name,
                        age = age,
                        isInSchool = inSchool,
                        schoolClassOrStatus = status,
                        heightCm = h,
                        weightKg = w,
                        fitnessLevel = fit,
                        goals = goals,
                        currencySymbol = cur,
                        isAllowanceUnder18 = under18,
                        budgetAmount = budget,
                        budgetPeriod = period,
                        dailyStepTarget = steps,
                        onboardingFaceBitmap = faceBitmap,
                        appContext = context.applicationContext
                    )
                    if (faceBitmap != null) {
                        currentTab = AscendTab.FACE
                    }
                }
            )
        }

        else -> {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 600.dp

                Scaffold(
                    containerColor = ObsidianBg,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = SurfaceCard,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                actionColor = AccentCyan
                            )
                        }
                    },
                    bottomBar = {
                        if (!isWideScreen && liveSkillDetail == null) {
                            NavigationBar(
                                containerColor = SurfaceLowest,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                AscendTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(tab.labelRes),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = AccentCyan,
                                            selectedTextColor = AccentCyan,
                                            indicatorColor = AccentVoltDim,
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianBg)
                            .systemVoidGrid()
                            .padding(innerPadding)
                    ) {
                        if (isWideScreen && liveSkillDetail == null) {
                            NavigationRail(
                                containerColor = SurfaceLowest,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(Modifier.height(16.dp))
                                AscendTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(tab.labelRes)) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = AccentCyan,
                                            selectedTextColor = AccentCyan,
                                            indicatorColor = AccentVoltDim,
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted
                                        ),
                                        modifier = Modifier.testTag("rail_${tab.route}")
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            if (liveSkillDetail != null) {
                                SkillTutorialDetailScreen(
                                    skill = liveSkillDetail,
                                    onBack = { openSkillDetail = null },
                                    onLogPractice = viewModel::practiceSkill
                                )
                            } else {
                                Crossfade(targetState = currentTab, label = "tab_fade") { tab ->
                                    when (tab) {
                                        AscendTab.HOME -> DashboardScreen(
                                            uiState = uiState,
                                            onToggleTask = viewModel::toggleTask,
                                            onAddTask = viewModel::addCustomTask,
                                            onDeleteTask = viewModel::deleteTask,
                                            onAddSteps = viewModel::addSteps,
                                            onLogUrge = viewModel::logUrgeControlled,
                                            onOpenSkillDetail = { openSkillDetail = it },
                                            onNavigateToSkills = { currentTab = AscendTab.SKILLS },
                                            onNavigateToFoods = { currentTab = AscendTab.FOODS },
                                            onNavigateToFace = { currentTab = AscendTab.FACE }
                                        )

                                        AscendTab.FACE -> FaceMaxingScreen(
                                            uiState = uiState,
                                            faceScanState = faceScanState,
                                            onAnalyzeUri = { uri -> viewModel.analyzeFaceFromUri(context, uri) },
                                            onDismissError = viewModel::dismissFaceScanError,
                                            onLogRoutineDone = viewModel::logFaceRoutineComplete,
                                            onAddSuggestedQuest = { questTitle ->
                                                viewModel.addCustomTask(questTitle, "Glow-Up", 35)
                                            }
                                        )

                                        AscendTab.SKILLS -> SkillsScreen(
                                            uiState = uiState,
                                            skillGenState = skillGenState,
                                            onBuySkill = viewModel::buyAndGenerateSkillTutorial,
                                            onDismissError = viewModel::dismissSkillError,
                                            onOpenSkillDetail = { openSkillDetail = it }
                                        )

                                        AscendTab.FOODS -> RewardsScreen(
                                            uiState = uiState,
                                            onPurchaseFood = viewModel::purchaseFood
                                        )

                                        AscendTab.PROFILE -> ProfileScreen(
                                            uiState = uiState,
                                            onUpdateProfile = viewModel::updateProfile,
                                            onSimulateMissedDay = viewModel::simulateMissedDay,
                                            onRedoOnboarding = viewModel::resetForNewOnboarding
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Level-Up Celebration System Notification
    levelUpEvent?.let { evt ->
        AlertDialog(
            onDismissRequest = viewModel::dismissLevelUp,
            containerColor = SurfaceCard,
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = AccentAmber,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("[ LEVEL UP! LVL ${evt.newLevel} ]", color = AccentCyan)
                }
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Rank Ascended: ${evt.rankTitle}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "+${evt.bonusPointsAwarded} bonus points awarded.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AccentAmber
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = viewModel::dismissLevelUp,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentVolt, contentColor = OnAccentVolt)
                ) {
                    Text("Accept")
                }
            }
        )
    }

    // Penalty Quest System Notification
    penaltyEvent?.let { report ->
        AlertDialog(
            onDismissRequest = viewModel::dismissPenaltyReport,
            containerColor = SurfaceCard,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AccentCoral)
                    Spacer(Modifier.width(8.dp))
                    Text("[ PENALTY QUEST ]", color = AccentCoral)
                }
            },
            text = {
                Column {
                    Text(
                        text = "${report.missedDays} missed day${if (report.missedDays > 1) "s" else ""} detected.",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "• +${formatComma(report.stepsAdded)} penalty steps added\n" +
                            "• New step target: ${formatComma(report.newTotalStepsTarget)} steps\n" +
                            "• ${report.pointsRemoved} unspent points removed (reset to 0)\n" +
                            "• ${report.skillsKeptCount} unlocked AI skill${if (report.skillsKeptCount == 1) "" else "s"} kept SAFE",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = viewModel::dismissPenaltyReport,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCoral, contentColor = ObsidianBg)
                ) {
                    Text("Accept Penalty")
                }
            }
        )
    }
}
