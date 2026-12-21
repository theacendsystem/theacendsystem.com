package com.example.data

data class SkillCatalogItem(
    val key: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val pointsCost: Int,
    val shortDesc: String
)

data class FoodCatalogItem(
    val key: String,
    val name: String,
    val category: String, // "Packaged" or "Street & Café"
    val priceInr: Int,
    val priceUsd: Int,
    val pointsCost: Int,
    val tag: String,
    val servingHint: String
) {
    fun priceFor(currencySymbol: String): Int =
        if (currencySymbol == "$") priceUsd else priceInr
}

data class TutorialStep(
    val title: String,
    val durationOrReps: String,
    val formCue: String,
    val commonMistake: String
)

data class FaceTutorialItem(
    val targetCon: String,
    val tutorialTitle: String,
    val dailyMinutes: Int,
    val expectedTimeframe: String,
    val routineSteps: List<String>,
    val scienceOrTip: String
)

object ProgressionMath {
    const val PENALTY_STEPS_PER_MISSED_DAY = 10_000
    const val STEP_GOAL_POINTS_BONUS = 90
    const val STEP_GOAL_XP_BONUS = 120
    const val SKILL_PRACTICE_POINTS = 35
    const val SKILL_PRACTICE_XP = 55
    const val FACE_ROUTINE_POINTS = 30
    const val FACE_ROUTINE_XP = 45

    /** Total cumulative XP needed to reach [level] (level 1 starts at 0 XP). */
    fun xpRequiredForLevel(level: Int): Int {
        if (level <= 1) return 0
        // Progressive RPG curve: lvl 2 = 180, lvl 3 = 420, lvl 4 = 720, lvl 5 = 1080...
        return 60 * (level - 1) * (level + 1)
    }

    fun levelFromXp(totalXp: Int): Int {
        var lvl = 1
        while (lvl < 99 && totalXp >= xpRequiredForLevel(lvl + 1)) {
            lvl++
        }
        return lvl
    }

    fun levelUpPointBonus(newLevel: Int): Int = 50 + (newLevel * 25)

    fun rankTitle(level: Int): String = when {
        level >= 25 -> "Shadow Monarch"
        level >= 18 -> "National Level"
        level >= 12 -> "S-Rank Hunter"
        level >= 8 -> "A-Rank Hunter"
        level >= 5 -> "B-Rank Hunter"
        level >= 3 -> "C-Rank Hunter"
        level >= 2 -> "D-Rank Hunter"
        else -> "E-Rank Hunter"
    }

    fun xpProgressWithinLevel(totalXp: Int, level: Int): Pair<Int, Int> {
        val start = xpRequiredForLevel(level)
        val end = xpRequiredForLevel(level + 1)
        return (totalXp - start).coerceAtLeast(0) to (end - start).coerceAtLeast(1)
    }
}

object CatalogData {
    val schoolClassOptions = listOf(
        "Class 6–8",
        "Class 9",
        "Class 10",
        "Class 11",
        "Class 12",
        "College / Uni",
        "Not in school"
    )

    val fitnessLevels = listOf("Beginner", "Intermediate", "Advanced")

    val availableGoals = listOf(
        "Build Muscle",
        "Lose Fat",
        "Quit Junk Urges",
        "Calisthenics Skills",
        "Better Stamina",
        "Study Focus",
        "Posture & Flexibility",
        "Daily Discipline"
    )

    val urgeTriggers = listOf(
        "Junk Food Craving",
        "Doomscrolling",
        "Gaming Overuse",
        "Procrastination",
        "Late Night Snack",
        "Skipping Workout"
    )

    val skillCategories = listOf(
        "All",
        "Calisthenics",
        "Core Power",
        "Mobility",
        "Stamina",
        "Balance"
    )

    val skillCatalog = listOf(
        SkillCatalogItem(
            key = "explosive_pushup",
            title = "Explosive Push-Ups",
            category = "Calisthenics",
            difficulty = "Beginner–Int",
            pointsCost = 140,
            shortDesc = "Build fast-twitch chest, triceps, and shoulder pop from home."
        ),
        SkillCatalogItem(
            key = "hollow_body_core",
            title = "Hollow Body Hold",
            category = "Core Power",
            difficulty = "Beginner",
            pointsCost = 110,
            shortDesc = "Gymnastic iron-core tension for posture and calisthenics."
        ),
        SkillCatalogItem(
            key = "pistol_squat_prog",
            title = "Pistol Squat Roadmap",
            category = "Balance",
            difficulty = "Intermediate",
            pointsCost = 210,
            shortDesc = "Single-leg strength, ankle mobility, and knee control."
        ),
        SkillCatalogItem(
            key = "handstand_wall",
            title = "Wall Handstand Flow",
            category = "Balance",
            difficulty = "Intermediate",
            pointsCost = 230,
            shortDesc = "Shoulder stacking, wrist prep, and fearless inversion."
        ),
        SkillCatalogItem(
            key = "l_sit_tuck",
            title = "L-Sit Progression",
            category = "Core Power",
            difficulty = "Intermediate",
            pointsCost = 190,
            shortDesc = "Floor compression strength targeting hip flexors and abs."
        ),
        SkillCatalogItem(
            key = "athletic_sprint",
            title = "Explosive Sprint Mechanics",
            category = "Stamina",
            difficulty = "Beginner–Int",
            pointsCost = 160,
            shortDesc = "Stride drive, arm swing, and breathing rhythm for speed."
        ),
        SkillCatalogItem(
            key = "thoracic_mobility",
            title = "Desk-Breaker Mobility",
            category = "Mobility",
            difficulty = "All Levels",
            pointsCost = 100,
            shortDesc = "Fix rounded shoulders and tight hips after long study/screen hours."
        ),
        SkillCatalogItem(
            key = "muscle_up_foundation",
            title = "Pull-Up to Muscle-Up Prep",
            category = "Calisthenics",
            difficulty = "Advanced",
            pointsCost = 320,
            shortDesc = "High-pull power, false grip drills, and transition strength."
        ),
        SkillCatalogItem(
            key = "box_breathing_focus",
            title = "Athlete Lung & Focus Drill",
            category = "Stamina",
            difficulty = "All Levels",
            pointsCost = 90,
            shortDesc = "Calm cravings fast and boost endurance recovery capacity."
        )
    )

    val foodCatalog = listOf(
        // Packaged Foods (explicitly requested: Maggi, Chips, etc.)
        FoodCatalogItem(
            key = "maggi_masala",
            name = "Maggi Masala Noodles",
            category = "Packaged",
            priceInr = 15,
            priceUsd = 2,
            pointsCost = 65,
            tag = "Classic",
            servingHint = "1 single pack (70g)"
        ),
        FoodCatalogItem(
            key = "salted_chips",
            name = "Classic Salted Chips",
            category = "Packaged",
            priceInr = 20,
            priceUsd = 2,
            pointsCost = 60,
            tag = "Crunch",
            servingHint = "1 crisp party pouch"
        ),
        FoodCatalogItem(
            key = "masala_chips",
            name = "Spicy Masala Chips",
            category = "Packaged",
            priceInr = 20,
            priceUsd = 2,
            pointsCost = 70,
            tag = "Spicy",
            servingHint = "1 tangy masala pouch"
        ),
        FoodCatalogItem(
            key = "kurkure_crunch",
            name = "Masala Crunch Puffs",
            category = "Packaged",
            priceInr = 20,
            priceUsd = 2,
            pointsCost = 70,
            tag = "Popular",
            servingHint = "1 regular snack pack"
        ),
        FoodCatalogItem(
            key = "cream_biscuits",
            name = "Choco Cream Biscuits",
            category = "Packaged",
            priceInr = 30,
            priceUsd = 3,
            pointsCost = 85,
            tag = "Sweet",
            servingHint = "1 sleeve pack"
        ),
        FoodCatalogItem(
            key = "cup_noodles",
            name = "Instant Cup Noodles",
            category = "Packaged",
            priceInr = 55,
            priceUsd = 4,
            pointsCost = 115,
            tag = "Quick",
            servingHint = "1 hot masala cup"
        ),
        FoodCatalogItem(
            key = "dark_choco",
            name = "Dark Chocolate Bar",
            category = "Packaged",
            priceInr = 80,
            priceUsd = 4,
            pointsCost = 135,
            tag = "Smart Treat",
            servingHint = "1 rich cocoa bar"
        ),
        FoodCatalogItem(
            key = "protein_bar",
            name = "Choco Protein Bar",
            category = "Packaged",
            priceInr = 95,
            priceUsd = 5,
            pointsCost = 110,
            tag = "Fuel",
            servingHint = "1 high-protein bar"
        ),
        // Street & Café Favorites (explicitly requested: Momos, Fries, etc.)
        FoodCatalogItem(
            key = "salted_fries",
            name = "Classic Salted Fries",
            category = "Street & Café",
            priceInr = 60,
            priceUsd = 4,
            pointsCost = 130,
            tag = "Crispy",
            servingHint = "1 regular cone"
        ),
        FoodCatalogItem(
            key = "steamed_momos",
            name = "Steamed Veg Momos",
            category = "Street & Café",
            priceInr = 65,
            priceUsd = 5,
            pointsCost = 140,
            tag = "Fan Fav",
            servingHint = "6 pcs + fiery red chutney"
        ),
        FoodCatalogItem(
            key = "cheese_maggi",
            name = "Double Cheese Maggi",
            category = "Street & Café",
            priceInr = 75,
            priceUsd = 5,
            pointsCost = 165,
            tag = "Loaded",
            servingHint = "Hot café-style bowl"
        ),
        FoodCatalogItem(
            key = "fried_momos",
            name = "Crispy Fried Momos",
            category = "Street & Café",
            priceInr = 85,
            priceUsd = 6,
            pointsCost = 185,
            tag = "Indulgent",
            servingHint = "6 crunchy pcs + mayo & dip"
        ),
        FoodCatalogItem(
            key = "peri_fries",
            name = "Peri-Peri Masala Fries",
            category = "Street & Café",
            priceInr = 95,
            priceUsd = 6,
            pointsCost = 195,
            tag = "Spicy",
            servingHint = "Large spiced fries box"
        ),
        FoodCatalogItem(
            key = "paneer_roll",
            name = "Spiced Paneer Roll",
            category = "Street & Café",
            priceInr = 120,
            priceUsd = 7,
            pointsCost = 210,
            tag = "Filling",
            servingHint = "1 grilled kathi wrap"
        ),
        FoodCatalogItem(
            key = "crispy_burger",
            name = "Crispy Veg Burger",
            category = "Street & Café",
            priceInr = 135,
            priceUsd = 8,
            pointsCost = 240,
            tag = "Boss Treat",
            servingHint = "1 loaded burger"
        ),
        FoodCatalogItem(
            key = "loaded_nachos",
            name = "Loaded Cheese Nachos",
            category = "Street & Café",
            priceInr = 180,
            priceUsd = 10,
            pointsCost = 300,
            tag = "Weekend",
            servingHint = "Sharing platter w/ salsa"
        )
    )

    fun defaultTasksForProfile(isInSchool: Boolean, goals: List<String>): List<DailyTaskEntity> {
        val tasks = mutableListOf<DailyTaskEntity>()
        tasks.add(
            DailyTaskEntity(
                title = "Drink 2.5L water across the day",
                category = "Health",
                pointsReward = 25,
                xpReward = 35
            )
        )
        tasks.add(
            DailyTaskEntity(
                title = "20 min focused bodyweight workout",
                category = "Fitness",
                pointsReward = 55,
                xpReward = 80
            )
        )
        if (isInSchool) {
            tasks.add(
                DailyTaskEntity(
                    title = "Complete homework / 60 min deep study",
                    category = "Study",
                    pointsReward = 45,
                    xpReward = 65
                )
            )
        } else {
            tasks.add(
                DailyTaskEntity(
                    title = "60 min deep work or skill practice",
                    category = "Focus",
                    pointsReward = 45,
                    xpReward = 65
                )
            )
        }
        tasks.add(
            DailyTaskEntity(
                title = "Zero unplanned junk snacks today",
                category = "Discipline",
                pointsReward = 50,
                xpReward = 70
            )
        )
        if (goals.any { it.contains("Posture", ignoreCase = true) || it.contains("Mobility", ignoreCase = true) }) {
            tasks.add(
                DailyTaskEntity(
                    title = "10 min spine & hip mobility stretch",
                    category = "Mobility",
                    pointsReward = 30,
                    xpReward = 40
                )
            )
        } else {
            tasks.add(
                DailyTaskEntity(
                    title = "Read 10 pages or learn something new",
                    category = "Mind",
                    pointsReward = 30,
                    xpReward = 45
                )
            )
        }
        tasks.add(
            DailyTaskEntity(
                title = "Sleep before midnight / 8h rest goal",
                category = "Recovery",
                pointsReward = 35,
                xpReward = 50
            )
        )
        return tasks
    }
}
