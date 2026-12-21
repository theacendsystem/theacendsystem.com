package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val age: Int,
    val isInSchool: Boolean,
    val schoolClassOrStatus: String,
    val heightCm: Int,
    val weightKg: Int,
    val fitnessLevel: String,
    val goalsCsv: String,
    val currencySymbol: String,
    val isAllowanceUnder18: Boolean,
    val budgetAmount: Int,
    val budgetPeriod: String,
    val totalPoints: Int = 150, // starter points so user can testrewards/skills smoothly
    val totalXp: Int = 0,
    val level: Int = 1,
    val currentStreak: Int = 1,
    val longestStreak: Int = 1,
    val dailyStepTarget: Int = 10000,
    val currentDaySteps: Int = 0,
    val penaltyStepsDue: Int = 0,
    val missedDaysCount: Int = 0,
    val urgesControlledTotal: Int = 0,
    val totalTasksCompleted: Int = 0,
    val lastActiveEpochDay: Long = currentEpochDay(),
    val lastStepGoalClaimedEpochDay: Long = -1L,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val goalsList: List<String>
        get() = goalsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val requiredStepsToday: Int
        get() = dailyStepTarget + penaltyStepsDue
}

@Entity(tableName = "daily_tasks")
data class DailyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String,
    val pointsReward: Int,
    val xpReward: Int,
    val isCompletedToday: Boolean = false,
    val completedDateEpochDay: Long = -1L,
    val isCustom: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "urge_logs")
data class UrgeLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val triggerName: String,
    val intensity: Int, // 1=Mild, 2=Strong, 3=Extreme
    val usedBreathingTimer: Boolean,
    val pointsEarned: Int,
    val xpEarned: Int,
    val note: String = "",
    val epochDay: Long = currentEpochDay(),
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "unlocked_skills",
    indices = [Index(value = ["skillKey"], unique = true)]
)
data class UnlockedSkillEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val skillKey: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val pointsCost: Int,
    val overview: String,
    val bodyFitNote: String,
    val estimatedMinutes: Int,
    val warmupCsv: String,
    val stepsJson: String,
    val progressionTip: String,
    val safetyNote: String,
    val practiceCount: Int = 0,
    val unlockedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "food_purchases")
data class FoodPurchaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val foodKey: String,
    val name: String,
    val category: String,
    val moneyPrice: Int,
    val pointsSpent: Int,
    val currencySymbol: String,
    val epochDay: Long = currentEpochDay(),
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "xp_history")
data class DailyActivityEntity(
    @PrimaryKey val epochDay: Long,
    val xpEarned: Int = 0,
    val pointsEarned: Int = 0,
    val stepsLogged: Int = 0,
    val tasksDone: Int = 0,
    val urgesResisted: Int = 0,
    val wasMissed: Boolean = false
)

@Entity(tableName = "face_scans")
data class FaceScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val imagePath: String,
    val overallScore: Int,
    val potentialScore: Int,
    val rankLabel: String,
    val lightingQuality: String,
    val summary: String,
    val prosJson: String,
    val consJson: String,
    val actionPlanJson: String,
    val tutorialsJson: String,
    val questSuggestionsJson: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L
