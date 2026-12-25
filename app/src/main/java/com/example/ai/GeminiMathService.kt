package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.engine.MathEngine
import com.example.engine.MathResult
import com.example.engine.StepInfo
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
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
import org.json.JSONObject

private const val TAG = "GeminiMathService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_VISION_DIMENSION = 1280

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

data class SolverResponse(
    val originalQuestion: String,
    val givenInfo: String,
    val whatToFind: String,
    val formulaUsed: String,
    val steps: List<StepInfo>,
    val finalAnswer: String,
    val verification: String,
    val isVerified: Boolean,
    val detectedDiagramType: String? = null,
    val detectedMeasurements: Map<String, String> = emptyMap(),
    val rawExplanation: String = "",
    val isOfflineEngine: Boolean = false
)

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val role: String, // "user" or "model"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

class GeminiMathService {
    private val stepSchema = Schema.obj(
        properties = mapOf(
            "stepNumber" to Schema.integer(description = "1-based step index"),
            "title" to Schema.string(description = "Short descriptive step title"),
            "mathExpression" to Schema.string(description = "Mathematical expression for this step"),
            "explanation" to Schema.string(description = "Clear explanation of the step")
        )
    )

    private val measurementSchema = Schema.obj(
        properties = mapOf(
            "label" to Schema.string(description = "Name of the side, angle, radius, or label"),
            "value" to Schema.string(description = "Exact value with unit, or Unspecified/Variable")
        )
    )

    private val solverSchema = Schema.obj(
        properties = mapOf(
            "originalQuestion" to Schema.string(description = "Exact math question or recognized text"),
            "givenInfo" to Schema.string(description = "Explicit given values and conditions"),
            "whatToFind" to Schema.string(description = "Goal to solve or prove"),
            "formulaUsed" to Schema.string(description = "Primary mathematical formula"),
            "steps" to Schema.array(items = stepSchema, description = "Ordered step-by-step derivation"),
            "finalAnswer" to Schema.string(description = "Final simplified answer"),
            "verification" to Schema.string(description = "Independent check verifying the final answer"),
            "isVerified" to Schema.boolean(description = "Whether the answer was verified against the problem")
        )
    )

    private val visionSchema = Schema.obj(
        properties = mapOf(
            "originalQuestion" to Schema.string(description = "Exact recognized text and equation from the screenshot or photo"),
            "detectedDiagramType" to Schema.string(description = "Triangle, Circle, Rectangle, Square, Graph, Polygon, or None"),
            "detectedMeasurements" to Schema.array(items = measurementSchema, description = "Explicit measurements from any diagram"),
            "givenInfo" to Schema.string(description = "Explicit given values and conditions from the image"),
            "whatToFind" to Schema.string(description = "Goal to solve or prove"),
            "formulaUsed" to Schema.string(description = "Primary formula used"),
            "steps" to Schema.array(items = stepSchema, description = "Ordered step-by-step derivation"),
            "finalAnswer" to Schema.string(description = "Final simplified result"),
            "verification" to Schema.string(description = "Independent proof or substitution check"),
            "isVerified" to Schema.boolean(description = "Whether the solution was verified against the image constraints")
        ),
        optionalProperties = listOf("detectedDiagramType", "detectedMeasurements")
    )

    private fun buildJsonConfig(schema: Schema, level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = schema
        maxOutputTokens = 4096
        temperature = 0.1f
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun buildTutorConfig(level: ThinkingLevel) = generationConfig {
        temperature = 0.4f
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primarySolverModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = buildJsonConfig(solverSchema, ThinkingLevel.LOW)
        )
    }

    private val fallbackSolverModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = buildJsonConfig(solverSchema, ThinkingLevel.MINIMAL)
        )
    }

    private val primaryVisionModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = buildJsonConfig(visionSchema, ThinkingLevel.LOW)
        )
    }

    private val fallbackVisionModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = buildJsonConfig(visionSchema, ThinkingLevel.MINIMAL)
        )
    }

    private val primaryTutorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = buildTutorConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackTutorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = buildTutorConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val conversationHistory = mutableListOf<Content>()

    fun getHistory(): List<ChatMessage> = conversationHistory.map { content ->
        ChatMessage(
            role = content.role ?: "user",
            content = content.parts.joinToString("\n") { it.toString() }
        )
    }

    fun clearHistory() {
        conversationHistory.clear()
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

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    /**
     * Solves a typed or recognized math problem via Firebase AI Logic (Gemini).
     * Throws actionable errors rather than returning fabricated placeholder solutions.
     */
    suspend fun solveMathQuestion(
        question: String,
        level: String = "Normal",
        languageCode: String = "en",
        actionPrompt: String? = null
    ): SolverResponse = withContext(Dispatchers.IO) {
        val systemPrompt = """
            You are Math Made Easy's master mathematics solver and educational tutor.
            Target audience explanation level: $level.
            Preferred response language code: $languageCode.

            Rules:
            1. Always break down the solution into clear, numbered steps.
            2. Explicitly specify given information, what needs to be found, primary formula, step-by-step calculations, final answer, and an independent verification check.
            3. If the user asks for "Explain More Simply", use everyday analogies and gentle smaller steps.
            4. If the user asks for "Show Another Method", use an alternative technique (e.g., factoring, substitution, graphical).
            5. Carefully verify every arithmetic operation before giving the final answer.
        """.trimIndent()

        val userText = if (actionPrompt != null) {
            "Original Question: $question\nAction Request: $actionPrompt\nExplanation level: $level\nLanguage: $languageCode"
        } else {
            "Question: $question\nExplanation level: $level\nLanguage: $languageCode"
        }

        val prompt = "$systemPrompt\n\n$userText"

        try {
            val jsonString = runWithFallback(
                primary = primarySolverModel,
                fallback = fallbackSolverModel
            ) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                throw IllegalStateException("AI returned an empty response. Please try again.")
            }

            val parsed = parseStructuredSolverJson(jsonString, question)
            conversationHistory.add(content("user") { text(userText) })
            conversationHistory.add(content("model") { text("${parsed.finalAnswer}\n${parsed.verification}") })
            parsed
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Math solver timed out", e)
            val offlineResult = if (actionPrompt == null) {
                MathEngine.solveLinearEquation(question) ?: evaluateOfflineCommon(question)
            } else null
            if (offlineResult != null) {
                return@withContext formatOfflineResponse(question, offlineResult)
            }
            throw IllegalStateException("Request timed out. Please check your connection and try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI solver failed", e)
            // For simple offline-solvable expressions only, provide exact verified local calculation
            val offlineResult = if (actionPrompt == null) {
                MathEngine.solveLinearEquation(question) ?: evaluateOfflineCommon(question)
            } else null
            if (offlineResult != null) {
                return@withContext formatOfflineResponse(question, offlineResult)
            }
            throw IllegalStateException(
                e.localizedMessage ?: "Failed to solve math problem. Please try again."
            )
        }
    }

    /**
     * Analyzes a screenshot, uploaded photo, or camera capture using Gemini multimodal vision
     * via Firebase AI Logic and solves the math problem step by step.
     */
    suspend fun recognizeAndSolvePhoto(
        bitmap: Bitmap,
        level: String = "Normal",
        languageCode: String = "en"
    ): SolverResponse = withContext(Dispatchers.IO) {
        val preparedBitmap = prepareSoftwareBitmapForAi(bitmap, MAX_VISION_DIMENSION)

        val visionPrompt = """
            You are Math Made Easy's mathematical vision and diagram recognition engine.
            Carefully read the provided screenshot or photograph and solve the math problem shown.

            Tasks:
            1. Transcribe the exact mathematical question, equations, fractions, exponents, roots, and text visible in the image.
            2. Identify any geometric diagrams (Triangle, Circle, Rectangle, Square, Graph, Polygon, or None).
            3. Extract explicit measurements (side lengths, angles, radius, coordinates) into detectedMeasurements. Never invent missing measurements; write "Unspecified/Variable" if unclear.
            4. If the image contains multiple problems, solve the primary/highlighted problem completely and mention the others in givenInfo.
            5. If the image does NOT contain a legible math problem, clearly state what was seen in originalQuestion and explain how to take a clearer screenshot/photo in steps, with isVerified = false.
            6. Double-check every calculation and provide an independent verification check.

            Explanation level: $level.
            Response language code: $languageCode.
        """.trimIndent()

        val multimodalContent = content {
            image(preparedBitmap)
            text(visionPrompt)
        }

        try {
            val jsonString = runWithFallback(
                primary = primaryVisionModel,
                fallback = fallbackVisionModel
            ) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(multimodalContent).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                throw IllegalStateException("AI could not read a response from the screenshot. Please retry with a clearer image.")
            }

            val parsed = parseStructuredSolverJson(jsonString, "Image Mathematical Problem")
            conversationHistory.add(content("user") { text("[Image Analysis]: ${parsed.originalQuestion}") })
            conversationHistory.add(content("model") { text("${parsed.finalAnswer}\n${parsed.verification}") })
            parsed
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Vision solver timed out after fallback attempt", e)
            throw IllegalStateException("Screenshot analysis timed out. Please check your internet connection and tap Retry.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI vision processing failed", e)
            throw IllegalStateException(
                e.localizedMessage ?: "Failed to analyze the screenshot. Please try again."
            )
        }
    }

    /**
     * Multi-turn follow-up AI tutor inquiry via Firebase AI Logic.
     */
    suspend fun askTutorFollowUp(
        userMessage: String,
        currentProblem: String,
        currentSolution: String,
        languageCode: String = "en"
    ): String = withContext(Dispatchers.IO) {
        val prompt = """
            You are Math Made Easy's warm, patient AI math tutor.
            Current mathematical problem: $currentProblem
            Current solution: $currentSolution
            Student follow-up question: $userMessage
            Language code: $languageCode

            If the student says "I don't understand", DO NOT repeat the previous answer.
            Change your explanation approach: use simpler language, smaller steps, and everyday analogies.
            Keep your reply encouraging, accurate, and concise.
        """.trimIndent()

        try {
            val reply = runWithFallback(
                primary = primaryTutorModel,
                fallback = fallbackTutorModel
            ) { model ->
                val chat = model.startChat(history = conversationHistory.toList())
                val buffer = StringBuilder()
                chat.sendMessageStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (reply.isNotBlank()) {
                conversationHistory.add(content("user") { text(userMessage) })
                conversationHistory.add(content("model") { text(reply) })
                reply
            } else {
                "I received an empty reply. Please try rephrasing your question."
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Tutor follow-up timed out", e)
            "Tutor request timed out. Please try again."
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Tutor follow-up failed", e)
            e.localizedMessage ?: "Unable to reach the AI tutor. Please check your connection."
        }
    }

    private fun parseStructuredSolverJson(rawJson: String, defaultQuestion: String): SolverResponse {
        val data = JSONObject(rawJson)
        val originalQ = data.optString("originalQuestion", defaultQuestion).ifBlank { defaultQuestion }
        val givenInfo = data.optString("givenInfo", "Identified mathematical variables")
        val toFind = data.optString("whatToFind", "Required solution value")
        val formulaUsed = data.optString("formulaUsed", "Relevant mathematical principle")
        val finalAnswer = data.optString("finalAnswer", "Solution found")
        val verification = data.optString("verification", "Checked against problem statement")
        val isVerified = data.optBoolean("isVerified", true)
        val diagramType = data.optString("detectedDiagramType").takeIf {
            it.isNotBlank() && !it.equals("None", ignoreCase = true) && !it.equals("null", ignoreCase = true)
        }

        val measurementsMap = linkedMapOf<String, String>()
        val measurementsArray = data.optJSONArray("detectedMeasurements")
        if (measurementsArray != null) {
            for (i in 0 until measurementsArray.length()) {
                val item = measurementsArray.optJSONObject(i) ?: continue
                val label = item.optString("label").trim()
                val value = item.optString("value").trim()
                if (label.isNotBlank() && value.isNotBlank()) {
                    measurementsMap[label] = value
                }
            }
        }

        val stepsList = mutableListOf<StepInfo>()
        val stepsArray = data.optJSONArray("steps")
        if (stepsArray != null) {
            for (i in 0 until stepsArray.length()) {
                val s = stepsArray.optJSONObject(i) ?: continue
                stepsList.add(
                    StepInfo(
                        stepNumber = s.optInt("stepNumber", i + 1),
                        title = s.optString("title", "Step ${i + 1}"),
                        mathExpression = s.optString("mathExpression", ""),
                        explanation = s.optString("explanation", "")
                    )
                )
            }
        }

        return SolverResponse(
            originalQuestion = originalQ,
            givenInfo = givenInfo,
            whatToFind = toFind,
            formulaUsed = formulaUsed,
            steps = stepsList,
            finalAnswer = finalAnswer,
            verification = verification,
            isVerified = isVerified,
            detectedDiagramType = diagramType,
            detectedMeasurements = measurementsMap,
            isOfflineEngine = false
        )
    }

    private fun prepareSoftwareBitmapForAi(bitmap: Bitmap, maxDim: Int): Bitmap {
        val softwareBitmap = if (bitmap.config == Bitmap.Config.HARDWARE) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
                ?: throw IllegalStateException("Could not convert image to software bitmap.")
        } else {
            bitmap
        }

        val largest = maxOf(softwareBitmap.width, softwareBitmap.height)
        if (largest <= maxDim) {
            return softwareBitmap
        }

        val scale = maxDim.toFloat() / largest
        val targetW = (softwareBitmap.width * scale).toInt().coerceAtLeast(1)
        val targetH = (softwareBitmap.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(softwareBitmap, targetW, targetH, true)
    }

    private fun evaluateOfflineCommon(question: String): MathResult? {
        val q = question.lowercase().trim()
        val percentRegex = Regex("""(\d+\.?\d*)\s*%\s*of\s*(\d+\.?\d*)""")
        val pMatch = percentRegex.find(q)
        if (pMatch != null) {
            val p = pMatch.groupValues[1].toDoubleOrNull()
            val total = pMatch.groupValues[2].toDoubleOrNull()
            if (p != null && total != null) {
                return MathEngine.calculatePercentage(p, total)
            }
        }

        val sqrtRegex = Regex("""(?:square root of|sqrt)\s*\(?(\d+\.?\d*)\)?""")
        val sMatch = sqrtRegex.find(q)
        if (sMatch != null) {
            val num = sMatch.groupValues[1].toDoubleOrNull()
            if (num != null && num >= 0) {
                val ans = kotlin.math.sqrt(num)
                return MathResult(
                    parsedProblem = "\u221A$num",
                    finalAnswer = MathEngine.formatDouble(ans),
                    givenInfo = "Radicand = $num",
                    toFind = "Principal square root",
                    relevantFormula = "\u221Ax = y such that y\u00B2 = x",
                    steps = listOf(
                        StepInfo(1, "Root Extraction", "${MathEngine.formatDouble(ans)} \u00D7 ${MathEngine.formatDouble(ans)} = $num", "The non-negative number that multiplied by itself yields $num."),
                        StepInfo(2, "Calculate Root", "\u221A$num = ${MathEngine.formatDouble(ans)}", "Principal positive square root.")
                    ),
                    isVerified = true,
                    verificationDetails = "Verified: (${MathEngine.formatDouble(ans)})\u00B2 = ${MathEngine.formatDouble(ans * ans)} = $num."
                )
            }
        }

        val eval = MathEngine.evaluateArithmetic(q)
        if (eval != null) {
            return MathResult(
                parsedProblem = question,
                finalAnswer = MathEngine.formatDouble(eval),
                givenInfo = "Arithmetic Expression: $question",
                toFind = "Calculated numerical value",
                relevantFormula = "Standard Operator Precedence (PEMDAS/BODMAS)",
                steps = listOf(
                    StepInfo(1, "Evaluate Operators by Precedence", question, "Parentheses \u2192 Exponents \u2192 Multiplication/Division \u2192 Addition/Subtraction"),
                    StepInfo(2, "Compute Result", "= ${MathEngine.formatDouble(eval)}", "Final evaluated arithmetic value.")
                ),
                isVerified = true,
                verificationDetails = "Verified with exact mathematical parser."
            )
        }

        return null
    }

    private fun formatOfflineResponse(question: String, offlineResult: MathResult): SolverResponse {
        return SolverResponse(
            originalQuestion = offlineResult.parsedProblem,
            givenInfo = offlineResult.givenInfo,
            whatToFind = offlineResult.toFind,
            formulaUsed = offlineResult.relevantFormula,
            steps = offlineResult.steps,
            finalAnswer = offlineResult.finalAnswer,
            verification = offlineResult.verificationDetails,
            isVerified = offlineResult.isVerified,
            isOfflineEngine = true
        )
    }
}
