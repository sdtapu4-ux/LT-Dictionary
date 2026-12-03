package com.example.data.repository

import com.example.core.firebase.OperationType
import com.example.core.firebase.handleFirestoreError
import com.example.domain.model.AppThemeMode
import com.example.domain.model.BookmarkItem
import com.example.domain.model.DictionaryEntry
import com.example.domain.model.LearningProgressDay
import com.example.domain.model.QuizResultRecord
import com.example.domain.model.QuizType
import com.example.domain.model.ReviewQuality
import com.example.domain.model.SearchDirection
import com.example.domain.model.SearchHistoryItem
import com.example.domain.model.UserProfile
import com.example.domain.model.VocabularyCard
import com.example.domain.model.VocabularyDifficulty
import com.example.domain.model.safeFirestoreDocId
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UserSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    suspend fun ensureUserProfile(): Result<Unit> {
        val currentUser = auth.currentUser
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        val uid = currentUser.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            val displayName = currentUser.displayName?.takeIf { it.isNotBlank() }?.take(100)
                ?: currentUser.email?.substringBefore("@")?.take(100)
                ?: "LT Learner"
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "email" to currentUser.email?.take(254),
                    "photoURL" to currentUser.photoUrl?.toString()?.take(500),
                    "preferredLanguage" to SearchDirection.EN_TO_BN.name,
                    "theme" to AppThemeMode.DARK_GLASS.name,
                    "learningGoal" to 15L,
                    "reducedMotion" to false,
                    "streakDays" to 1L,
                    "wordsLearnedToday" to 0L,
                    "lastActiveDate" to todayKey(),
                    "lastLoginAt" to FieldValue.serverTimestamp(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            } else {
                val updatePayload = mapOf(
                    "displayName" to displayName,
                    "email" to currentUser.email?.take(254),
                    "photoURL" to currentUser.photoUrl?.toString()?.take(500),
                    "lastLoginAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateSettings(
        preferredDirection: SearchDirection? = null,
        themeMode: AppThemeMode? = null,
        learningGoal: Int? = null,
        reducedMotion: Boolean? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            preferredDirection?.let { updates["preferredLanguage"] = it.name }
            themeMode?.let { updates["theme"] = it.name }
            learningGoal?.let { updates["learningGoal"] = it.coerceIn(1, 500).toLong() }
            reducedMotion?.let { updates["reducedMotion"] = it }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeBookmarks(userId: String): Flow<List<BookmarkItem>> = flow {
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(BookmarkItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleBookmark(entry: DictionaryEntry, currentlyBookmarked: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = safeFirestoreDocId("bm", entry.word)
        val path = "users/$uid/bookmarks/$docId"
        return try {
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(docId)
            if (currentlyBookmarked) {
                docRef.delete().await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "word" to entry.word.take(120),
                    "banglaMeaning" to entry.banglaMeaning.ifBlank { entry.definition }.take(500),
                    "partOfSpeech" to entry.partOfSpeech.ifBlank { "Word" }.take(64),
                    "phonetic" to entry.ipa.ifBlank { entry.banglaPronunciation }.take(120).takeIf { it.isNotBlank() },
                    "sourceType" to entry.sourceType.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeSearchHistory(userId: String): Flow<List<SearchHistoryItem>> = flow {
        val path = "users/$userId/searchHistory"
        emitAll(
            db.collection("users").document(userId).collection("searchHistory")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SearchHistoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun recordSearchHistory(
        query: String,
        direction: SearchDirection,
        entry: DictionaryEntry
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = safeFirestoreDocId("hist", "${query.lowercase()}_${System.currentTimeMillis()}")
        val path = "users/$uid/searchHistory/$docId"
        return try {
            val payload = mapOf(
                "userId" to uid,
                "query" to entry.word.take(160),
                "direction" to direction.name,
                "banglaPreview" to entry.banglaMeaning.take(400),
                "sourceType" to entry.sourceType.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("searchHistory").document(docId).set(payload).await()
            incrementDailyStat(uid, searchedDelta = 1L)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteHistoryItem(docId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/searchHistory/$docId"
        return try {
            db.collection("users").document(uid).collection("searchHistory").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeVocabulary(userId: String): Flow<List<VocabularyCard>> = flow {
        val path = "users/$userId/vocabulary"
        emitAll(
            db.collection("users").document(userId).collection("vocabulary")
                .orderBy("nextReviewEpochMs", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(VocabularyCard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addVocabularyWord(
        word: String,
        banglaMeaning: String,
        collectionName: String,
        difficulty: VocabularyDifficulty,
        phonetic: String = "",
        partOfSpeech: String = "",
        notes: String = ""
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        require(word.trim().isNotEmpty() && banglaMeaning.trim().isNotEmpty()) {
            "Word and Bangla meaning are required."
        }
        val docId = safeFirestoreDocId("vocab", word)
        val path = "users/$uid/vocabulary/$docId"
        return try {
            val docRef = db.collection("users").document(uid).collection("vocabulary").document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mapOf(
                    "banglaMeaning" to banglaMeaning.trim().take(500),
                    "collectionName" to collectionName.trim().ifBlank { "Daily Essentials" }.take(64),
                    "difficulty" to difficulty.name,
                    "notes" to notes.trim().take(500).takeIf { it.isNotBlank() },
                    "phonetic" to phonetic.trim().take(120).takeIf { it.isNotBlank() },
                    "partOfSpeech" to partOfSpeech.trim().take(64).takeIf { it.isNotBlank() },
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "word" to word.trim().take(120),
                    "banglaMeaning" to banglaMeaning.trim().take(500),
                    "collectionName" to collectionName.trim().ifBlank { "Daily Essentials" }.take(64),
                    "difficulty" to difficulty.name,
                    "notes" to notes.trim().take(500).takeIf { it.isNotBlank() },
                    "phonetic" to phonetic.trim().take(120).takeIf { it.isNotBlank() },
                    "partOfSpeech" to partOfSpeech.trim().take(64).takeIf { it.isNotBlank() },
                    "repetitions" to 0L,
                    "intervalDays" to 0L,
                    "easeFactor" to 2.5,
                    "nextReviewEpochMs" to System.currentTimeMillis(),
                    "lastQuality" to ReviewQuality.NEW.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewVocabularyCard(card: VocabularyCard, quality: ReviewQuality): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = card.id.ifBlank { safeFirestoreDocId("vocab", card.word) }
        val path = "users/$uid/vocabulary/$docId"
        return try {
            val updated = VocabularySrsEngine.applyReview(card, quality)
            val updates = mapOf(
                "repetitions" to updated.repetitions,
                "intervalDays" to updated.intervalDays,
                "easeFactor" to updated.easeFactor,
                "nextReviewEpochMs" to updated.nextReviewEpochMs,
                "lastQuality" to updated.lastQuality,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("vocabulary").document(docId).update(updates).await()
            incrementDailyStat(uid, reviewedDelta = 1L)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteVocabularyCard(docId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/vocabulary/$docId"
        return try {
            db.collection("users").document(uid).collection("vocabulary").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeQuizResults(userId: String): Flow<List<QuizResultRecord>> = flow {
        val path = "users/$userId/quizResults"
        emitAll(
            db.collection("users").document(userId).collection("quizResults")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(25)
                .snapshots()
                .map { snap ->
                    snap.toObjects(QuizResultRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveQuizResult(
        quizType: QuizType,
        difficulty: VocabularyDifficulty,
        totalQuestions: Int,
        correctCount: Int,
        durationSeconds: Int
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeTotal = totalQuestions.coerceIn(1, 100)
        val safeCorrect = correctCount.coerceIn(0, safeTotal)
        val scorePercent = ((safeCorrect * 100.0) / safeTotal).toInt().coerceIn(0, 100)
        val docId = safeFirestoreDocId("quiz", "${quizType.name}_${System.currentTimeMillis()}")
        val path = "users/$uid/quizResults/$docId"
        return try {
            val payload = mapOf(
                "userId" to uid,
                "quizType" to quizType.name,
                "difficulty" to difficulty.name,
                "totalQuestions" to safeTotal.toLong(),
                "correctCount" to safeCorrect.toLong(),
                "scorePercent" to scorePercent.toLong(),
                "durationSeconds" to durationSeconds.coerceIn(0, 36000).toLong(),
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("quizResults").document(docId).set(payload).await()
            incrementDailyStat(uid, quizzesDelta = 1L)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeLearningProgress(userId: String): Flow<List<LearningProgressDay>> = flow {
        val path = "users/$userId/learningProgress"
        emitAll(
            db.collection("users").document(userId).collection("learningProgress")
                .orderBy("dateKey", Query.Direction.DESCENDING)
                .limit(14)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LearningProgressDay::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    private suspend fun incrementDailyStat(
        uid: String,
        reviewedDelta: Long = 0L,
        searchedDelta: Long = 0L,
        quizzesDelta: Long = 0L
    ) {
        val dateKey = todayKey()
        val docId = safeFirestoreDocId("day", dateKey)
        val docRef = db.collection("users").document(uid).collection("learningProgress").document(docId)
        try {
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "dateKey" to dateKey,
                    "wordsReviewed" to reviewedDelta,
                    "wordsSearched" to searchedDelta,
                    "quizzesCompleted" to quizzesDelta,
                    "goalTarget" to 15L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (reviewedDelta > 0) updates["wordsReviewed"] = FieldValue.increment(reviewedDelta)
                if (searchedDelta > 0) updates["wordsSearched"] = FieldValue.increment(searchedDelta)
                if (quizzesDelta > 0) updates["quizzesCompleted"] = FieldValue.increment(quizzesDelta)
                docRef.update(updates).await()
            }
            if (reviewedDelta > 0) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "wordsLearnedToday" to FieldValue.increment(reviewedDelta),
                        "lastActiveDate" to dateKey,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
        }
    }

    suspend fun deleteAccountData(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        return try {
            val subcollections = listOf("bookmarks", "searchHistory", "vocabulary", "quizResults", "learningProgress")
            for (sub in subcollections) {
                val docs = db.collection("users").document(uid).collection(sub).get().await()
                docs.documents.forEach { it.reference.delete().await() }
            }
            db.collection("users").document(uid).delete().await()
            user.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid")
            Result.failure(e)
        }
    }
}
