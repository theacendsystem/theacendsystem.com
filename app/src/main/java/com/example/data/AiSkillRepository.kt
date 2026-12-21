package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "AiSkillRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GeneratedSkillTutorial(
    val title: String,
    val category: String,
    val difficulty: String,
    val overview: String,
    val bodyFitNote: String,
    val estimatedMinutes: Int,
    val warmupItems: List<String>,
    val steps: List<TutorialStep>,
    val progressionTip: String,
    val safetyNote: String
)

class AiSkillRepository {
    private val tutorialSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Clean short name of the skill"),
            "category" to Schema.string(description = "One of: Calisthenics, Core Power, Mobility, Stamina, Balance"),
            "difficulty" to Schema.string(description = "Difficulty tuned to this user, e.g. Beginner, Intermediate, Advanced"),
            "overview" to Schema.string(description = "Concise 2-sentence motivating explanation of what this skill builds"),
            "bodyFitNote" to Schema.string(description = "1-2 sentences explaining how this tutorial is specifically tuned for the user's age, height, weight, and fitness level"),
            "estimatedMinutes" to Schema.integer(description = "Estimated session time in minutes"),
            "warmup" to Schema.array(
                items = Schema.string(),
                description = "3 short targeted warm-up drills with duration or reps"
            ),
            "steps" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Step or drill title"),
                        "durationOrReps" to Schema.string(description = "Sets, reps, or hold time tailored to body"),
                        "formCue" to Schema.string(description = "Clear actionable body form instruction"),
                        "commonMistake" to Schema.string(description = "Most common mistake to avoid")
                    )
                ),
                description = "4 to 5 sequential progression steps from easiest drill to target skill"
            ),
            "progressionTip" to Schema.string(description = "How to level up this skill over the next 2-4 weeks"),
            "safetyNote" to Schema.string(description = "Age and joint-safe caution note")
        )
    )

    private val systemPrompt = content {
        text(
            "You are an expert youth-safe calisthenics, mobility, and athletic skill coach. " +
                "Generate concise, accurate, progressive body tutorials tailored to the user's age, " +
                "height, weight, fitness level, goals, and school/work schedule. " +
                "Never suggest dangerous supplements, extreme dieting, or unsafe loads—especially for users under 18. " +
                "Respond strictly following the provided JSON schema."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = tutorialSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    // Lazily initialized so Firebase.ai is only accessed when generating a skill tutorial
    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generatePersonalizedTutorial(
        skillTitle: String,
        requestedCategory: String,
        profile: UserProfileEntity
    ): GeneratedSkillTutorial {
        val bmi = if (profile.heightCm > 0) {
            val hM = profile.heightCm / 100.0
            String.format("%.1f", profile.weightKg / (hM * hM))
        } else {
            "unknown"
        }

        val prompt = buildString {
            appendLine("Create a personalized step-by-step physical skill tutorial for:")
            appendLine("Skill requested: $skillTitle")
            appendLine("Preferred category: $requestedCategory")
            appendLine("User profile:")
            appendLine("- Name: ${profile.name}")
            appendLine("- Age: ${profile.age}")
            appendLine("- Height: ${profile.heightCm} cm")
            appendLine("- Weight: ${profile.weightKg} kg (approx BMI: $bmi)")
            appendLine("- Fitness level: ${profile.fitnessLevel}")
            appendLine("- Daily schedule: ${profile.schoolClassOrStatus}")
            appendLine("- Primary goals: ${profile.goalsCsv.ifBlank { "General strength and discipline" }}")
            appendLine("- Daily step target: ${profile.dailyStepTarget} steps")
            appendLine("Make reps, leverage, holds, and rest periods realistic and motivating for their exact body stats.")
        }

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val text = chunk.text
                if (!text.isNullOrEmpty()) {
                    buffer.append(text)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty tutorial response. Please retry.")
        }

        // Direct JSON parsing (guaranteed raw JSON when responseSchema completes normally)
        val json = JSONObject(jsonString)
        val warmupArr = json.optJSONArray("warmup") ?: JSONArray()
        val warmups = (0 until warmupArr.length()).map { warmupArr.getString(it) }

        val stepsArr = json.getJSONArray("steps")
        val steps = (0 until stepsArr.length()).map { idx ->
            val obj = stepsArr.getJSONObject(idx)
            TutorialStep(
                title = obj.getString("title"),
                durationOrReps = obj.getString("durationOrReps"),
                formCue = obj.getString("formCue"),
                commonMistake = obj.getString("commonMistake")
            )
        }

        return GeneratedSkillTutorial(
            title = json.optString("title", skillTitle),
            category = json.optString("category", requestedCategory),
            difficulty = json.optString("difficulty", profile.fitnessLevel),
            overview = json.getString("overview"),
            bodyFitNote = json.getString("bodyFitNote"),
            estimatedMinutes = json.optInt("estimatedMinutes", 15),
            warmupItems = warmups,
            steps = steps,
            progressionTip = json.getString("progressionTip"),
            safetyNote = json.getString("safetyNote")
        )
    }
}

object TutorialJsonCodec {
    fun encodeSteps(steps: List<TutorialStep>): String {
        val arr = JSONArray()
        steps.forEach { step ->
            arr.put(
                JSONObject().apply {
                    put("title", step.title)
                    put("durationOrReps", step.durationOrReps)
                    put("formCue", step.formCue)
                    put("commonMistake", step.commonMistake)
                }
            )
        }
        return arr.toString()
    }

    fun decodeSteps(json: String): List<TutorialStep> {
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                TutorialStep(
                    title = obj.optString("title", "Step ${idx + 1}"),
                    durationOrReps = obj.optString("durationOrReps", ""),
                    formCue = obj.optString("formCue", ""),
                    commonMistake = obj.optString("commonMistake", "")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
