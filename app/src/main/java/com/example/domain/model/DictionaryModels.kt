package com.example.domain.model

enum class SearchDirection(val label: String, val shortLabel: String) {
    EN_TO_BN("English → বাংলা", "EN → BN"),
    BN_TO_EN("বাংলা → English", "BN → EN");

    companion object {
        fun fromRaw(raw: String?): SearchDirection =
            entries.firstOrNull { it.name == raw } ?: EN_TO_BN
    }
}

enum class DataSourceType(val label: String) {
    OFFLINE_DICTIONARY("Offline Dictionary"),
    ONLINE_API("Online Dictionary API"),
    AI_EXPLANATION("AI Explanation");

    companion object {
        fun fromRaw(raw: String?): DataSourceType =
            entries.firstOrNull { it.name == raw } ?: OFFLINE_DICTIONARY
    }
}

enum class AppThemeMode(val label: String) {
    DARK_GLASS("Dark Liquid Glass"),
    LIGHT_GLASS("Light Liquid Glass"),
    AMOLED_BLACK("AMOLED Black"),
    SYSTEM_DEFAULT("System Default");

    companion object {
        fun fromRaw(raw: String?): AppThemeMode =
            entries.firstOrNull { it.name == raw } ?: DARK_GLASS
    }
}

enum class VocabularyDifficulty(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced");

    companion object {
        fun fromRaw(raw: String?): VocabularyDifficulty =
            entries.firstOrNull { it.name == raw } ?: INTERMEDIATE
    }
}

enum class ReviewQuality(val label: String, val sm2Score: Int) {
    NEW("New", 0),
    AGAIN("Again", 1),
    HARD("Hard", 3),
    GOOD("Good", 4),
    EASY("Easy", 5);

    companion object {
        fun fromRaw(raw: String?): ReviewQuality =
            entries.firstOrNull { it.name == raw } ?: NEW
    }
}

enum class QuizType(val label: String) {
    EN_TO_BN("English → Bangla"),
    BN_TO_EN("Bangla → English"),
    MULTIPLE_CHOICE("Multiple Choice"),
    SYNONYMS("Synonyms"),
    ANTONYMS("Antonyms"),
    FILL_IN_BLANKS("Fill in the Blanks"),
    CORRECT_WORD("Correct Word Selection"),
    VOCAB_REVISION("Vocabulary Revision");

    companion object {
        fun fromRaw(raw: String?): QuizType =
            entries.firstOrNull { it.name == raw } ?: EN_TO_BN
    }
}

data class DictionaryExample(
    val english: String = "",
    val bangla: String = ""
)

data class DictionaryEntry(
    val word: String,
    val banglaMeaning: String,
    val banglaPronunciation: String,
    val ipa: String,
    val audioUrl: String = "",
    val partOfSpeech: String,
    val definition: String,
    val banglaExplanation: String,
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
    val examples: List<DictionaryExample> = emptyList(),
    val wordForms: List<String> = emptyList(),
    val relatedWords: List<String> = emptyList(),
    val commonPhrases: List<String> = emptyList(),
    val grammarInfo: String = "",
    val sourceType: DataSourceType = DataSourceType.OFFLINE_DICTIONARY,
    val difficulty: VocabularyDifficulty = VocabularyDifficulty.INTERMEDIATE
)

data class AiDictionaryExplanation(
    val englishWord: String,
    val banglaMeaning: String,
    val pronunciation: String,
    val partOfSpeech: String,
    val simpleDefinition: String,
    val detailedDefinition: String,
    val banglaExplanation: String,
    val synonyms: List<String>,
    val antonyms: List<String>,
    val exampleSentences: List<DictionaryExample>,
    val commonUsage: List<String>,
    val wordForms: List<String>
)

data class AiTranslationResult(
    val sourceText: String,
    val translatedText: String,
    val detectedDirection: String,
    val grammarBreakdown: String,
    val correctedSentence: String,
    val simpleBanglaNote: String,
    val keyVocabulary: List<String>
)

data class LocalLearningSummary(
    val dailyGoal: Int = 15,
    val streakDays: Int = 1,
    val wordsLearnedToday: Int = 0,
    val lastActiveDate: String = ""
)

data class BookmarkItem(
    val id: String = "",
    val word: String = "",
    val banglaMeaning: String = "",
    val partOfSpeech: String = "",
    val phonetic: String = "",
    val notes: String = "",
    val sourceType: String = DataSourceType.OFFLINE_DICTIONARY.name
)

data class SearchHistoryItem(
    val id: String = "",
    val query: String = "",
    val direction: String = SearchDirection.EN_TO_BN.name,
    val banglaPreview: String = "",
    val sourceType: String = DataSourceType.OFFLINE_DICTIONARY.name
)

data class VocabularyCard(
    val id: String = "",
    val word: String = "",
    val banglaMeaning: String = "",
    val collectionName: String = "Daily Essentials",
    val difficulty: String = VocabularyDifficulty.INTERMEDIATE.name,
    val notes: String = "",
    val phonetic: String = "",
    val partOfSpeech: String = "",
    val repetitions: Long = 0L,
    val intervalDays: Long = 0L,
    val easeFactor: Double = 2.5,
    val nextReviewEpochMs: Long = 0L,
    val lastQuality: String = ReviewQuality.NEW.name
)

data class QuizResultRecord(
    val id: String = "",
    val quizType: String = QuizType.EN_TO_BN.name,
    val difficulty: String = VocabularyDifficulty.INTERMEDIATE.name,
    val totalQuestions: Long = 0L,
    val correctCount: Long = 0L,
    val scorePercent: Long = 0L,
    val durationSeconds: Long = 0L
)

data class LearningProgressDay(
    val id: String = "",
    val dateKey: String = "",
    val wordsReviewed: Long = 0L,
    val wordsSearched: Long = 0L,
    val quizzesCompleted: Long = 0L,
    val goalTarget: Long = 15L
)

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val subtitle: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val relatedWord: String
)

data class OfflinePackInfo(
    val id: String,
    val title: String,
    val description: String,
    val entryCount: Int,
    val sizeLabel: String,
    val installed: Boolean
)

fun localStableId(prefix: String, raw: String): String {
    val cleaned = raw.trim()
        .lowercase()
        .replace(Regex("[^a-z0-9]+"), "_")
        .trim('_')
    val hash = raw.hashCode().toUInt().toString(16)
    val base = if (cleaned.isNotEmpty()) "${prefix}_${cleaned.take(40)}_$hash" else "${prefix}_$hash"
    return base.take(120)
}
