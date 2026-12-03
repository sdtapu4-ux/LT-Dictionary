package com.example

import com.example.data.repository.QuizEngine
import com.example.domain.model.DataSourceType
import com.example.domain.model.DictionaryEntry
import com.example.domain.model.DictionaryExample
import com.example.domain.model.QuizType
import com.example.domain.model.VocabularyCard
import com.example.domain.model.VocabularyDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizEngineTest {

    private val seedEntries = listOf(
        DictionaryEntry(
            word = "Epic",
            banglaMeaning = "মহাকাব্য, অসাধারণ",
            banglaPronunciation = "এপিক",
            ipa = "/ˈɛpɪk/",
            partOfSpeech = "Noun / Adjective",
            definition = "A long narrative poem about heroic events.",
            banglaExplanation = "বীরত্বপূর্ণ ঘটনা নিয়ে রচিত দীর্ঘ কাব্য।",
            synonyms = listOf("Legendary", "Heroic"),
            antonyms = listOf("Ordinary", "Common"),
            examples = listOf(DictionaryExample("The story was epic.", "গল্পটি ছিল অসাধারণ।")),
            sourceType = DataSourceType.OFFLINE_DICTIONARY,
            difficulty = VocabularyDifficulty.INTERMEDIATE
        ),
        DictionaryEntry(
            word = "Serene",
            banglaMeaning = "শান্ত, প্রশান্ত",
            banglaPronunciation = "সেরিন",
            ipa = "/səˈriːn/",
            partOfSpeech = "Adjective",
            definition = "Calm, peaceful, and untroubled.",
            banglaExplanation = "গভীরভাবে শান্ত ও নির্মল।",
            synonyms = listOf("Calm", "Tranquil"),
            antonyms = listOf("Turbulent", "Chaotic"),
            examples = listOf(DictionaryExample("The lake looked serene at dawn.", "ভোরবেলা হ্রদটি শান্ত দেখাচ্ছিল।")),
            sourceType = DataSourceType.OFFLINE_DICTIONARY,
            difficulty = VocabularyDifficulty.INTERMEDIATE
        ),
        DictionaryEntry(
            word = "Resilient",
            banglaMeaning = "স্থিতিস্থাপক, দৃঢ়চেতা",
            banglaPronunciation = "রেজিলিয়েন্ট",
            ipa = "/rɪˈzɪljənt/",
            partOfSpeech = "Adjective",
            definition = "Able to recover quickly from difficult conditions.",
            banglaExplanation = "কঠিন পরিস্থিতি সামলে ঘুরে দাঁড়াতে সক্ষম।",
            synonyms = listOf("Tough", "Adaptable"),
            antonyms = listOf("Fragile", "Brittle"),
            examples = listOf(DictionaryExample("People remain resilient after storms.", "ঝড়ের পরও মানুষ দৃঢ়চেতা থাকে।")),
            sourceType = DataSourceType.OFFLINE_DICTIONARY,
            difficulty = VocabularyDifficulty.INTERMEDIATE
        ),
        DictionaryEntry(
            word = "Diligent",
            banglaMeaning = "পরিশ্রমী, অধ্যবসায়ী",
            banglaPronunciation = "ডিলিজেন্ট",
            ipa = "/ˈdɪlɪdʒənt/",
            partOfSpeech = "Adjective",
            definition = "Showing care and conscientiousness in work.",
            banglaExplanation = "নিষ্ঠা ও মনোযোগের সাথে পরিশ্রম করে এমন।",
            synonyms = listOf("Industrious", "Hardworking"),
            antonyms = listOf("Lazy", "Careless"),
            examples = listOf(DictionaryExample("Diligent students learn faster.", "পরিশ্রমী শিক্ষার্থীরা দ্রুত শেখে।")),
            sourceType = DataSourceType.OFFLINE_DICTIONARY,
            difficulty = VocabularyDifficulty.INTERMEDIATE
        ),
        DictionaryEntry(
            word = "Empathy",
            banglaMeaning = "সহমর্মিতা, সমানুভূতি",
            banglaPronunciation = "এম্প্যাথি",
            ipa = "/ˈɛmpəθi/",
            partOfSpeech = "Noun",
            definition = "The ability to understand and share the feelings of another.",
            banglaExplanation = "অন্যের অনুভূতি বোঝার ক্ষমতা।",
            synonyms = listOf("Compassion", "Understanding"),
            antonyms = listOf("Apathy", "Callousness"),
            examples = listOf(DictionaryExample("Empathy builds lasting trust.", "সহমর্মিতা স্থায়ী বিশ্বাস গড়ে তোলে।")),
            sourceType = DataSourceType.OFFLINE_DICTIONARY,
            difficulty = VocabularyDifficulty.INTERMEDIATE
        )
    )

    @Test
    fun `all 8 quiz types generate valid questions with 4 options and valid correctIndex`() {
        val cards = seedEntries.mapIndexed { index, entry ->
            VocabularyCard(
                id = "c_$index",
                userId = "u1",
                word = entry.word,
                banglaMeaning = entry.banglaMeaning,
                collectionName = "Core",
                difficulty = entry.difficulty.name
            )
        }

        QuizType.entries.forEach { quizType ->
            val questions = QuizEngine.generateQuestions(
                type = quizType,
                difficulty = VocabularyDifficulty.INTERMEDIATE,
                entries = seedEntries,
                userVocabulary = cards,
                count = 4
            )
            assertTrue("Expected questions for $quizType", questions.isNotEmpty())
            questions.forEach { q ->
                assertEquals("Expected 4 options for ${q.id}", 4, q.options.size)
                assertTrue("Valid correctIndex for ${q.id}", q.correctIndex in 0 until q.options.size)
                assertTrue("Non-empty prompt for ${q.id}", q.prompt.isNotBlank())
            }
        }
    }

    @Test
    fun `empty entry pool returns empty quiz safely`() {
        val questions = QuizEngine.generateQuestions(
            type = QuizType.EN_TO_BN,
            difficulty = VocabularyDifficulty.BEGINNER,
            entries = emptyList(),
            userVocabulary = emptyList()
        )
        assertTrue(questions.isEmpty())
    }
}
