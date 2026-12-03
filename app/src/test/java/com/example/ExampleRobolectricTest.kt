package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.DictionaryDatabase
import com.example.data.local.OfflineSeedData
import com.example.data.remote.AiDictionaryProvider
import com.example.data.remote.FreeDictEntryDto
import com.example.data.remote.OnlineDictionaryProvider
import com.example.data.repository.DictionaryRepository
import com.example.data.repository.SearchLookupResult
import com.example.domain.model.AiDictionaryExplanation
import com.example.domain.model.AiTranslationResult
import com.example.domain.model.AppThemeMode
import com.example.domain.model.LocalLearningSummary
import com.example.domain.model.SearchDirection
import com.example.ui.home.HomeDashboardScreen
import com.example.ui.theme.LTDictionaryTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: DictionaryDatabase
    private lateinit var context: Context

    @Before
    fun setupDb() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DictionaryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app identity string matches LT Dictionary`() {
        assertEquals("LT Dictionary", context.getString(R.string.app_name))
    }

    @Test
    fun `bundled offline packs match declared entry counts`() {
        OfflineSeedData.defaultPacks.forEach { pack ->
            val entries = OfflineSeedData.entriesForPack(pack.id)
            assertEquals("Pack ${pack.id} entry count mismatch", pack.entryCount, entries.size)
        }
        assertEquals(50, OfflineSeedData.defaultPacks.sumOf { OfflineSeedData.entriesForPack(it.id).size })
    }

    @Test
    fun `offline repository searches EN to BN and BN to EN without internet`() = runBlocking {
        val repo = DictionaryRepository(
            appContext = context,
            dao = db.dictionaryDao(),
            onlineProvider = object : OnlineDictionaryProvider {
                override suspend fun fetchEnglishWord(word: String): FreeDictEntryDto? = null
                override suspend fun translateText(text: String, fromLang: String, toLang: String): String? = null
            },
            aiProvider = object : AiDictionaryProvider {
                override suspend fun explainWord(wordOrQuery: String, direction: SearchDirection): AiDictionaryExplanation {
                    throw UnsupportedOperationException()
                }
                override suspend fun analyzeAndTranslate(text: String, mode: String, direction: SearchDirection): AiTranslationResult {
                    throw UnsupportedOperationException()
                }
                override suspend fun extractTextFromImage(bitmap: Bitmap): String = ""
            }
        )

        val enResult = repo.lookupWord("Epic", SearchDirection.EN_TO_BN, allowNetwork = false)
        assertTrue(enResult is SearchLookupResult.Found)
        assertTrue((enResult as SearchLookupResult.Found).entry.banglaMeaning.contains("মহাকাব্য"))

        val bnResult = repo.lookupWord("মহাকাব্য", SearchDirection.BN_TO_EN, allowNetwork = false)
        assertTrue(bnResult is SearchLookupResult.Found)
        assertEquals("Epic", (bnResult as SearchLookupResult.Found).entry.word)

        val missingOffline = repo.lookupWord("zznonexistentwordzz", SearchDirection.EN_TO_BN, allowNetwork = false)
        assertTrue(missingOffline is SearchLookupResult.NotFound)
    }

    @Test
    fun `offline room dao seeds and finds English and Bangla words`() = runBlocking {
        val dao = db.dictionaryDao()
        val coreEntries = OfflineSeedData.entriesForPack(OfflineSeedData.PACK_CORE)
        val academicEntries = OfflineSeedData.entriesForPack(OfflineSeedData.PACK_ACADEMIC)
        dao.insertPacks(OfflineSeedData.defaultPacks)
        dao.insertWords(coreEntries)

        val epic = dao.getExactEnglish("epic")
        assertNotNull(epic)
        assertTrue(epic!!.banglaMeaning.contains("মহাকাব্য"))

        val bnMatches = dao.searchOffline("মহাকাব্য")
        assertTrue("Expected Bangla match for মহাকাব্য, got: $bnMatches", bnMatches.any { it.word == "Epic" })

        val partialMatches = dao.searchOffline("ser")
        assertTrue(partialMatches.any { it.word == "Serene" })

        dao.insertWords(academicEntries)
        dao.setPackInstalled(OfflineSeedData.PACK_ACADEMIC, true)
        assertEquals(coreEntries.size + academicEntries.size, dao.getAllOfflineWords().size)
    }

    @Test
    fun `local vocabulary quiz and progress tables persist without login`() = runBlocking {
        val dao = db.dictionaryDao()
        dao.upsertLocalVocabulary(
            com.example.data.local.LocalVocabularyEntity(
                wordLower = "resilient",
                docId = "vocab_resilient_1",
                word = "Resilient",
                banglaMeaning = "স্থিতিস্থাপক, সহনশীল",
                collectionName = "Daily Essentials",
                difficulty = "INTERMEDIATE",
                notes = "",
                phonetic = "/rɪˈzɪliənt/",
                partOfSpeech = "Adjective",
                repetitions = 0L,
                intervalDays = 0L,
                easeFactor = 2.5,
                nextReviewEpochMs = 1000L,
                lastQuality = "NEW",
                createdAtMs = 1000L
            )
        )
        assertNotNull(dao.getLocalVocabularyByWord("resilient"))

        dao.insertLocalQuizResult(
            com.example.data.local.LocalQuizResultEntity(
                id = "quiz_1",
                quizType = "EN_TO_BN",
                difficulty = "INTERMEDIATE",
                totalQuestions = 6L,
                correctCount = 5L,
                scorePercent = 83L,
                durationSeconds = 42L,
                createdAtMs = 2000L
            )
        )
        dao.upsertLocalProgressDay(
            com.example.data.local.LocalProgressDayEntity(
                dateKey = "2026-12-03",
                wordsReviewed = 3L,
                wordsSearched = 7L,
                quizzesCompleted = 1L,
                goalTarget = 15L
            )
        )
        assertNotNull(dao.getLocalProgressDay("2026-12-03"))
    }

    @Test
    fun `home dashboard screen renders directly with word of the day and search bar`() {
        val wotd = OfflineSeedData.toDomain(OfflineSeedData.entriesForPack(OfflineSeedData.PACK_CORE).first())
        val summary = LocalLearningSummary(
            dailyGoal = 15,
            streakDays = 5,
            wordsLearnedToday = 8,
            lastActiveDate = "2026-12-03"
        )
        composeRule.setContent {
            LTDictionaryTheme(themeMode = AppThemeMode.DARK_GLASS, reducedMotion = true) {
                HomeDashboardScreen(
                    learningSummary = summary,
                    searchQuery = "",
                    direction = SearchDirection.EN_TO_BN,
                    wordOfTheDay = wotd,
                    popularWords = listOf(wotd),
                    recentHistory = emptyList(),
                    offlineWordCount = 20,
                    onQueryChange = {},
                    onSearchSubmit = {},
                    onToggleDirection = {},
                    onOpenSearchScreen = {},
                    onOpenWordDetails = {},
                    onOpenAiTranslator = {},
                    onOpenScanner = {},
                    onOpenVocabulary = {},
                    onOpenQuiz = {},
                    onOpenBookmarks = {},
                    onOpenHistory = {},
                    onSpeak = { _, _, _ -> }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("LT Dictionary").assertIsDisplayed()
        composeRule.onNodeWithTag("home_search_input").assertIsDisplayed()
        composeRule.onNodeWithTag("direction_toggle_chip").assertIsDisplayed()
        composeRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("word_of_day_card"))
        composeRule.onNodeWithTag("word_of_day_card").assertIsDisplayed()
        composeRule.onNodeWithText("WORD OF THE DAY").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText(wotd.word).fetchSemanticsNodes().isNotEmpty())
    }
}
