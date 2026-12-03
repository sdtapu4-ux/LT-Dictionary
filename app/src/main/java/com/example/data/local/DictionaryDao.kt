package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DictionaryDao {
    @Query("SELECT * FROM offline_words WHERE wordLower = :wordLower LIMIT 1")
    suspend fun getExactEnglish(wordLower: String): OfflineWordEntity?

    @Query(
        """
        SELECT * FROM offline_words
        WHERE wordLower LIKE :prefix || '%'
           OR wordLower LIKE '%' || :query || '%'
           OR banglaMeaning LIKE '%' || :query || '%'
        ORDER BY CASE WHEN wordLower = :prefix THEN 0 WHEN wordLower LIKE :prefix || '%' THEN 1 ELSE 2 END, word ASC
        LIMIT 25
        """
    )
    suspend fun searchOffline(query: String, prefix: String = query.lowercase()): List<OfflineWordEntity>

    @Query("SELECT * FROM offline_words WHERE isPopular = 1 ORDER BY word ASC LIMIT 12")
    fun observePopularWords(): Flow<List<OfflineWordEntity>>

    @Query("SELECT * FROM offline_words ORDER BY word ASC")
    suspend fun getAllOfflineWords(): List<OfflineWordEntity>

    @Query("SELECT COUNT(*) FROM offline_words")
    fun observeWordCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<OfflineWordEntity>)

    @Query("DELETE FROM offline_words WHERE packId = :packId")
    suspend fun deleteWordsByPack(packId: String)

    @Query("SELECT * FROM offline_packs ORDER BY id ASC")
    fun observePacks(): Flow<List<OfflinePackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPacks(packs: List<OfflinePackEntity>)

    @Query("UPDATE offline_packs SET installed = :installed WHERE id = :packId")
    suspend fun setPackInstalled(packId: String, installed: Boolean)

    @Query("SELECT * FROM local_history ORDER BY timestampMs DESC LIMIT 40")
    fun observeLocalHistory(): Flow<List<LocalHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(item: LocalHistoryEntity)

    @Query("DELETE FROM local_history WHERE queryKey = :queryKey")
    suspend fun deleteHistory(queryKey: String)

    @Query("DELETE FROM local_history")
    suspend fun clearLocalHistory()

    @Query("SELECT * FROM local_bookmarks ORDER BY createdAtMs DESC")
    fun observeLocalBookmarks(): Flow<List<LocalBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(item: LocalBookmarkEntity)

    @Query("DELETE FROM local_bookmarks WHERE wordLower = :wordLower")
    suspend fun deleteBookmark(wordLower: String)

    @Query("SELECT * FROM local_vocabulary ORDER BY nextReviewEpochMs ASC")
    fun observeLocalVocabulary(): Flow<List<LocalVocabularyEntity>>

    @Query("SELECT * FROM local_vocabulary WHERE wordLower = :wordLower LIMIT 1")
    suspend fun getLocalVocabularyByWord(wordLower: String): LocalVocabularyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocalVocabulary(item: LocalVocabularyEntity)

    @Query("DELETE FROM local_vocabulary WHERE wordLower = :wordLower")
    suspend fun deleteLocalVocabularyByWord(wordLower: String)

    @Query("DELETE FROM local_vocabulary WHERE docId = :docId")
    suspend fun deleteLocalVocabularyById(docId: String)

    @Query("SELECT * FROM local_quiz_results ORDER BY createdAtMs DESC LIMIT 25")
    fun observeLocalQuizResults(): Flow<List<LocalQuizResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocalQuizResult(item: LocalQuizResultEntity)

    @Query("SELECT * FROM local_learning_progress ORDER BY dateKey DESC LIMIT 14")
    fun observeLocalProgress(): Flow<List<LocalProgressDayEntity>>

    @Query("SELECT * FROM local_learning_progress WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getLocalProgressDay(dateKey: String): LocalProgressDayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocalProgressDay(item: LocalProgressDayEntity)
}
