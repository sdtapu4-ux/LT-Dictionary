package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.DictionaryDatabase
import com.example.data.local.OfflineSeedData
import com.example.domain.model.AppThemeMode
import com.example.domain.model.SearchDirection
import com.example.domain.model.UserProfile
import com.example.ui.home.HomeDashboardScreen
import com.example.ui.theme.LTDictionaryTheme
import com.example.ui.viewmodel.UiState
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

    @Before
    fun setupDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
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
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("LT Dictionary", context.getString(R.string.app_name))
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
    fun `guest mode local vocabulary quiz and progress tables persist without login`() = runBlocking {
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
    fun `home dashboard screen renders greeting, word of the day, and quick actions`() {
        val wotd = OfflineSeedData.toDomain(OfflineSeedData.entriesForPack(OfflineSeedData.PACK_CORE).first())
        val sampleUser = UserProfile(
            id = "u1",
            userId = "u1",
            displayName = "LT Tapu Sutradhar",
            streakDays = 5,
            wordsLearnedToday = 8,
            learningGoal = 15
        )
        composeRule.setContent {
            LTDictionaryTheme(themeMode = AppThemeMode.DARK_GLASS, reducedMotion = true) {
                HomeDashboardScreen(
                    userProfileState = UiState.Success(sampleUser),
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

        composeRule.onNodeWithText("Welcome back, LT Tapu Sutradhar").assertIsDisplayed()
        composeRule.onNodeWithTag("home_search_input").assertIsDisplayed()
        composeRule.onNodeWithTag("direction_toggle_chip").assertIsDisplayed()
        composeRule.onNodeWithTag("word_of_day_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("WORD OF THE DAY").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText(wotd.word).fetchSemanticsNodes().isNotEmpty())
    }
}
