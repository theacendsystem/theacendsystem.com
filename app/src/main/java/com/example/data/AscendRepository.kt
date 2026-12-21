package com.example.data

import kotlinx.coroutines.flow.Flow

data class LevelUpResult(
    val newLevel: Int,
    val rankTitle: String,
    val bonusPointsAwarded: Int
)

data class MissedDayPenaltyReport(
    val missedDays: Int,
    val stepsAdded: Int,
    val pointsRemoved: Int,
    val skillsKeptCount: Int,
    val newTotalStepsTarget: Int
)

class AscendRepository(private val dao: AppDao) {
    val profile: Flow<UserProfileEntity?> = dao.observeProfile()
    val tasks: Flow<List<DailyTaskEntity>> = dao.observeTasks()
    val urgeLogs: Flow<List<UrgeLogEntity>> = dao.observeUrgeLogs()
    val unlockedSkills: Flow<List<UnlockedSkillEntity>> = dao.observeUnlockedSkills()
    val foodPurchases: Flow<List<FoodPurchaseEntity>> = dao.observeFoodPurchases()
    val latestFaceScan: Flow<FaceScanEntity?> = dao.observeLatestFaceScan()
    val faceScanHistory: Flow<List<FaceScanEntity>> = dao.observeFaceScanHistory()

    fun recentActivity(days: Int = 7): Flow<List<DailyActivityEntity>> =
        dao.observeActivitySince(currentEpochDay() - (days - 1))

    suspend fun saveOnboardingProfile(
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
        val today = currentEpochDay()
        val profile = UserProfileEntity(
            id = 1,
            name = name.trim(),
            age = age,
            isInSchool = isInSchool,
            schoolClassOrStatus = schoolClassOrStatus,
            heightCm = heightCm,
            weightKg = weightKg,
            fitnessLevel = fitnessLevel,
            goalsCsv = goals.joinToString(", "),
            currencySymbol = currencySymbol,
            isAllowanceUnder18 = isAllowanceUnder18,
            budgetAmount = budgetAmount,
            budgetPeriod = budgetPeriod,
            totalPoints = 160,
            totalXp = 0,
            level = 1,
            currentStreak = 1,
            longestStreak = 1,
            dailyStepTarget = dailyStepTarget,
            currentDaySteps = 0,
            penaltyStepsDue = 0,
            missedDaysCount = 0,
            lastActiveEpochDay = today
        )
        dao.clearTasks()
        dao.upsertProfile(profile)
        dao.insertTasks(CatalogData.defaultTasksForProfile(isInSchool, goals))
        dao.upsertActivity(DailyActivityEntity(epochDay = today))
    }

    suspend fun updateProfileDetails(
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
        val existing = dao.getProfileOnce() ?: return
        dao.updateProfile(
            existing.copy(
                name = name.trim(),
                age = age,
                isInSchool = isInSchool,
                schoolClassOrStatus = schoolClassOrStatus,
                heightCm = heightCm,
                weightKg = weightKg,
                fitnessLevel = fitnessLevel,
                goalsCsv = goals.joinToString(", "),
                currencySymbol = currencySymbol,
                isAllowanceUnder18 = isAllowanceUnder18,
                budgetAmount = budgetAmount,
                budgetPeriod = budgetPeriod,
                dailyStepTarget = dailyStepTarget
            )
        )
    }

    /**
     * Checks date rollover whenever app launches or resumes.
     * - If 1 day passed: fresh day, streak continues (+1 if yesterday was active).
     * - If >1 day passed (missed day(s)!): adds +10,000 penalty steps per missed day
     *   and removes ALL unspent points, while preserving ALL unlocked skills.
     */
    suspend fun evaluateDayRollover(): MissedDayPenaltyReport? {
        val profile = dao.getProfileOnce() ?: return null
        val today = currentEpochDay()
        val gap = today - profile.lastActiveEpochDay
        if (gap <= 0L) return null

        // Reset daily task checkmarks for the new day
        val existingTasks = dao.getTasksOnce()
        existingTasks.forEach { task ->
            if (task.isCompletedToday && task.completedDateEpochDay < today) {
                dao.updateTask(task.copy(isCompletedToday = false))
            }
        }

        return if (gap == 1L) {
            val newStreak = profile.currentStreak + 1
            dao.updateProfile(
                profile.copy(
                    lastActiveEpochDay = today,
                    currentDaySteps = 0,
                    currentStreak = newStreak,
                    longestStreak = maxOf(profile.longestStreak, newStreak)
                )
            )
            null
        } else {
            val missedDays = (gap - 1L).toInt().coerceAtLeast(1)
            applyMissedDayPenaltyInternal(profile, missedDays, today)
        }
    }

    /** Explicit simulation helper so the user can test/preview the missed-day penalty rule immediately. */
    suspend fun simulateMissedDayPenalty(): MissedDayPenaltyReport? {
        val profile = dao.getProfileOnce() ?: return null
        val today = currentEpochDay()
        return applyMissedDayPenaltyInternal(profile, missedDays = 1, today = today)
    }

    private suspend fun applyMissedDayPenaltyInternal(
        profile: UserProfileEntity,
        missedDays: Int,
        today: Long
    ): MissedDayPenaltyReport {
        val stepsAdded = missedDays * ProgressionMath.PENALTY_STEPS_PER_MISSED_DAY
        val pointsRemoved = profile.totalPoints
        val skillsCount = getUnlockedSkillCount()

        val newPenaltyTotal = profile.penaltyStepsDue + stepsAdded
        val updated = profile.copy(
            totalPoints = 0, // Every unspent point is removed! Skills remain untouched.
            penaltyStepsDue = newPenaltyTotal,
            currentDaySteps = 0,
            currentStreak = 0,
            missedDaysCount = profile.missedDaysCount + missedDays,
            lastActiveEpochDay = today
        )
        dao.updateProfile(updated)

        // Reset today's tasks to unchecked for a fresh redemption grind
        val tasks = dao.getTasksOnce()
        tasks.forEach { task ->
            if (task.isCompletedToday) {
                dao.updateTask(task.copy(isCompletedToday = false))
            }
        }

        val dayActivity = dao.getActivityForDay(today) ?: DailyActivityEntity(epochDay = today)
        dao.upsertActivity(dayActivity.copy(wasMissed = true))

        return MissedDayPenaltyReport(
            missedDays = missedDays,
            stepsAdded = stepsAdded,
            pointsRemoved = pointsRemoved,
            skillsKeptCount = skillsCount,
            newTotalStepsTarget = updated.requiredStepsToday
        )
    }

    private suspend fun getUnlockedSkillCount(): Int = dao.getUnlockedSkillsCount()

    suspend fun toggleTask(task: DailyTaskEntity): LevelUpResult? {
        val profile = dao.getProfileOnce() ?: return null
        val today = currentEpochDay()
        val nowCompleted = !task.isCompletedToday
        dao.updateTask(
            task.copy(
                isCompletedToday = nowCompleted,
                completedDateEpochDay = if (nowCompleted) today else -1L
            )
        )

        val deltaPts = if (nowCompleted) task.pointsReward else -task.pointsReward
        val deltaXp = if (nowCompleted) task.xpReward else -task.xpReward
        val deltaTasks = if (nowCompleted) 1 else -1

        return grantReward(
            profile = profile.copy(
                totalTasksCompleted = (profile.totalTasksCompleted + deltaTasks).coerceAtLeast(0),
                currentStreak = if (nowCompleted && profile.currentStreak == 0) 1 else profile.currentStreak
            ),
            pointsDelta = deltaPts,
            xpDelta = deltaXp,
            tasksDelta = deltaTasks,
            stepsDelta = 0,
            urgesDelta = 0
        )
    }

    suspend fun addCustomTask(title: String, category: String, points: Int, xp: Int) {
        dao.insertTask(
            DailyTaskEntity(
                title = title.trim(),
                category = category,
                pointsReward = points.coerceIn(10, 150),
                xpReward = xp.coerceIn(15, 200),
                isCustom = true
            )
        )
    }

    suspend fun deleteTask(taskId: Int) {
        dao.deleteTaskById(taskId)
    }

    suspend fun logUrgeControlled(
        triggerName: String,
        intensity: Int,
        usedBreathingTimer: Boolean,
        note: String
    ): LevelUpResult? {
        val profile = dao.getProfileOnce() ?: return null
        val basePts = when (intensity) {
            3 -> 65
            2 -> 45
            else -> 30
        }
        val timerBonus = if (usedBreathingTimer) 20 else 0
        val pointsEarned = basePts + timerBonus
        val xpEarned = pointsEarned + 20

        dao.insertUrgeLog(
            UrgeLogEntity(
                triggerName = triggerName,
                intensity = intensity,
                usedBreathingTimer = usedBreathingTimer,
                pointsEarned = pointsEarned,
                xpEarned = xpEarned,
                note = note.trim()
            )
        )

        return grantReward(
            profile = profile.copy(
                urgesControlledTotal = profile.urgesControlledTotal + 1,
                currentStreak = if (profile.currentStreak == 0) 1 else profile.currentStreak
            ),
            pointsDelta = pointsEarned,
            xpDelta = xpEarned,
            tasksDelta = 0,
            stepsDelta = 0,
            urgesDelta = 1
        )
    }

    suspend fun addSteps(stepCount: Int): Pair<Boolean, LevelUpResult?> {
        val profile = dao.getProfileOnce() ?: return false to null
        val today = currentEpochDay()
        val updatedSteps = (profile.currentDaySteps + stepCount).coerceAtLeast(0)
        val required = profile.requiredStepsToday
        val metGoalNow = updatedSteps >= required && profile.lastStepGoalClaimedEpochDay != today

        var bonusPts = 0
        var bonusXp = 0
        var penaltyCleared = false
        var newPenalty = profile.penaltyStepsDue
        var claimedDay = profile.lastStepGoalClaimedEpochDay

        if (metGoalNow) {
            bonusPts = ProgressionMath.STEP_GOAL_POINTS_BONUS + (if (profile.penaltyStepsDue > 0) 60 else 0)
            bonusXp = ProgressionMath.STEP_GOAL_XP_BONUS + (if (profile.penaltyStepsDue > 0) 80 else 0)
            if (profile.penaltyStepsDue > 0) {
                newPenalty = 0
                penaltyCleared = true
            }
            claimedDay = today
        }

        val updatedProfile = profile.copy(
            currentDaySteps = updatedSteps,
            penaltyStepsDue = newPenalty,
            lastStepGoalClaimedEpochDay = claimedDay,
            currentStreak = if (metGoalNow && profile.currentStreak == 0) 1 else profile.currentStreak
        )

        val levelUp = grantReward(
            profile = updatedProfile,
            pointsDelta = bonusPts,
            xpDelta = bonusXp,
            tasksDelta = 0,
            stepsDelta = stepCount,
            urgesDelta = 0
        )
        return (metGoalNow || penaltyCleared) to levelUp
    }

    suspend fun saveUnlockedSkill(
        skillKey: String,
        pointsCost: Int,
        tutorial: GeneratedSkillTutorial
    ): LevelUpResult? {
        val profile = dao.getProfileOnce() ?: return null
        val updatedProfile = profile.copy(
            totalPoints = (profile.totalPoints - pointsCost).coerceAtLeast(0)
        )
        dao.insertUnlockedSkill(
            UnlockedSkillEntity(
                skillKey = skillKey,
                title = tutorial.title,
                category = tutorial.category,
                difficulty = tutorial.difficulty,
                pointsCost = pointsCost,
                overview = tutorial.overview,
                bodyFitNote = tutorial.bodyFitNote,
                estimatedMinutes = tutorial.estimatedMinutes,
                warmupCsv = tutorial.warmupItems.joinToString("||"),
                stepsJson = TutorialJsonCodec.encodeSteps(tutorial.steps),
                progressionTip = tutorial.progressionTip,
                safetyNote = tutorial.safetyNote
            )
        )
        // Unlocking a skill also grants XP towards leveling up!
        return grantReward(
            profile = updatedProfile,
            pointsDelta = 0,
            xpDelta = 90,
            tasksDelta = 0,
            stepsDelta = 0,
            urgesDelta = 0
        )
    }

    suspend fun practiceUnlockedSkill(skill: UnlockedSkillEntity): LevelUpResult? {
        val profile = dao.getProfileOnce() ?: return null
        dao.updateUnlockedSkill(skill.copy(practiceCount = skill.practiceCount + 1))
        return grantReward(
            profile = profile,
            pointsDelta = ProgressionMath.SKILL_PRACTICE_POINTS,
            xpDelta = ProgressionMath.SKILL_PRACTICE_XP,
            tasksDelta = 0,
            stepsDelta = 0,
            urgesDelta = 0
        )
    }

    suspend fun purchaseFoodReward(item: FoodCatalogItem): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        if (profile.totalPoints < item.pointsCost) return false
        val moneyPrice = item.priceFor(profile.currencySymbol)
        dao.updateProfile(profile.copy(totalPoints = profile.totalPoints - item.pointsCost))
        dao.insertFoodPurchase(
            FoodPurchaseEntity(
                foodKey = item.key,
                name = item.name,
                category = item.category,
                moneyPrice = moneyPrice,
                pointsSpent = item.pointsCost,
                currencySymbol = profile.currencySymbol
            )
        )
        return true
    }

    suspend fun saveFaceScan(imagePath: String, result: FaceAnalysisResult): LevelUpResult? {
        dao.insertFaceScan(
            FaceScanEntity(
                imagePath = imagePath,
                overallScore = result.overallScore,
                potentialScore = result.potentialScore,
                rankLabel = result.rankLabel,
                lightingQuality = result.lightingQuality,
                summary = result.summary,
                prosJson = FaceScanCodec.encodeStrings(result.pros),
                consJson = FaceScanCodec.encodeStrings(result.cons),
                actionPlanJson = FaceScanCodec.encodeStrings(result.actionPlan),
                tutorialsJson = FaceScanCodec.encodeTutorials(result.tutorials),
                questSuggestionsJson = FaceScanCodec.encodeStrings(result.questSuggestions)
            )
        )
        val profile = dao.getProfileOnce() ?: return null
        return grantReward(
            profile = profile,
            pointsDelta = 40,
            xpDelta = 60,
            tasksDelta = 0,
            stepsDelta = 0,
            urgesDelta = 0
        )
    }

    suspend fun logFaceRoutineDone(): LevelUpResult? {
        val profile = dao.getProfileOnce() ?: return null
        return grantReward(
            profile = profile,
            pointsDelta = ProgressionMath.FACE_ROUTINE_POINTS,
            xpDelta = ProgressionMath.FACE_ROUTINE_XP,
            tasksDelta = 0,
            stepsDelta = 0,
            urgesDelta = 0
        )
    }

    suspend fun resetAllForNewOnboarding() {
        dao.clearProfile()
        dao.clearTasks()
        dao.clearUrgeLogs()
        dao.clearSkills()
        dao.clearFoodPurchases()
        dao.clearHistory()
        dao.clearFaceScans()
    }

    private suspend fun grantReward(
        profile: UserProfileEntity,
        pointsDelta: Int,
        xpDelta: Int,
        tasksDelta: Int,
        stepsDelta: Int,
        urgesDelta: Int
    ): LevelUpResult? {
        val newXp = (profile.totalXp + xpDelta).coerceAtLeast(0)
        val newLevel = ProgressionMath.levelFromXp(newXp)
        var levelBonus = 0
        var levelUpResult: LevelUpResult? = null

        if (newLevel > profile.level) {
            for (lvl in (profile.level + 1)..newLevel) {
                levelBonus += ProgressionMath.levelUpPointBonus(lvl)
            }
            levelUpResult = LevelUpResult(
                newLevel = newLevel,
                rankTitle = ProgressionMath.rankTitle(newLevel),
                bonusPointsAwarded = levelBonus
            )
        }

        val newPoints = (profile.totalPoints + pointsDelta + levelBonus).coerceAtLeast(0)
        dao.updateProfile(
            profile.copy(
                totalPoints = newPoints,
                totalXp = newXp,
                level = maxOf(profile.level, newLevel),
                lastActiveEpochDay = currentEpochDay()
            )
        )

        val today = currentEpochDay()
        val act = dao.getActivityForDay(today) ?: DailyActivityEntity(epochDay = today)
        dao.upsertActivity(
            act.copy(
                xpEarned = (act.xpEarned + xpDelta).coerceAtLeast(0),
                pointsEarned = (act.pointsEarned + pointsDelta + levelBonus).coerceAtLeast(0),
                stepsLogged = (act.stepsLogged + stepsDelta).coerceAtLeast(0),
                tasksDone = (act.tasksDone + tasksDelta).coerceAtLeast(0),
                urgesResisted = (act.urgesResisted + urgesDelta).coerceAtLeast(0)
            )
        )
        return levelUpResult
    }
}
