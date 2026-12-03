package com.example.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.audio.AccentVoice
import com.example.core.audio.SpeechManager
import com.example.core.ocr.OcrTextExtractor
import com.example.data.local.LocalAppPreferences
import com.example.data.local.LocalBookmarkEntity
import com.example.data.local.LocalHistoryEntity
import com.example.data.local.SettingsDataStore
import com.example.data.remote.AiDictionaryProvider
import com.example.data.repository.DictionaryRepository
import com.example.data.repository.QuizEngine
import com.example.data.repository.SearchLookupResult
import com.example.domain.model.AiTranslationResult
import com.example.domain.model.AppThemeMode
import com.example.domain.model.BookmarkItem
import com.example.domain.model.DictionaryEntry
import com.example.domain.model.LearningProgressDay
import com.example.domain.model.LocalLearningSummary
import com.example.domain.model.OfflinePackInfo
import com.example.domain.model.QuizQuestion
import com.example.domain.model.QuizResultRecord
import com.example.domain.model.QuizType
import com.example.domain.model.ReviewQuality
import com.example.domain.model.SearchDirection
import com.example.domain.model.SearchHistoryItem
import com.example.domain.model.VocabularyCard
import com.example.domain.model.VocabularyDifficulty
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class QuizSessionState(
    val quizType: QuizType = QuizType.EN_TO_BN,
    val difficulty: VocabularyDifficulty = VocabularyDifficulty.INTERMEDIATE,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val correctCount: Int = 0,
    val startedAtMs: Long = 0L,
    val isFinished: Boolean = false,
    val saveMessage: String? = null
)

data class OcrUiState(
    val isProcessing: Boolean = false,
    val extractedText: String = "",
    val detectedWords: List<String> = emptyList(),
    val errorMessage: String? = null
)

@OptIn(FlowPreview::class)
class MainViewModel(
    private val dictionaryRepository: DictionaryRepository,
    private val aiProvider: AiDictionaryProvider,
    private val settingsDataStore: SettingsDataStore,
    val speechManager: SpeechManager,
    private val ocrExtractor: OcrTextExtractor
) : ViewModel() {

    companion object {
        private const val TAG = "MainViewModel"
        private const val STOP_TIMEOUT_MS = 5000L
        private const val OFFLINE_AI_MESSAGE =
            "Internet connection required for optional AI features. All offline dictionary, bookmark, flashcard, and quiz features remain available."
    }

    val localPreferences: StateFlow<LocalAppPreferences> = settingsDataStore.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), LocalAppPreferences())

    val learningSummary: StateFlow<LocalLearningSummary> = combine(
        settingsDataStore.preferencesFlow,
        dictionaryRepository.observeLocalLearningProgress()
    ) { prefs, days ->
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val today = days.firstOrNull { it.dateKey == todayKey }
        val todayWords = ((today?.wordsReviewed ?: 0L) + (today?.wordsSearched ?: 0L)).toInt()
        LocalLearningSummary(
            dailyGoal = prefs.dailyGoal,
            streakDays = days.size.coerceAtLeast(1),
            wordsLearnedToday = todayWords,
            lastActiveDate = todayKey
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), LocalLearningSummary())

    val bookmarks: StateFlow<UiState<List<BookmarkItem>>> = dictionaryRepository.observeLocalBookmarks()
        .map { list ->
            list.map {
                BookmarkItem(
                    id = it.wordLower,
                    word = it.word,
                    banglaMeaning = it.banglaMeaning,
                    partOfSpeech = it.partOfSpeech,
                    phonetic = it.phonetic,
                    sourceType = it.sourceType
                )
            }
        }.toUiStateFlow("Failed to load bookmarks")

    val searchHistory: StateFlow<UiState<List<SearchHistoryItem>>> = dictionaryRepository.observeLocalHistory()
        .map { list ->
            list.map {
                SearchHistoryItem(
                    id = it.queryKey,
                    query = it.query,
                    direction = it.direction,
                    banglaPreview = it.banglaPreview,
                    sourceType = it.sourceType
                )
            }
        }.toUiStateFlow("Failed to load search history")

    val vocabularyCards: StateFlow<UiState<List<VocabularyCard>>> = dictionaryRepository.observeLocalVocabulary()
        .toUiStateFlow("Failed to load vocabulary")

    val quizResults: StateFlow<UiState<List<QuizResultRecord>>> = dictionaryRepository.observeLocalQuizResults()
        .toUiStateFlow("Failed to load quiz history")

    val learningProgress: StateFlow<UiState<List<LearningProgressDay>>> = dictionaryRepository.observeLocalLearningProgress()
        .toUiStateFlow("Failed to load learning progress")

    val popularWords: StateFlow<List<DictionaryEntry>> = dictionaryRepository.observePopularWords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val offlinePacks: StateFlow<List<OfflinePackInfo>> = dictionaryRepository.observeOfflinePacks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val offlineWordCount: StateFlow<Int> = dictionaryRepository.observeOfflineWordCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

    val localHistory: StateFlow<List<LocalHistoryEntity>> = dictionaryRepository.observeLocalHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val localBookmarks: StateFlow<List<LocalBookmarkEntity>> = dictionaryRepository.observeLocalBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private val _wordOfTheDay = MutableStateFlow<DictionaryEntry?>(null)
    val wordOfTheDay: StateFlow<DictionaryEntry?> = _wordOfTheDay.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchDirection = MutableStateFlow(SearchDirection.EN_TO_BN)
    val searchDirection: StateFlow<SearchDirection> = _searchDirection.asStateFlow()

    private val _suggestions = MutableStateFlow<List<DictionaryEntry>>(emptyList())
    val suggestions: StateFlow<List<DictionaryEntry>> = _suggestions.asStateFlow()

    private val _searchState = MutableStateFlow<UiState<SearchLookupResult>>(UiState.Idle)
    val searchState: StateFlow<UiState<SearchLookupResult>> = _searchState.asStateFlow()

    private val _selectedWord = MutableStateFlow<DictionaryEntry?>(null)
    val selectedWord: StateFlow<DictionaryEntry?> = _selectedWord.asStateFlow()

    private val _aiWordExplanationState = MutableStateFlow<UiState<DictionaryEntry>>(UiState.Idle)
    val aiWordExplanationState: StateFlow<UiState<DictionaryEntry>> = _aiWordExplanationState.asStateFlow()

    private val _aiTranslatorState = MutableStateFlow<UiState<AiTranslationResult>>(UiState.Idle)
    val aiTranslatorState: StateFlow<UiState<AiTranslationResult>> = _aiTranslatorState.asStateFlow()

    private val _quizSession = MutableStateFlow(QuizSessionState())
    val quizSession: StateFlow<QuizSessionState> = _quizSession.asStateFlow()

    private val _ocrState = MutableStateFlow(OcrUiState())
    val ocrState: StateFlow<OcrUiState> = _ocrState.asStateFlow()

    private val _statusToast = MutableStateFlow<String?>(null)
    val statusToast: StateFlow<String?> = _statusToast.asStateFlow()

    init {
        viewModelScope.launch {
            dictionaryRepository.ensureSeeded()
            _wordOfTheDay.value = dictionaryRepository.getWordOfTheDay()
            _searchDirection.value = settingsDataStore.preferencesFlow.first().preferredDirection
        }
        viewModelScope.launch {
            _searchQuery
                .debounce(260L)
                .distinctUntilChanged()
                .collect { query ->
                    if (query.isBlank()) {
                        _suggestions.value = emptyList()
                    } else {
                        _suggestions.value = dictionaryRepository.getSuggestions(query)
                    }
                }
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(fallbackError: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, fallbackError, error)
                emit(UiState.Error(error.localizedMessage ?: fallbackError))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleSearchDirection() {
        val next = if (_searchDirection.value == SearchDirection.EN_TO_BN) {
            SearchDirection.BN_TO_EN
        } else {
            SearchDirection.EN_TO_BN
        }
        _searchDirection.value = next
        viewModelScope.launch {
            settingsDataStore.setPreferredDirection(next)
        }
    }

    fun setSearchDirection(direction: SearchDirection) {
        _searchDirection.value = direction
        viewModelScope.launch {
            settingsDataStore.setPreferredDirection(direction)
        }
    }

    fun executeSearch(rawQuery: String = _searchQuery.value, offlineOnly: Boolean = false) {
        val query = rawQuery.trim()
        _searchQuery.value = query
        if (query.isEmpty()) {
            _searchState.value = UiState.Error("Please enter an English or Bangla word.")
            return
        }
        viewModelScope.launch {
            _searchState.value = UiState.Loading
            try {
                val result = dictionaryRepository.lookupWord(
                    rawQuery = query,
                    direction = _searchDirection.value,
                    allowNetwork = !offlineOnly
                )
                _searchState.value = UiState.Success(result)
                if (result is SearchLookupResult.Found) {
                    _selectedWord.value = result.entry
                    dictionaryRepository.recordLocalHistory(query, _searchDirection.value, result.entry)
                    dictionaryRepository.incrementLocalDailyStat(
                        searchedDelta = 1L,
                        goalTarget = localPreferences.value.dailyGoal.toLong()
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Search failed", e)
                _searchState.value = UiState.Error(e.localizedMessage ?: "Dictionary lookup failed.")
            }
        }
    }

    fun openEntry(entry: DictionaryEntry) {
        _selectedWord.value = entry
        viewModelScope.launch {
            dictionaryRepository.recordLocalHistory(entry.word, _searchDirection.value, entry)
            dictionaryRepository.incrementLocalDailyStat(
                searchedDelta = 1L,
                goalTarget = localPreferences.value.dailyGoal.toLong()
            )
        }
    }

    fun requestAiWordExplanation(wordOrQuery: String) {
        val cleaned = wordOrQuery.trim()
        if (cleaned.isEmpty()) {
            _aiWordExplanationState.value = UiState.Error("Enter a word or phrase for AI explanation.")
            return
        }
        if (!dictionaryRepository.isInternetAvailable()) {
            _aiWordExplanationState.value = UiState.Error(OFFLINE_AI_MESSAGE)
            return
        }
        viewModelScope.launch {
            _aiWordExplanationState.value = UiState.Loading
            try {
                val aiEntry = dictionaryRepository.fetchAiExplanationEntry(cleaned, _searchDirection.value)
                _aiWordExplanationState.value = UiState.Success(aiEntry)
                _selectedWord.value = aiEntry
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI word explanation timed out", e)
                _aiWordExplanationState.value = UiState.Error("AI request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI word explanation failed", e)
                _aiWordExplanationState.value = UiState.Error(
                    if (!dictionaryRepository.isInternetAvailable()) OFFLINE_AI_MESSAGE
                    else e.localizedMessage ?: "Optional AI explanation is temporarily unavailable."
                )
            }
        }
    }

    fun runAiTranslator(text: String, mode: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) {
            _aiTranslatorState.value = UiState.Error("Enter a word, sentence, or paragraph first.")
            return
        }
        if (!dictionaryRepository.isInternetAvailable()) {
            _aiTranslatorState.value = UiState.Error(OFFLINE_AI_MESSAGE)
            return
        }
        viewModelScope.launch {
            _aiTranslatorState.value = UiState.Loading
            try {
                val res = aiProvider.analyzeAndTranslate(cleaned, mode, _searchDirection.value)
                _aiTranslatorState.value = UiState.Success(res)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI translator timed out", e)
                _aiTranslatorState.value = UiState.Error("AI translation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI translator failed", e)
                _aiTranslatorState.value = UiState.Error(
                    if (!dictionaryRepository.isInternetAvailable()) OFFLINE_AI_MESSAGE
                    else e.localizedMessage ?: "Optional AI translation is temporarily unavailable."
                )
            }
        }
    }

    fun toggleBookmark(entry: DictionaryEntry) {
        viewModelScope.launch {
            val currentList = (bookmarks.value as? UiState.Success)?.data.orEmpty()
            val isBookmarked = currentList.any { it.word.equals(entry.word, ignoreCase = true) } ||
                localBookmarks.value.any { it.word.equals(entry.word, ignoreCase = true) }

            if (isBookmarked) {
                dictionaryRepository.removeLocalBookmark(entry.word)
                _statusToast.value = "Removed ${entry.word} from bookmarks"
            } else {
                dictionaryRepository.saveLocalBookmark(entry)
                _statusToast.value = "Saved ${entry.word} to bookmarks"
            }
        }
    }

    fun addToVocabulary(
        word: String,
        banglaMeaning: String,
        collectionName: String,
        difficulty: VocabularyDifficulty,
        phonetic: String = "",
        partOfSpeech: String = "",
        notes: String = ""
    ) {
        viewModelScope.launch {
            if (word.trim().isEmpty() || banglaMeaning.trim().isEmpty()) {
                _statusToast.value = "Word and Bangla meaning are required."
                return@launch
            }
            dictionaryRepository.saveLocalVocabularyWord(
                word = word,
                banglaMeaning = banglaMeaning,
                collectionName = collectionName,
                difficulty = difficulty,
                phonetic = phonetic,
                partOfSpeech = partOfSpeech,
                notes = notes
            )
            _statusToast.value = "Added \"$word\" to $collectionName"
        }
    }

    fun reviewVocabularyCard(card: VocabularyCard, quality: ReviewQuality) {
        viewModelScope.launch {
            dictionaryRepository.updateLocalVocabularyReview(card, quality)
            dictionaryRepository.incrementLocalDailyStat(
                reviewedDelta = 1L,
                goalTarget = localPreferences.value.dailyGoal.toLong()
            )
        }
    }

    fun deleteVocabularyCard(card: VocabularyCard) {
        viewModelScope.launch {
            dictionaryRepository.deleteLocalVocabulary(card)
        }
    }

    fun deleteHistoryItem(localKey: String?) {
        viewModelScope.launch {
            localKey?.let { dictionaryRepository.deleteLocalHistory(it) }
        }
    }

    fun clearLocalHistory() {
        viewModelScope.launch {
            dictionaryRepository.clearLocalHistory()
            _statusToast.value = "Search history cleared"
        }
    }

    fun startQuiz(type: QuizType, difficulty: VocabularyDifficulty) {
        viewModelScope.launch {
            val offline = dictionaryRepository.getAllOfflineEntries()
            val vocab = (vocabularyCards.value as? UiState.Success)?.data.orEmpty()
            val questions = QuizEngine.generateQuestions(type, difficulty, offline, vocab, count = 6)
            _quizSession.value = QuizSessionState(
                quizType = type,
                difficulty = difficulty,
                questions = questions,
                currentIndex = 0,
                selectedOptionIndex = null,
                correctCount = 0,
                startedAtMs = System.currentTimeMillis(),
                isFinished = questions.isEmpty()
            )
        }
    }

    fun answerQuizQuestion(optionIndex: Int) {
        val current = _quizSession.value
        if (current.selectedOptionIndex != null || current.isFinished) return
        val question = current.questions.getOrNull(current.currentIndex) ?: return
        val isCorrect = optionIndex == question.correctIndex
        _quizSession.value = current.copy(
            selectedOptionIndex = optionIndex,
            correctCount = if (isCorrect) current.correctCount + 1 else current.correctCount
        )
    }

    fun nextQuizQuestion() {
        val current = _quizSession.value
        if (current.currentIndex + 1 >= current.questions.size) {
            val durationSec = ((System.currentTimeMillis() - current.startedAtMs) / 1000L).toInt().coerceAtLeast(1)
            _quizSession.value = current.copy(isFinished = true)
            viewModelScope.launch {
                dictionaryRepository.saveLocalQuizResult(
                    quizType = current.quizType,
                    difficulty = current.difficulty,
                    totalQuestions = current.questions.size,
                    correctCount = current.correctCount,
                    durationSeconds = durationSec
                )
                dictionaryRepository.incrementLocalDailyStat(
                    quizzesDelta = 1L,
                    goalTarget = localPreferences.value.dailyGoal.toLong()
                )
                _quizSession.value = _quizSession.value.copy(saveMessage = "Score saved locally on device")
            }
        } else {
            _quizSession.value = current.copy(
                currentIndex = current.currentIndex + 1,
                selectedOptionIndex = null
            )
        }
    }

    fun scanImageBitmap(bitmap: Bitmap, useAiVision: Boolean = false) {
        if (useAiVision && !dictionaryRepository.isInternetAvailable()) {
            _ocrState.value = _ocrState.value.copy(
                isProcessing = false,
                errorMessage = OFFLINE_AI_MESSAGE
            )
            return
        }
        viewModelScope.launch {
            _ocrState.value = OcrUiState(isProcessing = true)
            try {
                if (useAiVision) {
                    val text = aiProvider.extractTextFromImage(bitmap)
                    val words = text.split(Regex("[\\s,.;:!?\"'()\\[\\]{}]+"))
                        .map { it.trim() }.filter { it.length >= 2 }.distinct()
                    _ocrState.value = OcrUiState(extractedText = text, detectedWords = words)
                } else {
                    val result = ocrExtractor.extractFromBitmap(bitmap)
                    _ocrState.value = OcrUiState(
                        extractedText = result.fullText,
                        detectedWords = result.words
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "OCR failed", e)
                _ocrState.value = OcrUiState(errorMessage = e.localizedMessage ?: "Text extraction failed.")
            }
        }
    }

    fun scanImageUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _ocrState.value = OcrUiState(isProcessing = true)
            try {
                val result = ocrExtractor.extractFromUri(context, uri)
                _ocrState.value = OcrUiState(
                    extractedText = result.fullText,
                    detectedWords = result.words
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gallery OCR failed", e)
                _ocrState.value = OcrUiState(errorMessage = e.localizedMessage ?: "Failed to read image.")
            }
        }
    }

    fun togglePack(pack: OfflinePackInfo) {
        viewModelScope.launch {
            if (pack.installed) {
                dictionaryRepository.uninstallPack(pack.id)
                _statusToast.value = "Removed ${pack.title}"
            } else {
                dictionaryRepository.installPack(pack.id)
                _statusToast.value = "Installed ${pack.title} (${pack.entryCount} entries)"
            }
        }
    }

    fun updateThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            settingsDataStore.setThemeMode(mode)
        }
    }

    fun updateReducedMotion(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setReducedMotion(enabled)
        }
    }

    fun updateSpeechRate(rate: Float) {
        viewModelScope.launch {
            settingsDataStore.setSpeechRate(rate)
        }
    }

    fun updateDailyGoal(goal: Int) {
        viewModelScope.launch {
            settingsDataStore.setDailyGoal(goal)
        }
    }

    fun speak(text: String, accent: AccentVoice, audioUrl: String? = null) {
        speechManager.speak(
            text = text,
            accent = accent,
            speed = localPreferences.value.speechRate,
            audioUrl = audioUrl
        )
    }

    fun clearToast() {
        _statusToast.value = null
    }

    override fun onCleared() {
        super.onCleared()
        speechManager.release()
    }
}
