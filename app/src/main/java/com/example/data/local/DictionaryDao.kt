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
}
