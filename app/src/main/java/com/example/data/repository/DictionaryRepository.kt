package com.example.data.repository

import android.util.Log
import com.example.core.firebase.OperationType
import com.example.core.firebase.handleFirestoreError
import com.example.data.local.DictionaryDao
import com.example.data.local.LocalBookmarkEntity
import com.example.data.local.LocalHistoryEntity
import com.example.data.local.LocalProgressDayEntity
import com.example.data.local.LocalQuizResultEntity
import com.example.data.local.LocalVocabularyEntity
import com.example.data.local.OfflinePackEntity
import com.example.data.local.OfflineSeedData
import com.example.data.remote.AiDictionaryProvider
import com.example.data.remote.OnlineDictionaryProvider
import com.example.domain.model.DataSourceType
import com.example.domain.model.DictionaryEntry
import com.example.domain.model.DictionaryExample
import com.example.domain.model.LearningProgressDay
import com.example.domain.model.OfflinePackInfo
import com.example.domain.model.QuizResultRecord
import com.example.domain.model.QuizType
import com.example.domain.model.ReviewQuality
import com.example.domain.model.SearchDirection
import com.example.domain.model.VocabularyCard
import com.example.domain.model.VocabularyDifficulty
import com.example.domain.model.safeFirestoreDocId
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface SearchLookupResult {
    data class Found(val entry: DictionaryEntry) : SearchLookupResult
    data class Suggestions(val query: String, val items: List<DictionaryEntry>) : SearchLookupResult
    data class NotFound(val query: String, val reason: String) : SearchLookupResult
}

class DictionaryRepository(
    private val dao: DictionaryDao,
    private val onlineProvider: OnlineDictionaryProvider,
    private val aiProvider: AiDictionaryProvider,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val memoryCache = LinkedHashMap<String, DictionaryEntry>(64, 0.75f, true)

    suspend fun ensureSeeded() {
        val currentPacks = OfflineSeedData.defaultPacks
        val existingWords = dao.getAllOfflineWords()
        if (existingWords.isEmpty()) {
            dao.insertPacks(currentPacks)
            dao.insertWords(OfflineSeedData.entriesForPack(OfflineSeedData.PACK_CORE))
        }
    }

    fun observePopularWords(): Flow<List<DictionaryEntry>> =
        dao.observePopularWords().map { list -> list.map { OfflineSeedData.toDomain(it) } }

    fun observeOfflineWordCount(): Flow<Int> = dao.observeWordCount()

    fun observeOfflinePacks(): Flow<List<OfflinePackInfo>> =
        dao.observePacks().map { packs ->
            packs.map {
                OfflinePackInfo(
                    id = it.id,
                    title = it.title,
                    description = it.description,
                    entryCount = it.entryCount,
                    sizeLabel = it.sizeLabel,
                    installed = it.installed
                )
            }
        }

    fun observeLocalHistory(): Flow<List<LocalHistoryEntity>> = dao.observeLocalHistory()
    fun observeLocalBookmarks(): Flow<List<LocalBookmarkEntity>> = dao.observeLocalBookmarks()

    suspend fun installPack(packId: String) {
        val words = OfflineSeedData.entriesForPack(packId)
        if (words.isNotEmpty()) {
            dao.insertWords(words)
            dao.setPackInstalled(packId, true)
        }
    }

    suspend fun uninstallPack(packId: String) {
        if (packId == OfflineSeedData.PACK_CORE) return
        dao.deleteWordsByPack(packId)
        dao.setPackInstalled(packId, false)
    }

    suspend fun getWordOfTheDay(): DictionaryEntry {
        ensureSeeded()
        val all = dao.getAllOfflineWords()
        if (all.isEmpty()) {
            return OfflineSeedData.toDomain(OfflineSeedData.entriesForPack(OfflineSeedData.PACK_CORE).first())
        }
        val dayIndex = ((System.currentTimeMillis() / 86_400_000L) % all.size).toInt().coerceAtLeast(0)
        return OfflineSeedData.toDomain(all[dayIndex])
    }

    suspend fun getSuggestions(query: String): List<DictionaryEntry> {
        ensureSeeded()
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return dao.searchOffline(trimmed).map { OfflineSeedData.toDomain(it) }
    }

    suspend fun lookupWord(
        rawQuery: String,
        direction: SearchDirection,
        allowNetwork: Boolean = true
    ): SearchLookupResult {
        ensureSeeded()
        val query = rawQuery.trim()
        if (query.isEmpty()) {
            return SearchLookupResult.NotFound("", "Enter an English or Bangla word to search.")
        }
        val cacheKey = "${direction.name}:${query.lowercase()}"
        memoryCache[cacheKey]?.let { return SearchLookupResult.Found(it) }

        // 1. Offline Room database exact match
        val exactOffline = dao.getExactEnglish(query.lowercase())
        if (exactOffline != null) {
            val domain = OfflineSeedData.toDomain(exactOffline, DataSourceType.OFFLINE_DICTIONARY)
            memoryCache[cacheKey] = domain
            return SearchLookupResult.Found(domain)
        }

        // 2. Offline partial / Bangla match
        val offlineMatches = dao.searchOffline(query)
        val banglaExact = offlineMatches.firstOrNull {
            it.banglaMeaning.contains(query, ignoreCase = true)
        }
        if (direction == SearchDirection.BN_TO_EN && banglaExact != null) {
            val domain = OfflineSeedData.toDomain(banglaExact, DataSourceType.OFFLINE_DICTIONARY)
            memoryCache[cacheKey] = domain
            return SearchLookupResult.Found(domain)
        }

        if (!allowNetwork) {
            return if (offlineMatches.isNotEmpty()) {
                SearchLookupResult.Suggestions(query, offlineMatches.map { OfflineSeedData.toDomain(it) })
            } else {
                SearchLookupResult.NotFound(
                    query,
                    "Word \"$query\" is not in the installed offline packs. Connect to the internet or ask AI Explanation."
                )
            }
        }

        // 3. Shared Firestore dictionaryCache lookup (authenticated)
        val currentUid = auth.currentUser?.uid
        if (!currentUid.isNullOrBlank()) {
            try {
                val docId = safeFirestoreDocId("word", query.lowercase())
                val cachedDoc = firestore.collection("dictionaryCache").document(docId).get().await()
                if (cachedDoc.exists()) {
                    val data = cachedDoc.data
                    if (data != null) {
                        val cachedEntry = mapCacheDocToEntry(data)
                        if (cachedEntry != null) {
                            memoryCache[cacheKey] = cachedEntry
                            dao.insertWords(listOf(OfflineSeedData.fromDomain(cachedEntry)))
                            return SearchLookupResult.Found(cachedEntry)
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("DictionaryRepo", "Firestore cache check skipped: ${e.message}")
            }
        }

        // 4. Online Dictionary API + Bilingual Translation Provider
        try {
            val englishQuery = if (direction == SearchDirection.BN_TO_EN) {
                onlineProvider.translateText(query, "bn", "en")
                    ?.split(" ")
                    ?.firstOrNull()
                    ?.replace(Regex("[^a-zA-Z-]"), "")
                    ?: query
            } else {
                query
            }

            val apiDto = onlineProvider.fetchEnglishWord(englishQuery)
            if (apiDto != null && apiDto.meanings.isNotEmpty()) {
                val primaryMeaning = apiDto.meanings.first()
                val primaryDef = primaryMeaning.definitions.firstOrNull()?.definition ?: "Verified English lexical entry."
                val ipaText = apiDto.phonetic ?: apiDto.phonetics.firstOrNull { !it.text.isNullOrBlank() }?.text.orEmpty()
                val audioUrl = apiDto.phonetics.firstOrNull { !it.audio.isNullOrBlank() }?.audio.orEmpty()

                val translatedWordBn = onlineProvider.translateText(apiDto.word, "en", "bn")
                    ?: if (direction == SearchDirection.BN_TO_EN) query else "অনুবাদ অনুপলব্ধ"
                val translatedDefBn = onlineProvider.translateText(primaryDef.take(280), "en", "bn") ?: ""

                val examples = primaryMeaning.definitions.mapNotNull { def ->
                    val ex = def.example?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    val exBn = onlineProvider.translateText(ex.take(220), "en", "bn").orEmpty()
                    DictionaryExample(english = ex, bangla = exBn)
                }.take(3)

                val synonyms = (primaryMeaning.synonyms + primaryMeaning.definitions.flatMap { it.synonyms })
                    .distinct().take(8)
                val antonyms = (primaryMeaning.antonyms + primaryMeaning.definitions.flatMap { it.antonyms })
                    .distinct().take(8)

                val entry = DictionaryEntry(
                    word = apiDto.word.replaceFirstChar { it.uppercase() },
                    banglaMeaning = translatedWordBn,
                    banglaPronunciation = "",
                    ipa = ipaText,
                    audioUrl = audioUrl,
                    partOfSpeech = apiDto.meanings.joinToString(" / ") { it.partOfSpeech.replaceFirstChar { c -> c.uppercase() } },
                    definition = primaryDef,
                    banglaExplanation = translatedDefBn.ifBlank { translatedWordBn },
                    synonyms = synonyms,
                    antonyms = antonyms,
                    examples = examples,
                    wordForms = emptyList(),
                    relatedWords = emptyList(),
                    commonPhrases = emptyList(),
                    grammarInfo = "Retrieved from verified Free Dictionary API (${apiDto.meanings.size} sense group(s)).",
                    sourceType = DataSourceType.ONLINE_API,
                    difficulty = VocabularyDifficulty.INTERMEDIATE
                )
                memoryCache[cacheKey] = entry
                dao.insertWords(listOf(OfflineSeedData.fromDomain(entry)))
                cacheEntryInFirestore(entry)
                return SearchLookupResult.Found(entry)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("DictionaryRepo", "Online API lookup failed for $query: ${e.message}")
            if (offlineMatches.isNotEmpty()) {
                return SearchLookupResult.Suggestions(query, offlineMatches.map { OfflineSeedData.toDomain(it) })
            }
            return SearchLookupResult.NotFound(
                query,
                "Could not reach online dictionary (${e.localizedMessage ?: "network error"}). Try an offline word or AI Explanation."
            )
        }

        if (offlineMatches.isNotEmpty()) {
            return SearchLookupResult.Suggestions(query, offlineMatches.map { OfflineSeedData.toDomain(it) })
        }

        return SearchLookupResult.NotFound(
            query,
            "No verified dictionary entry found for \"$query\". You can request an AI Explanation below."
        )
    }

    suspend fun fetchAiExplanationEntry(query: String, direction: SearchDirection): DictionaryEntry {
        val ai = aiProvider.explainWord(query, direction)
        return DictionaryEntry(
            word = ai.englishWord.ifBlank { query },
            banglaMeaning = ai.banglaMeaning,
            banglaPronunciation = ai.pronunciation,
            ipa = "",
            partOfSpeech = ai.partOfSpeech,
            definition = ai.detailedDefinition.ifBlank { ai.simpleDefinition },
            banglaExplanation = ai.banglaExplanation,
            synonyms = ai.synonyms,
            antonyms = ai.antonyms,
            examples = ai.exampleSentences,
            wordForms = ai.wordForms,
            relatedWords = emptyList(),
            commonPhrases = ai.commonUsage,
            grammarInfo = "Generated by Gemini via Firebase AI Logic. Verify critical usage.",
            sourceType = DataSourceType.AI_EXPLANATION,
            difficulty = VocabularyDifficulty.INTERMEDIATE
        )
    }

    suspend fun recordLocalHistory(query: String, direction: SearchDirection, entry: DictionaryEntry) {
        dao.upsertHistory(
            LocalHistoryEntity(
                queryKey = query.trim().lowercase(),
                query = entry.word,
                direction = direction.name,
                banglaPreview = entry.banglaMeaning,
                sourceType = entry.sourceType.name,
                timestampMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveLocalBookmark(entry: DictionaryEntry) {
        dao.upsertBookmark(
            LocalBookmarkEntity(
                wordLower = entry.word.lowercase(),
                word = entry.word,
                banglaMeaning = entry.banglaMeaning,
                partOfSpeech = entry.partOfSpeech,
                phonetic = entry.ipa.ifBlank { entry.banglaPronunciation },
                sourceType = entry.sourceType.name,
                createdAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeLocalBookmark(word: String) {
        dao.deleteBookmark(word.lowercase())
    }

    suspend fun deleteLocalHistory(queryKey: String) {
        dao.deleteHistory(queryKey)
    }

    suspend fun clearLocalHistory() {
        dao.clearLocalHistory()
    }

    fun observeLocalVocabulary(ownerId: String): Flow<List<VocabularyCard>> =
        dao.observeLocalVocabulary().map { list ->
            list.map {
                VocabularyCard(
                    id = it.docId,
                    userId = ownerId,
                    word = it.word,
                    banglaMeaning = it.banglaMeaning,
                    collectionName = it.collectionName,
                    difficulty = it.difficulty,
                    notes = it.notes,
                    phonetic = it.phonetic,
                    partOfSpeech = it.partOfSpeech,
                    repetitions = it.repetitions,
                    intervalDays = it.intervalDays,
                    easeFactor = it.easeFactor,
                    nextReviewEpochMs = it.nextReviewEpochMs,
                    lastQuality = it.lastQuality
                )
            }
        }

    suspend fun saveLocalVocabularyWord(
        word: String,
        banglaMeaning: String,
        collectionName: String,
        difficulty: VocabularyDifficulty,
        phonetic: String = "",
        partOfSpeech: String = "",
        notes: String = ""
    ) {
        val cleanedWord = word.trim()
        val key = cleanedWord.lowercase()
        val existing = dao.getLocalVocabularyByWord(key)
        val now = System.currentTimeMillis()
        val entity = if (existing != null) {
            existing.copy(
                banglaMeaning = banglaMeaning.trim().take(500),
                collectionName = collectionName.trim().ifBlank { "Daily Essentials" }.take(64),
                difficulty = difficulty.name,
                notes = notes.trim().take(500),
                phonetic = phonetic.trim().take(120),
                partOfSpeech = partOfSpeech.trim().take(64)
            )
        } else {
            LocalVocabularyEntity(
                wordLower = key,
                docId = safeFirestoreDocId("vocab", cleanedWord),
                word = cleanedWord.take(120),
                banglaMeaning = banglaMeaning.trim().take(500),
                collectionName = collectionName.trim().ifBlank { "Daily Essentials" }.take(64),
                difficulty = difficulty.name,
                notes = notes.trim().take(500),
                phonetic = phonetic.trim().take(120),
                partOfSpeech = partOfSpeech.trim().take(64),
                repetitions = 0L,
                intervalDays = 0L,
                easeFactor = 2.5,
                nextReviewEpochMs = now,
                lastQuality = ReviewQuality.NEW.name,
                createdAtMs = now
            )
        }
        dao.upsertLocalVocabulary(entity)
    }

    suspend fun updateLocalVocabularyReview(card: VocabularyCard, quality: ReviewQuality) {
        val updated = VocabularySrsEngine.applyReview(card, quality)
        val key = card.word.trim().lowercase()
        val existing = dao.getLocalVocabularyByWord(key)
        val entity = (existing ?: LocalVocabularyEntity(
            wordLower = key,
            docId = card.id.ifBlank { safeFirestoreDocId("vocab", card.word) },
            word = card.word,
            banglaMeaning = card.banglaMeaning,
            collectionName = card.collectionName,
            difficulty = card.difficulty,
            notes = card.notes,
            phonetic = card.phonetic,
            partOfSpeech = card.partOfSpeech,
            repetitions = 0L,
            intervalDays = 0L,
            easeFactor = 2.5,
            nextReviewEpochMs = System.currentTimeMillis(),
            lastQuality = ReviewQuality.NEW.name,
            createdAtMs = System.currentTimeMillis()
        )).copy(
            repetitions = updated.repetitions,
            intervalDays = updated.intervalDays,
            easeFactor = updated.easeFactor,
            nextReviewEpochMs = updated.nextReviewEpochMs,
            lastQuality = updated.lastQuality
        )
        dao.upsertLocalVocabulary(entity)
    }

    suspend fun deleteLocalVocabulary(card: VocabularyCard) {
        if (card.id.isNotBlank()) {
            dao.deleteLocalVocabularyById(card.id)
        }
        dao.deleteLocalVocabularyByWord(card.word.trim().lowercase())
    }

    fun observeLocalQuizResults(ownerId: String): Flow<List<QuizResultRecord>> =
        dao.observeLocalQuizResults().map { list ->
            list.map {
                QuizResultRecord(
                    id = it.id,
                    userId = ownerId,
                    quizType = it.quizType,
                    difficulty = it.difficulty,
                    totalQuestions = it.totalQuestions,
                    correctCount = it.correctCount,
                    scorePercent = it.scorePercent,
                    durationSeconds = it.durationSeconds
                )
            }
        }

    suspend fun saveLocalQuizResult(
        quizType: QuizType,
        difficulty: VocabularyDifficulty,
        totalQuestions: Int,
        correctCount: Int,
        durationSeconds: Int
    ) {
        val safeTotal = totalQuestions.coerceIn(1, 100)
        val safeCorrect = correctCount.coerceIn(0, safeTotal)
        val scorePercent = ((safeCorrect * 100.0) / safeTotal).toInt().coerceIn(0, 100)
        val now = System.currentTimeMillis()
        dao.insertLocalQuizResult(
            LocalQuizResultEntity(
                id = safeFirestoreDocId("quiz", "${quizType.name}_$now"),
                quizType = quizType.name,
                difficulty = difficulty.name,
                totalQuestions = safeTotal.toLong(),
                correctCount = safeCorrect.toLong(),
                scorePercent = scorePercent.toLong(),
                durationSeconds = durationSeconds.coerceIn(0, 36000).toLong(),
                createdAtMs = now
            )
        )
    }

    fun observeLocalLearningProgress(ownerId: String): Flow<List<LearningProgressDay>> =
        dao.observeLocalProgress().map { list ->
            list.map {
                LearningProgressDay(
                    id = it.dateKey,
                    userId = ownerId,
                    dateKey = it.dateKey,
                    wordsReviewed = it.wordsReviewed,
                    wordsSearched = it.wordsSearched,
                    quizzesCompleted = it.quizzesCompleted,
                    goalTarget = it.goalTarget
                )
            }
        }

    suspend fun incrementLocalDailyStat(
        reviewedDelta: Long = 0L,
        searchedDelta: Long = 0L,
        quizzesDelta: Long = 0L,
        goalTarget: Long = 15L
    ) {
        val key = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val current = dao.getLocalProgressDay(key)
        val updated = LocalProgressDayEntity(
            dateKey = key,
            wordsReviewed = (current?.wordsReviewed ?: 0L) + reviewedDelta,
            wordsSearched = (current?.wordsSearched ?: 0L) + searchedDelta,
            quizzesCompleted = (current?.quizzesCompleted ?: 0L) + quizzesDelta,
            goalTarget = goalTarget.coerceIn(1L, 500L)
        )
        dao.upsertLocalProgressDay(updated)
    }

    private suspend fun cacheEntryInFirestore(entry: DictionaryEntry) {
        val uid = auth.currentUser?.uid ?: return
        val docId = safeFirestoreDocId("word", entry.word.lowercase())
        val path = "dictionaryCache/$docId"
        try {
            val payload = mapOf(
                "word" to entry.word.take(120),
                "wordLower" to entry.word.lowercase().take(120),
                "banglaMeaning" to entry.banglaMeaning.take(600),
                "pronunciationBn" to entry.banglaPronunciation.take(160).takeIf { it.isNotBlank() },
                "ipa" to entry.ipa.take(120).takeIf { it.isNotBlank() },
                "partOfSpeech" to entry.partOfSpeech.ifBlank { "Unknown" }.take(80),
                "definition" to entry.definition.ifBlank { entry.banglaMeaning }.take(2000),
                "banglaExplanation" to entry.banglaExplanation.take(2000).takeIf { it.isNotBlank() },
                "synonyms" to entry.synonyms.take(25),
                "antonyms" to entry.antonyms.take(25),
                "examples" to entry.examples.map { "${it.english} — ${it.bangla}" }.take(15),
                "sourceType" to entry.sourceType.name,
                "sharedPublic" to true,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            firestore.collection("dictionaryCache").document(docId).set(payload).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun mapCacheDocToEntry(data: Map<String, Any>): DictionaryEntry? {
        val word = data["word"] as? String ?: return null
        val bangla = data["banglaMeaning"] as? String ?: return null
        val rawExamples = (data["examples"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val parsedExamples = rawExamples.map { line ->
            val parts = line.split(" — ", limit = 2)
            DictionaryExample(
                english = parts.getOrNull(0).orEmpty(),
                bangla = parts.getOrNull(1).orEmpty()
            )
        }
        return DictionaryEntry(
            word = word,
            banglaMeaning = bangla,
            banglaPronunciation = (data["pronunciationBn"] as? String).orEmpty(),
            ipa = (data["ipa"] as? String).orEmpty(),
            partOfSpeech = (data["partOfSpeech"] as? String).orEmpty(),
            definition = (data["definition"] as? String).orEmpty(),
            banglaExplanation = (data["banglaExplanation"] as? String).orEmpty(),
            synonyms = (data["synonyms"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            antonyms = (data["antonyms"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            examples = parsedExamples,
            sourceType = DataSourceType.fromRaw(data["sourceType"] as? String)
        )
    }

    suspend fun getAllOfflineEntries(): List<DictionaryEntry> {
        ensureSeeded()
        return dao.getAllOfflineWords().map { OfflineSeedData.toDomain(it) }
    }
}
