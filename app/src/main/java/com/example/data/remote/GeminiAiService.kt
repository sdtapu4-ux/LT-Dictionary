package com.example.data.remote

import android.graphics.Bitmap
import android.util.Log
import com.example.domain.model.AiDictionaryExplanation
import com.example.domain.model.AiTranslationResult
import com.example.domain.model.DictionaryExample
import com.example.domain.model.SearchDirection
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

private const val TAG = "GeminiAiService"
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

interface AiDictionaryProvider {
    suspend fun explainWord(wordOrQuery: String, direction: SearchDirection): AiDictionaryExplanation
    suspend fun analyzeAndTranslate(text: String, mode: String, direction: SearchDirection): AiTranslationResult
    suspend fun extractTextFromImage(bitmap: Bitmap): String
}

class GeminiAiService : AiDictionaryProvider {

    private val wordSchema = Schema.obj(
        properties = mapOf(
            "englishWord" to Schema.string("Canonical English word"),
            "banglaMeaning" to Schema.string("Accurate Bangla meanings separated by comma"),
            "pronunciation" to Schema.string("Bengali phonetic pronunciation + IPA"),
            "partOfSpeech" to Schema.string("Part(s) of speech"),
            "simpleDefinition" to Schema.string("Concise learner-friendly English definition"),
            "detailedDefinition" to Schema.string("Detailed English definition with nuance"),
            "banglaExplanation" to Schema.string("Clear Bengali explanation for learners"),
            "synonyms" to Schema.array(Schema.string(), "Up to 6 synonyms"),
            "antonyms" to Schema.array(Schema.string(), "Up to 5 antonyms"),
            "exampleSentences" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "english" to Schema.string("Natural English example sentence"),
                        "bangla" to Schema.string("Natural Bengali translation of the sentence")
                    )
                ),
                "2 to 3 bilingual example sentences"
            ),
            "commonUsage" to Schema.array(Schema.string(), "Common phrases or collocations"),
            "wordForms" to Schema.array(Schema.string(), "Inflections or derived word forms")
        )
    )

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "sourceText" to Schema.string("Input text"),
            "translatedText" to Schema.string("Accurate translation in target language"),
            "detectedDirection" to Schema.string("EN_TO_BN or BN_TO_EN"),
            "grammarBreakdown" to Schema.string("Clear grammar and structure explanation"),
            "correctedSentence" to Schema.string("Polished or grammatically corrected English version"),
            "simpleBanglaNote" to Schema.string("Helpful explanation in Bengali"),
            "keyVocabulary" to Schema.array(Schema.string(), "Key words with Bangla meaning")
        )
    )

    private fun wordModelConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = wordSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun translationModelConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = translationSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun plainModelConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryWordModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = wordModelConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackWordModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = wordModelConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryTranslationModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = translationModelConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackTranslationModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = translationModelConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryVisionModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = plainModelConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackVisionModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = plainModelConfig(ThinkingLevel.MINIMAL)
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

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    override suspend fun explainWord(
        wordOrQuery: String,
        direction: SearchDirection
    ): AiDictionaryExplanation {
        val cleaned = wordOrQuery.trim()
        require(cleaned.isNotEmpty() && cleaned.length <= 160) {
            "Word query must be 1 to 160 characters."
        }
        val promptText = """
            You are LT Dictionary's bilingual English-Bangla lexicographer.
            Analyze the input: "$cleaned" (search direction: ${direction.name}).
            If the input is in Bangla, identify the best matching canonical English word and explain both.
            Provide accurate, verified linguistic information with natural Bengali script (বাংলা), IPA/Bangla pronunciation, synonyms, antonyms, bilingual example sentences, common usage phrases, and word forms.
        """.trimIndent()

        val jsonString = runWithFallback(primaryWordModel, fallbackWordModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptText).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty response.")
        }

        val json = JSONObject(jsonString)
        return AiDictionaryExplanation(
            englishWord = json.optString("englishWord", cleaned),
            banglaMeaning = json.optString("banglaMeaning", ""),
            pronunciation = json.optString("pronunciation", ""),
            partOfSpeech = json.optString("partOfSpeech", ""),
            simpleDefinition = json.optString("simpleDefinition", ""),
            detailedDefinition = json.optString("detailedDefinition", ""),
            banglaExplanation = json.optString("banglaExplanation", ""),
            synonyms = json.optJSONArray("synonyms").toStringList(),
            antonyms = json.optJSONArray("antonyms").toStringList(),
            exampleSentences = json.optJSONArray("exampleSentences").toExampleList(),
            commonUsage = json.optJSONArray("commonUsage").toStringList(),
            wordForms = json.optJSONArray("wordForms").toStringList()
        )
    }

    override suspend fun analyzeAndTranslate(
        text: String,
        mode: String,
        direction: SearchDirection
    ): AiTranslationResult {
        val cleaned = text.trim()
        require(cleaned.isNotEmpty() && cleaned.length <= 1200) {
            "Input text must be between 1 and 1200 characters."
        }
        val promptText = """
            You are LT Dictionary's English-Bangla AI language tutor.
            Task mode: $mode
            Preferred direction: ${direction.label}
            Input text: "$cleaned"
            Provide accurate translation, grammar breakdown, corrected English sentence if applicable, simple Bengali explanation, and key vocabulary items (formatted as "word — বাংলা অর্থ").
        """.trimIndent()

        val jsonString = runWithFallback(primaryTranslationModel, fallbackTranslationModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptText).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty translation response.")
        }

        val json = JSONObject(jsonString)
        return AiTranslationResult(
            sourceText = json.optString("sourceText", cleaned),
            translatedText = json.optString("translatedText", ""),
            detectedDirection = json.optString("detectedDirection", direction.name),
            grammarBreakdown = json.optString("grammarBreakdown", ""),
            correctedSentence = json.optString("correctedSentence", ""),
            simpleBanglaNote = json.optString("simpleBanglaNote", ""),
            keyVocabulary = json.optJSONArray("keyVocabulary").toStringList()
        )
    }

    override suspend fun extractTextFromImage(bitmap: Bitmap): String {
        val prompt = content {
            image(bitmap)
            text("Extract all legible English and Bangla (Bengali) words or sentences from this image. Return clean plain text preserving line breaks.")
        }
        val response = runWithFallback(primaryVisionModel, fallbackVisionModel) { model ->
            model.generateContent(prompt)
        }
        return response.text?.trim().orEmpty().ifBlank {
            throw IllegalStateException("No readable text detected in the image.")
        }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { optString(it).trim().takeIf(String::isNotBlank) }
    }

    private fun JSONArray?.toExampleList(): List<DictionaryExample> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { idx ->
            val obj = optJSONObject(idx) ?: return@mapNotNull null
            DictionaryExample(
                english = obj.optString("english"),
                bangla = obj.optString("bangla")
            )
        }
    }
}
