package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Update
    suspend fun updateProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profile")
    suspend fun clearProfile()

    // Tasks
    @Query("SELECT * FROM daily_tasks ORDER BY isCompletedToday ASC, isCustom DESC, id ASC")
    fun observeTasks(): Flow<List<DailyTaskEntity>>

    @Query("SELECT * FROM daily_tasks")
    suspend fun getTasksOnce(): List<DailyTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: DailyTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<DailyTaskEntity>)

    @Update
    suspend fun updateTask(task: DailyTaskEntity)

    @Query("DELETE FROM daily_tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Int)

    @Query("DELETE FROM daily_tasks")
    suspend fun clearTasks()

    // Urge logs
    @Query("SELECT * FROM urge_logs ORDER BY timestampMillis DESC LIMIT 50")
    fun observeUrgeLogs(): Flow<List<UrgeLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUrgeLog(log: UrgeLogEntity)

    @Query("DELETE FROM urge_logs")
    suspend fun clearUrgeLogs()

    // Unlocked Skills
    @Query("SELECT * FROM unlocked_skills ORDER BY unlockedAtMillis DESC")
    fun observeUnlockedSkills(): Flow<List<UnlockedSkillEntity>>

    @Query("SELECT COUNT(*) FROM unlocked_skills")
    suspend fun getUnlockedSkillsCount(): Int

    @Query("SELECT * FROM unlocked_skills WHERE skillKey = :skillKey LIMIT 1")
    suspend fun getSkillByKey(skillKey: String): UnlockedSkillEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnlockedSkill(skill: UnlockedSkillEntity)

    @Update
    suspend fun updateUnlockedSkill(skill: UnlockedSkillEntity)

    @Query("DELETE FROM unlocked_skills")
    suspend fun clearSkills()

    // Food Purchases
    @Query("SELECT * FROM food_purchases ORDER BY timestampMillis DESC LIMIT 100")
    fun observeFoodPurchases(): Flow<List<FoodPurchaseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodPurchase(purchase: FoodPurchaseEntity)

    @Query("DELETE FROM food_purchases")
    suspend fun clearFoodPurchases()

    // Daily Activity history for weekly telemetry chart
    @Query("SELECT * FROM xp_history WHERE epochDay >= :sinceEpochDay ORDER BY epochDay ASC")
    fun observeActivitySince(sinceEpochDay: Long): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM xp_history WHERE epochDay = :epochDay LIMIT 1")
    suspend fun getActivityForDay(epochDay: Long): DailyActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActivity(activity: DailyActivityEntity)

    @Query("DELETE FROM xp_history")
    suspend fun clearHistory()

    // Face Maxing Scans
    @Query("SELECT * FROM face_scans ORDER BY timestampMillis DESC LIMIT 1")
    fun observeLatestFaceScan(): Flow<FaceScanEntity?>

    @Query("SELECT * FROM face_scans ORDER BY timestampMillis DESC LIMIT 20")
    fun observeFaceScanHistory(): Flow<List<FaceScanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFaceScan(scan: FaceScanEntity)

    @Query("DELETE FROM face_scans")
    suspend fun clearFaceScans()
}
