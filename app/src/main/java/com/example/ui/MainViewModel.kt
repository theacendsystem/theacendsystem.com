package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AiFaceRepository
import com.example.data.AiSkillRepository
import com.example.data.AscendRepository
import com.example.data.DailyActivityEntity
import com.example.data.DailyTaskEntity
import com.example.data.FaceScanEntity
import com.example.data.FoodCatalogItem
import com.example.data.FoodPurchaseEntity
import com.example.data.LevelUpResult
import com.example.data.MissedDayPenaltyReport
import com.example.data.ProgressionMath
import com.example.data.UnlockedSkillEntity
import com.example.data.UrgeLogEntity
import com.example.data.UserProfileEntity
import com.example.data.currentEpochDay
import com.example.data.loadAndSaveFaceBitmap
import com.example.data.saveRawFaceBitmap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "MainViewModel"

sealed interface SkillGenUiState {
    data object Idle : SkillGenUiState
    data class Generating(val skillTitle: String) : SkillGenUiState
    data class Error(
        val message: String,
        val skillKey: String,
        val skillTitle: String,
        val category: String,
        val pointsCost: Int
    ) : SkillGenUiState
}

sealed interface FaceScanUiState {
    data object Idle : FaceScanUiState
    data object Analyzing : FaceScanUiState
    data class Error(val message: String) : FaceScanUiState
}

data class MainUiState(
    val isLoading: Boolean = true,
    val profile: UserProfileEntity? = null,
    val tasks: List<DailyTaskEntity> = emptyList(),
    val urgeLogs: List<UrgeLogEntity> = emptyList(),
    val unlockedSkills: List<UnlockedSkillEntity> = emptyList(),
    val foodPurchases: List<FoodPurchaseEntity> = emptyList(),
    val weeklyActivity: List<DailyActivityEntity> = emptyList(),
    val latestFaceScan: FaceScanEntity? = null,
    val faceScanHistory: List<FaceScanEntity> = emptyList()
) {
    val budgetSpentInCurrentPeriod: Int
        get() {
            val p = profile ?: return 0
            val windowDays = if (p.budgetPeriod == "Monthly") 30L else 7L
            val cutoff = currentEpochDay() - (windowDays - 1L)
            return foodPurchases.filter { it.epochDay >= cutoff }.sumOf { it.moneyPrice }
        }

    val remainingBudget: Int
        get() = ((profile?.budgetAmount ?: 0) - budgetSpentInCurrentPeriod).coerceAtLeast(0)

    val tasksDoneToday: Int
        get() = tasks.count { it.isCompletedToday }

    val urgesResistedToday: Int
        get() {
            val today = currentEpochDay()
            return urgeLogs.count { it.epochDay == today }
        }
}

class MainViewModel(
    private val repository: AscendRepository,
    private val aiSkillRepository: AiSkillRepository,
    private val aiFaceRepository: AiFaceRepository
) : ViewModel() {

    private val _isLoaded = MutableStateFlow(false)
    private val _skillGenState = MutableStateFlow<SkillGenUiState>(SkillGenUiState.Idle)
    val skillGenState: StateFlow<SkillGenUiState> = _skillGenState

    private val _faceScanState = MutableStateFlow<FaceScanUiState>(FaceScanUiState.Idle)
    val faceScanState: StateFlow<FaceScanUiState> = _faceScanState

    private val _newlyUnlockedSkill = MutableStateFlow<UnlockedSkillEntity?>(null)
    val newlyUnlockedSkill: StateFlow<UnlockedSkillEntity?> = _newlyUnlockedSkill

    private val _levelUpEvent = MutableStateFlow<LevelUpResult?>(null)
    val levelUpEvent: StateFlow<LevelUpResult?> = _levelUpEvent

    private val _penaltyReportEvent = MutableStateFlow<MissedDayPenaltyReport?>(null)
    val penaltyReportEvent: StateFlow<MissedDayPenaltyReport?> = _penaltyReportEvent

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    private val coreDataFlow = combine(
        repository.profile,
        repository.tasks,
        repository.urgeLogs,
        repository.unlockedSkills,
        repository.foodPurchases
    ) { profile, tasks, urges, skills, foods ->
        CoreBundle(profile, tasks, urges, skills, foods)
    }

    private val faceDataFlow = combine(
        repository.latestFaceScan,
        repository.faceScanHistory
    ) { latest, history -> latest to history }

    val uiState: StateFlow<MainUiState> = combine(
        _isLoaded,
        coreDataFlow,
        repository.recentActivity(7),
        faceDataFlow
    ) { loaded, bundle, activity, (latestFace, faceHistory) ->
        MainUiState(
            isLoading = !loaded,
            profile = bundle.profile,
            tasks = bundle.tasks,
            urgeLogs = bundle.urges,
            unlockedSkills = bundle.skills,
            foodPurchases = bundle.foods,
            weeklyActivity = activity,
            latestFaceScan = latestFace,
            faceScanHistory = faceHistory
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            val penalty = repository.evaluateDayRollover()
            if (penalty != null) {
                _penaltyReportEvent.value = penalty
            }
            repository.profile.first()
            _isLoaded.value = true
        }
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun dismissLevelUp() {
        _levelUpEvent.value = null
    }

    fun dismissPenaltyReport() {
        _penaltyReportEvent.value = null
    }

    fun consumeNewlyUnlockedSkill() {
        _newlyUnlockedSkill.value = null
    }

    fun dismissSkillError() {
        _skillGenState.value = SkillGenUiState.Idle
    }

    fun dismissFaceScanError() {
        _faceScanState.value = FaceScanUiState.Idle
    }

    fun completeOnboarding(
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
        dailyStepTarget: Int,
        onboardingFaceBitmap: Bitmap? = null,
        appContext: Context? = null
    ) {
        viewModelScope.launch {
            repository.saveOnboardingProfile(
                name = name,
                age = age,
                isInSchool = isInSchool,
                schoolClassOrStatus = schoolClassOrStatus,
                heightCm = heightCm,
                weightKg = weightKg,
                fitnessLevel = fitnessLevel,
                goals = goals,
                currencySymbol = currencySymbol,
                isAllowanceUnder18 = isAllowanceUnder18,
                budgetAmount = budgetAmount,
                budgetPeriod = budgetPeriod,
                dailyStepTarget = dailyStepTarget
            )
            if (onboardingFaceBitmap != null && appContext != null) {
                _snackbarMessage.value = "[ SYSTEM ] Awakened! Analyzing your Face Scan..."
                analyzeFaceFromBitmap(appContext, onboardingFaceBitmap, age, goals.joinToString(", "))
            } else {
                _snackbarMessage.value = "[ SYSTEM ] Player Awakened! +160 starter points."
            }
        }
    }

    fun analyzeFaceFromUri(context: Context, uri: Uri) {
        if (_faceScanState.value is FaceScanUiState.Analyzing) return
        viewModelScope.launch {
            _faceScanState.value = FaceScanUiState.Analyzing
            val pair = loadAndSaveFaceBitmap(context, uri)
            if (pair == null) {
                _faceScanState.value = FaceScanUiState.Error("Could not read that image. Please pick a clear JPG or PNG photo.")
                return@launch
            }
            val (bitmap, savedPath) = pair
            runFaceAnalysis(bitmap, savedPath, uiState.value.profile?.age, uiState.value.profile?.goalsCsv.orEmpty())
        }
    }

    fun analyzeFaceFromBitmap(context: Context, bitmap: Bitmap, ageOverride: Int? = null, goalsOverride: String? = null) {
        if (_faceScanState.value is FaceScanUiState.Analyzing) return
        viewModelScope.launch {
            _faceScanState.value = FaceScanUiState.Analyzing
            val pair = saveRawFaceBitmap(context, bitmap)
            if (pair == null) {
                _faceScanState.value = FaceScanUiState.Error("Could not save captured photo. Please try again.")
                return@launch
            }
            val (scaled, savedPath) = pair
            runFaceAnalysis(
                scaled,
                savedPath,
                ageOverride ?: uiState.value.profile?.age,
                goalsOverride ?: uiState.value.profile?.goalsCsv.orEmpty()
            )
        }
    }

    private suspend fun runFaceAnalysis(bitmap: Bitmap, savedPath: String, age: Int?, goals: String) {
        try {
            val result = aiFaceRepository.analyzeFace(bitmap, age, goals)
            val levelUp = repository.saveFaceScan(savedPath, result)
            _faceScanState.value = FaceScanUiState.Idle
            _snackbarMessage.value = "[ FACE SCAN COMPLETE ] Rank: ${result.rankLabel} (+40 pts · +60 XP)"
            if (levelUp != null) {
                _levelUpEvent.value = levelUp
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Face scan timed out", e)
            _faceScanState.value = FaceScanUiState.Error("System scanner timed out. Please retry with good lighting.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Face scan failed", e)
            _faceScanState.value = FaceScanUiState.Error(
                e.localizedMessage ?: "Face scan failed. Check your connection and retry."
            )
        }
    }

    fun logFaceRoutineComplete() {
        viewModelScope.launch {
            val levelUp = repository.logFaceRoutineDone()
            _snackbarMessage.value = "[ GLOW-UP LOGGED ] +${ProgressionMath.FACE_ROUTINE_POINTS} pts · +${ProgressionMath.FACE_ROUTINE_XP} XP"
            if (levelUp != null) {
                _levelUpEvent.value = levelUp
            }
        }
    }

    fun updateProfile(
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
    ) {
        viewModelScope.launch {
            repository.updateProfileDetails(
                name = name,
                age = age,
                isInSchool = isInSchool,
                schoolClassOrStatus = schoolClassOrStatus,
                heightCm = heightCm,
                weightKg = weightKg,
                fitnessLevel = fitnessLevel,
                goals = goals,
                currencySymbol = currencySymbol,
                isAllowanceUnder18 = isAllowanceUnder18,
                budgetAmount = budgetAmount,
                budgetPeriod = budgetPeriod,
                dailyStepTarget = dailyStepTarget
            )
            _snackbarMessage.value = "[ SYSTEM ] Status profile updated."
        }
    }

    fun toggleTask(task: DailyTaskEntity) {
        viewModelScope.launch {
            val levelUp = repository.toggleTask(task)
            if (!task.isCompletedToday) {
                _snackbarMessage.value = "[ QUEST CLEAR ] +${task.pointsReward} pts · +${task.xpReward} XP"
            }
            if (levelUp != null) {
                _levelUpEvent.value = levelUp
            }
        }
    }

    fun addCustomTask(title: String, category: String, points: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addCustomTask(title, category, points, (points * 1.35f).toInt())
            _snackbarMessage.value = "[ SYSTEM ] Added to Daily Quests."
        }
    }

    fun deleteTask(taskId: Int) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    fun addSteps(steps: Int) {
        if (steps <= 0) return
        viewModelScope.launch {
            val (goalMetOrCleared, levelUp) = repository.addSteps(steps)
            if (goalMetOrCleared) {
                _snackbarMessage.value = "[ QUEST COMPLETE ] Step target smashed! Bonus claimed."
            } else {
                _snackbarMessage.value = "+$steps steps recorded."
            }
            if (levelUp != null) {
                _levelUpEvent.value = levelUp
            }
        }
    }

    fun logUrgeControlled(
        triggerName: String,
        intensity: Int,
        usedBreathingTimer: Boolean,
        note: String
    ) {
        viewModelScope.launch {
            val levelUp = repository.logUrgeControlled(
                triggerName = triggerName,
                intensity = intensity,
                usedBreathingTimer = usedBreathingTimer,
                note = note
            )
            val earned = (when (intensity) {
                3 -> 65
                2 -> 45
                else -> 30
            }) + (if (usedBreathingTimer) 20 else 0)
            _snackbarMessage.value = "[ URGE CONQUERED ] +$earned pts earned."
            if (levelUp != null) {
                _levelUpEvent.value = levelUp
            }
        }
    }

    fun buyAndGenerateSkillTutorial(
        skillKey: String,
        skillTitle: String,
        category: String,
        pointsCost: Int
    ) {
        val currentProfile = uiState.value.profile ?: return
        if (uiState.value.unlockedSkills.any { it.skillKey == skillKey }) {
            _snackbarMessage.value = "Skill already unlocked: $skillTitle"
            return
        }
        if (currentProfile.totalPoints < pointsCost) {
            _snackbarMessage.value = "Need ${pointsCost - currentProfile.totalPoints} more points."
            return
        }
        if (_skillGenState.value is SkillGenUiState.Generating) return

        viewModelScope.launch {
            _skillGenState.value = SkillGenUiState.Generating(skillTitle)
            try {
                val tutorial = aiSkillRepository.generatePersonalizedTutorial(
                    skillTitle = skillTitle,
                    requestedCategory = category,
                    profile = currentProfile
                )
                val levelUp = repository.saveUnlockedSkill(
                    skillKey = skillKey,
                    pointsCost = pointsCost,
                    tutorial = tutorial
                )
                _skillGenState.value = SkillGenUiState.Idle
                val saved = uiState.value.unlockedSkills.firstOrNull { it.skillKey == skillKey }
                    ?: repository.unlockedSkills.first().firstOrNull { it.skillKey == skillKey }
                _newlyUnlockedSkill.value = saved
                _snackbarMessage.value = "[ SKILL ACQUIRED ] ${tutorial.title}"
                if (levelUp != null) {
                    _levelUpEvent.value = levelUp
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI skill tutorial generation timed out", e)
                _skillGenState.value = SkillGenUiState.Error(
                    message = "System AI timed out. No points were deducted. Please try again.",
                    skillKey = skillKey,
                    skillTitle = skillTitle,
                    category = category,
                    pointsCost = pointsCost
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI skill tutorial generation failed", e)
                _skillGenState.value = SkillGenUiState.Error(
                    message = e.localizedMessage
                        ?: "Could not generate tutorial. No points were deducted.",
                    skillKey = skillKey,
                    skillTitle = skillTitle,
                    category = category,
                    pointsCost = pointsCost
                )
            }
        }
    }

    fun practiceSkill(skill: UnlockedSkillEntity) {
        viewModelScope.launch {
            val levelUp = repository.practiceUnlockedSkill(skill)
            _snackbarMessage.value = "[ SKILL XP ] +${ProgressionMath.SKILL_PRACTICE_POINTS} pts · +${ProgressionMath.SKILL_PRACTICE_XP} XP"
            if (levelUp != null) {
                _levelUpEvent.value = levelUp
            }
        }
    }

    fun purchaseFood(item: FoodCatalogItem) {
        viewModelScope.launch {
            val success = repository.purchaseFoodReward(item)
            if (success) {
                _snackbarMessage.value = "[ ITEM ACQUIRED ] ${item.name} voucher unlocked!"
            } else {
                _snackbarMessage.value = "Not enough points for ${item.name}."
            }
        }
    }

    fun simulateMissedDay() {
        viewModelScope.launch {
            val report = repository.simulateMissedDayPenalty()
            if (report != null) {
                _penaltyReportEvent.value = report
            }
        }
    }

    fun resetForNewOnboarding() {
        viewModelScope.launch {
            repository.resetAllForNewOnboarding()
            _snackbarMessage.value = "[ SYSTEM ] Player data reset."
        }
    }

    private data class CoreBundle(
        val profile: UserProfileEntity?,
        val tasks: List<DailyTaskEntity>,
        val urges: List<UrgeLogEntity>,
        val skills: List<UnlockedSkillEntity>,
        val foods: List<FoodPurchaseEntity>
    )

    class Factory(
        private val repository: AscendRepository,
        private val aiSkillRepository: AiSkillRepository,
        private val aiFaceRepository: AiFaceRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, aiSkillRepository, aiFaceRepository) as T
        }
    }
}
