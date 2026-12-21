package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

private const val TAG = "AiFaceRepository"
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

data class FaceAnalysisResult(
    val overallScore: Int,
    val potentialScore: Int,
    val rankLabel: String,
    val lightingQuality: String,
    val summary: String,
    val pros: List<String>,
    val cons: List<String>,
    val actionPlan: List<String>,
    val tutorials: List<FaceTutorialItem>,
    val questSuggestions: List<String>
)

class AiFaceRepository {
    private val faceSchema = Schema.obj(
        properties = mapOf(
            "overallScore" to Schema.integer(description = "Constructive, motivating self-presentation & grooming score from 50 to 95"),
            "potentialScore" to Schema.integer(description = "Achievable potential score with consistent habits, higher than overallScore, max 99"),
            "rankLabel" to Schema.string(description = "Solo Leveling style rank like C-Rank, B-Rank, A-Rank, S-Rank Potential"),
            "lightingQuality" to Schema.string(description = "Brief note on photo lighting/angle clarity"),
            "summary" to Schema.string(description = "Encouraging 2-sentence RPG System status assessment"),
            "pros" to Schema.array(
                items = Schema.string(),
                description = "3 to 4 genuine visual strengths (e.g. eye brightness, brow shape, skin tone, hair frame, jawline potential, symmetry)"
            ),
            "cons" to Schema.array(
                items = Schema.string(),
                description = "3 to 4 constructive, fixable areas to improve via natural habits, skincare, grooming, posture, or sleep"
            ),
            "actionPlan" to Schema.array(
                items = Schema.string(),
                description = "4 quick high-impact daily improvements the user can start today"
            ),
            "tutorials" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "targetCon" to Schema.string(description = "Which improvement area this tutorial upgrades"),
                        "tutorialTitle" to Schema.string(description = "Actionable Con-to-Pro tutorial title"),
                        "dailyMinutes" to Schema.integer(description = "Daily time required in minutes"),
                        "expectedTimeframe" to Schema.string(description = "Realistic visible improvement window, e.g. 2-4 weeks"),
                        "routineSteps" to Schema.array(
                            items = Schema.string(),
                            description = "3 to 4 step-by-step natural instructions"
                        ),
                        "scienceOrTip" to Schema.string(description = "One practical pro tip explaining why it works")
                    )
                ),
                description = "3 to 4 step-by-step Con-to-Pro tutorials matching every con listed"
            ),
            "questSuggestions" to Schema.array(
                items = Schema.string(),
                description = "3 short daily habit quest titles the user can add to their Daily Quests"
            )
        )
    )

    private val systemPrompt = content {
        text(
            "You are the holographic AI System Scanner inside a Solo Leveling-themed self-improvement app. " +
                "Analyze the user's face photo strictly for healthy, natural, constructive grooming, skincare, " +
                "posture, hydration, sleep, and hairstyle presentation. " +
                "Be honest yet encouraging—NEVER cruel, insulting, or body-shaming. " +
                "NEVER suggest cosmetic surgery, risky supplements, bone-smashing, harsh chemicals, or unsafe practices, " +
                "especially for teens under 18. Focus strictly on safe, practical, high-ROI habits (SPF, gentle cleanser, " +
                "sleep, hydration, tongue/neck posture, brow/hair framing, debloating via sodium balance & walking). " +
                "Respond strictly using the provided JSON schema."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = faceSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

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
            Log.w(TAG, "Primary vision model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary vision model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun analyzeFace(
        bitmap: Bitmap,
        age: Int?,
        goals: String
    ): FaceAnalysisResult {
        val scaledBitmap = scaleBitmapForAi(bitmap, maxSide = 1024)
        val prompt = content {
            image(scaledBitmap)
            text(
                buildString {
                    appendLine("Perform a constructive Face Maxing System Scan on this photo.")
                    if (age != null) appendLine("User age: $age years (keep advice completely safe and age-appropriate).")
                    if (goals.isNotBlank()) appendLine("User goals: $goals")
                    appendLine("Give clear Pros, honest fixable Cons, what can be better right away, and step-by-step Con-to-Pro tutorials to upgrade every single con.")
                }
            )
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
            throw IllegalStateException("System scanner returned an empty report. Please try again in brighter lighting.")
        }

        val json = JSONObject(jsonString)
        val overall = json.optInt("overallScore", 72).coerceIn(50, 95)
        val potential = json.optInt("potentialScore", (overall + 12).coerceAtMost(96)).coerceIn(overall + 1, 99)

        return FaceAnalysisResult(
            overallScore = overall,
            potentialScore = potential,
            rankLabel = json.optString("rankLabel", "B-Rank Potential"),
            lightingQuality = json.optString("lightingQuality", "Lighting analyzed."),
            summary = json.getString("summary"),
            pros = json.optJSONArray("pros").toStringList(),
            cons = json.optJSONArray("cons").toStringList(),
            actionPlan = json.optJSONArray("actionPlan").toStringList(),
            tutorials = json.optJSONArray("tutorials").toTutorialList(),
            questSuggestions = json.optJSONArray("questSuggestions").toStringList()
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { idx -> optString(idx).takeIf { it.isNotBlank() } }
    }

    private fun JSONArray?.toTutorialList(): List<FaceTutorialItem> {
        if (this == null) return emptyList()
        return (0 until length()).map { idx ->
            val obj = getJSONObject(idx)
            FaceTutorialItem(
                targetCon = obj.optString("targetCon", "Focus Area"),
                tutorialTitle = obj.optString("tutorialTitle", "Upgrade Routine"),
                dailyMinutes = obj.optInt("dailyMinutes", 5).coerceIn(1, 45),
                expectedTimeframe = obj.optString("expectedTimeframe", "2–4 weeks"),
                routineSteps = obj.optJSONArray("routineSteps").toStringList(),
                scienceOrTip = obj.optString("scienceOrTip", "")
            )
        }
    }
}

object FaceScanCodec {
    fun encodeStrings(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }

    fun decodeStrings(json: String): List<String> = try {
        val arr = JSONArray(json)
        (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }
    } catch (_: Exception) {
        emptyList()
    }

    fun encodeTutorials(items: List<FaceTutorialItem>): String {
        val arr = JSONArray()
        items.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("targetCon", t.targetCon)
                    put("tutorialTitle", t.tutorialTitle)
                    put("dailyMinutes", t.dailyMinutes)
                    put("expectedTimeframe", t.expectedTimeframe)
                    put("routineSteps", JSONArray(t.routineSteps))
                    put("scienceOrTip", t.scienceOrTip)
                }
            )
        }
        return arr.toString()
    }

    fun decodeTutorials(json: String): List<FaceTutorialItem> = try {
        val arr = JSONArray(json)
        (0 until arr.length()).map { idx ->
            val obj = arr.getJSONObject(idx)
            val stepsArr = obj.optJSONArray("routineSteps") ?: JSONArray()
            val steps = (0 until stepsArr.length()).mapNotNull { stepsArr.optString(it).takeIf { s -> s.isNotBlank() } }
            FaceTutorialItem(
                targetCon = obj.optString("targetCon", "Focus Area"),
                tutorialTitle = obj.optString("tutorialTitle", "Upgrade Routine"),
                dailyMinutes = obj.optInt("dailyMinutes", 5),
                expectedTimeframe = obj.optString("expectedTimeframe", "2–4 weeks"),
                routineSteps = steps,
                scienceOrTip = obj.optString("scienceOrTip", "")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}

fun scaleBitmapForAi(source: Bitmap, maxSide: Int = 1024): Bitmap {
    val w = source.width
    val h = source.height
    val longest = maxOf(w, h)
    if (longest <= maxSide) return source
    val scale = maxSide.toFloat() / longest.toFloat()
    return Bitmap.createScaledBitmap(
        source,
        (w * scale).toInt().coerceAtLeast(1),
        (h * scale).toInt().coerceAtLeast(1),
        true
    )
}

suspend fun loadAndSaveFaceBitmap(context: Context, uri: Uri): Pair<Bitmap, String>? =
    withContext(Dispatchers.IO) {
        try {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext null
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
                ?: return@withContext null
            val scaled = scaleBitmapForAi(decoded, maxSide = 1024)
            val dir = File(context.filesDir, "face_scans").apply { mkdirs() }
            val outFile = File(dir, "scan_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { stream ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 86, stream)
            }
            scaled to outFile.absolutePath
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load/save face image", e)
            null
        }
    }

suspend fun saveRawFaceBitmap(context: Context, bitmap: Bitmap): Pair<Bitmap, String>? =
    withContext(Dispatchers.IO) {
        try {
            val scaled = scaleBitmapForAi(bitmap, maxSide = 1024)
            val dir = File(context.filesDir, "face_scans").apply { mkdirs() }
            val outFile = File(dir, "scan_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { stream ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 86, stream)
            }
            scaled to outFile.absolutePath
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save captured bitmap", e)
            null
        }
    }

fun createTempCameraUri(context: Context): Uri {
    val dir = File(context.cacheDir, "face_scans").apply { mkdirs() }
    val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
    return androidx.core.content.FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}
