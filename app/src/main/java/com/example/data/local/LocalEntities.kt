package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "offline_words",
    indices = [
        Index(value = ["wordLower"]),
        Index(value = ["banglaMeaning"]),
        Index(value = ["packId"])
    ]
)
data class OfflineWordEntity(
    @PrimaryKey val wordLower: String,
    val word: String,
    val banglaMeaning: String,
    val banglaPronunciation: String,
    val ipa: String,
    val audioUrl: String,
    val partOfSpeech: String,
    val definition: String,
    val banglaExplanation: String,
    val synonymsJson: String,
    val antonymsJson: String,
    val examplesJson: String,
    val wordFormsJson: String,
    val relatedWordsJson: String,
    val commonPhrasesJson: String,
    val grammarInfo: String,
    val difficulty: String,
    val packId: String,
    val isPopular: Boolean = false
)

@Entity(tableName = "offline_packs")
data class OfflinePackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val entryCount: Int,
    val sizeLabel: String,
    val installed: Boolean
)

@Entity(tableName = "local_history")
data class LocalHistoryEntity(
    @PrimaryKey val queryKey: String,
    val query: String,
    val direction: String,
    val banglaPreview: String,
    val sourceType: String,
    val timestampMs: Long
)

@Entity(tableName = "local_bookmarks")
data class LocalBookmarkEntity(
    @PrimaryKey val wordLower: String,
    val word: String,
    val banglaMeaning: String,
    val partOfSpeech: String,
    val phonetic: String,
    val sourceType: String,
    val createdAtMs: Long
)
