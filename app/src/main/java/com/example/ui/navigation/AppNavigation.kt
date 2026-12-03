package com.example.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.designsystem.LiquidGlassBackdrop
import com.example.core.di.AppContainer
import com.example.ui.ai.AiTranslatorScreen
import com.example.ui.auth.signOut
import com.example.ui.home.HomeDashboardScreen
import com.example.ui.profile.AboutScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.profile.SettingsScreen
import com.example.ui.quiz.LearningProgressScreen
import com.example.ui.quiz.QuizScreen
import com.example.ui.scanner.OcrScannerScreen
import com.example.ui.search.DictionarySearchScreen
import com.example.ui.search.WordDetailsScreen
import com.example.ui.theme.LocalLiquidGlassPalette
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.UiState
import com.example.ui.vocabulary.BookmarksScreen
import com.example.ui.vocabulary.SearchHistoryScreen
import com.example.ui.vocabulary.VocabularyScreen
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data object SearchRoute
@Serializable data object WordDetailsRoute
@Serializable data object AiTranslatorRoute
@Serializable data object VocabularyRoute
@Serializable data object QuizRoute
@Serializable data object OcrScannerRoute
@Serializable data object BookmarksRoute
@Serializable data object HistoryRoute
@Serializable data object ProgressRoute
@Serializable data object ProfileRoute
@Serializable data object SettingsRoute
@Serializable data object AboutRoute

private data class NavTab(
    val label: String,
    val icon: ImageVector,
    val route: Any
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthenticatedAppShell(
    currentUserId: String,
    appContainer: AppContainer,
    onSignedOut: () -> Unit,
    onSignedIn: () -> Unit = {}
) {
    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                MainViewModel(
                    currentUserId = currentUserId,
                    dictionaryRepository = appContainer.dictionaryRepository,
                    userSyncRepository = appContainer.userSyncRepository,
                    aiProvider = appContainer.aiProvider,
                    settingsDataStore = appContainer.settingsDataStore,
                    speechManager = appContainer.speechManager,
                    ocrExtractor = appContainer.ocrExtractor
                )
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val palette = LocalLiquidGlassPalette.current
    val snackbarHostState = remember { SnackbarHostState() }

    val statusToast by viewModel.statusToast.collectAsStateWithLifecycle()
    LaunchedEffect(statusToast) {
        val msg = statusToast ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    val prefs by viewModel.localPreferences.collectAsStateWithLifecycle()
    val userProfileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val bookmarksState by viewModel.bookmarks.collectAsStateWithLifecycle()
    val historyState by viewModel.searchHistory.collectAsStateWithLifecycle()
    val vocabState by viewModel.vocabularyCards.collectAsStateWithLifecycle()
    val quizResultsState by viewModel.quizResults.collectAsStateWithLifecycle()
    val progressState by viewModel.learningProgress.collectAsStateWithLifecycle()
    val popularWords by viewModel.popularWords.collectAsStateWithLifecycle()
    val offlinePacks by viewModel.offlinePacks.collectAsStateWithLifecycle()
    val offlineWordCount by viewModel.offlineWordCount.collectAsStateWithLifecycle()
    val localHistory by viewModel.localHistory.collectAsStateWithLifecycle()
    val localBookmarks by viewModel.localBookmarks.collectAsStateWithLifecycle()
    val wordOfTheDay by viewModel.wordOfTheDay.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchDirection by viewModel.searchDirection.collectAsStateWithLifecycle()
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val selectedWord by viewModel.selectedWord.collectAsStateWithLifecycle()
    val aiWordState by viewModel.aiWordExplanationState.collectAsStateWithLifecycle()
    val aiTranslatorState by viewModel.aiTranslatorState.collectAsStateWithLifecycle()
    val quizSession by viewModel.quizSession.collectAsStateWithLifecycle()
    val ocrState by viewModel.ocrState.collectAsStateWithLifecycle()
    val audioStatus by viewModel.speechManager.statusMessage.collectAsStateWithLifecycle()

    val tabs = remember {
        listOf(
            NavTab("Home", Icons.Rounded.Home, HomeRoute),
            NavTab("Search", Icons.Rounded.Search, SearchRoute),
            NavTab("AI", Icons.Rounded.AutoAwesome, AiTranslatorRoute),
            NavTab("Vocab", Icons.AutoMirrored.Rounded.MenuBook, VocabularyRoute),
            NavTab("Quiz", Icons.Rounded.Quiz, QuizRoute),
            NavTab("Profile", Icons.Rounded.Person, ProfileRoute)
        )
    }

    val isTopLevel = destination?.let { dest ->
        dest.hasRoute<HomeRoute>() ||
            dest.hasRoute<SearchRoute>() ||
            dest.hasRoute<AiTranslatorRoute>() ||
            dest.hasRoute<VocabularyRoute>() ||
            dest.hasRoute<QuizRoute>() ||
            dest.hasRoute<ProfileRoute>()
    } ?: true

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    LiquidGlassBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp
            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    NavigationRail(
                        containerColor = palette.glassSurface.copy(alpha = 0.85f),
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        tabs.forEach { tab ->
                            val selected = destination?.hasRoute(tab.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        launchSingleTop = true
                                        popUpTo<HomeRoute> { saveState = true }
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        if (!isTopLevel) {
                            CenterAlignedTopAppBar(
                                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                    containerColor = palette.glassSurface.copy(alpha = 0.72f)
                                ),
                                title = {
                                    val title = when {
                                        destination?.hasRoute<WordDetailsRoute>() == true -> "Word Details"
                                        destination?.hasRoute<OcrScannerRoute>() == true -> "OCR Scanner"
                                        destination?.hasRoute<BookmarksRoute>() == true -> "Bookmarks"
                                        destination?.hasRoute<HistoryRoute>() == true -> "Search History"
                                        destination?.hasRoute<ProgressRoute>() == true -> "Learning Progress"
                                        destination?.hasRoute<SettingsRoute>() == true -> "Settings"
                                        destination?.hasRoute<AboutRoute>() == true -> "About LT Dictionary"
                                        else -> "LT Dictionary"
                                    }
                                    Text(title, style = MaterialTheme.typography.titleLarge)
                                },
                                navigationIcon = {
                                    IconButton(onClick = { navController.navigateUp() }) {
                                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                                    }
                                }
                            )
                        }
                    },
                    bottomBar = {
                        if (!useRail && isTopLevel) {
                            NavigationBar(
                                containerColor = palette.glassSurfaceElevated.copy(alpha = 0.92f)
                            ) {
                                tabs.forEach { tab ->
                                    val selected = destination?.hasRoute(tab.route::class) == true
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(tab.route) {
                                                launchSingleTop = true
                                                popUpTo<HomeRoute> { saveState = true }
                                                restoreState = true
                                            }
                                        },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = { Text(tab.label) }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        composable<HomeRoute> {
                            HomeDashboardScreen(
                                userProfileState = userProfileState,
                                searchQuery = searchQuery,
                                direction = searchDirection,
                                wordOfTheDay = wordOfTheDay,
                                popularWords = popularWords,
                                recentHistory = localHistory,
                                offlineWordCount = offlineWordCount,
                                onQueryChange = viewModel::updateSearchQuery,
                                onSearchSubmit = { q ->
                                    viewModel.executeSearch(q)
                                    navController.navigate(SearchRoute) { launchSingleTop = true }
                                },
                                onToggleDirection = viewModel::toggleSearchDirection,
                                onOpenSearchScreen = { navController.navigate(SearchRoute) { launchSingleTop = true } },
                                onOpenWordDetails = { entry ->
                                    viewModel.openEntry(entry)
                                    navController.navigate(WordDetailsRoute)
                                },
                                onOpenAiTranslator = { navController.navigate(AiTranslatorRoute) { launchSingleTop = true } },
                                onOpenScanner = { navController.navigate(OcrScannerRoute) },
                                onOpenVocabulary = { navController.navigate(VocabularyRoute) { launchSingleTop = true } },
                                onOpenQuiz = { navController.navigate(QuizRoute) { launchSingleTop = true } },
                                onOpenBookmarks = { navController.navigate(BookmarksRoute) },
                                onOpenHistory = { navController.navigate(HistoryRoute) } ,
                                onSpeak = viewModel::speak
                            )
                        }

                        composable<SearchRoute> {
                            DictionarySearchScreen(
                                query = searchQuery,
                                direction = searchDirection,
                                suggestions = suggestions,
                                searchState = searchState,
                                recentHistory = localHistory,
                                onQueryChange = viewModel::updateSearchQuery,
                                onToggleDirection = viewModel::toggleSearchDirection,
                                onExecuteSearch = viewModel::executeSearch,
                                onOpenEntry = { entry ->
                                    viewModel.openEntry(entry)
                                    navController.navigate(WordDetailsRoute)
                                },
                                onRequestAiExplanation = { q ->
                                    viewModel.requestAiWordExplanation(q)
                                    navController.navigate(AiTranslatorRoute) { launchSingleTop = true }
                                }
                            )
                        }

                        composable<WordDetailsRoute> {
                            val currentEntry = selectedWord
                            val cloudBookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
                            val isSaved = currentEntry != null && (
                                cloudBookmarks.any { it.word.equals(currentEntry.word, ignoreCase = true) } ||
                                    localBookmarks.any { it.word.equals(currentEntry.word, ignoreCase = true) }
                                )
                            WordDetailsScreen(
                                entry = currentEntry,
                                aiExplanationState = aiWordState,
                                isBookmarked = isSaved,
                                audioStatus = audioStatus,
                                speechRate = prefs.speechRate,
                                onBack = { navController.navigateUp() },
                                onToggleBookmark = viewModel::toggleBookmark,
                                onAddToVocabulary = { entry, col, diff ->
                                    viewModel.addToVocabulary(
                                        word = entry.word,
                                        banglaMeaning = entry.banglaMeaning,
                                        collectionName = col,
                                        difficulty = diff,
                                        phonetic = entry.ipa,
                                        partOfSpeech = entry.partOfSpeech
                                    )
                                },
                                onSpeak = viewModel::speak,
                                onSpeechRateChange = viewModel::updateSpeechRate,
                                onLookupRelated = { rel ->
                                    viewModel.executeSearch(rel)
                                    navController.navigate(SearchRoute) { launchSingleTop = true }
                                },
                                onRequestAiDeepDive = viewModel::requestAiWordExplanation
                            )
                        }

                        composable<AiTranslatorRoute> {
                            AiTranslatorScreen(
                                direction = searchDirection,
                                translatorState = aiTranslatorState,
                                wordAiState = aiWordState,
                                onToggleDirection = viewModel::toggleSearchDirection,
                                onRunTranslator = viewModel::runAiTranslator,
                                onRunAiWord = viewModel::requestAiWordExplanation,
                                onOpenWordDetails = { entry ->
                                    viewModel.openEntry(entry)
                                    navController.navigate(WordDetailsRoute)
                                },
                                onSpeak = { text, accent -> viewModel.speak(text, accent) }
                            )
                        }

                        composable<VocabularyRoute> {
                            VocabularyScreen(
                                vocabState = vocabState,
                                onAddWord = { w, bn, col, diff ->
                                    viewModel.addToVocabulary(w, bn, col, diff)
                                },
                                onReviewCard = viewModel::reviewVocabularyCard,
                                onDeleteCard = viewModel::deleteVocabularyCard,
                                onSpeak = { text, accent -> viewModel.speak(text, accent) },
                                onLookupWord = { w ->
                                    viewModel.executeSearch(w)
                                    navController.navigate(SearchRoute) { launchSingleTop = true }
                                }
                            )
                        }

                        composable<QuizRoute> {
                            QuizScreen(
                                session = quizSession,
                                historyState = quizResultsState,
                                onStartQuiz = viewModel::startQuiz,
                                onSelectOption = viewModel::answerQuizQuestion,
                                onNextQuestion = viewModel::nextQuizQuestion
                            )
                        }

                        composable<OcrScannerRoute> {
                            OcrScannerScreen(
                                ocrState = ocrState,
                                onScanBitmap = viewModel::scanImageBitmap,
                                onScanUri = viewModel::scanImageUri,
                                onSearchDetectedWord = { word ->
                                    viewModel.executeSearch(word)
                                    navController.navigate(SearchRoute) { launchSingleTop = true }
                                }
                            )
                        }

                        composable<BookmarksRoute> {
                            BookmarksScreen(
                                bookmarksState = bookmarksState,
                                localBookmarks = localBookmarks,
                                onLookupWord = { w ->
                                    viewModel.executeSearch(w)
                                    navController.navigate(SearchRoute) { launchSingleTop = true }
                                },
                                onRemoveBookmark = { w ->
                                    val dummy = com.example.domain.model.DictionaryEntry(
                                        word = w,
                                        banglaMeaning = "",
                                        banglaPronunciation = "",
                                        ipa = "",
                                        partOfSpeech = "",
                                        definition = "",
                                        banglaExplanation = ""
                                    )
                                    viewModel.toggleBookmark(dummy)
                                }
                            )
                        }

                        composable<HistoryRoute> {
                            SearchHistoryScreen(
                                historyState = historyState,
                                localHistory = localHistory,
                                onLookupWord = { w ->
                                    viewModel.executeSearch(w)
                                    navController.navigate(SearchRoute) { launchSingleTop = true }
                                },
                                onDeleteItem = viewModel::deleteHistoryItem,
                                onClearAllLocal = viewModel::clearLocalHistory
                            )
                        }

                        composable<ProgressRoute> {
                            val vocabCount = (vocabState as? UiState.Success)?.data?.size ?: 0
                            val bmCount = (bookmarksState as? UiState.Success)?.data?.size ?: localBookmarks.size
                            LearningProgressScreen(
                                profileState = userProfileState,
                                progressState = progressState,
                                quizState = quizResultsState,
                                vocabCount = vocabCount,
                                bookmarkCount = bmCount
                            )
                        }

                        composable<ProfileRoute> {
                            val vocabCount = (vocabState as? UiState.Success)?.data?.size ?: 0
                            val bmCount = (bookmarksState as? UiState.Success)?.data?.size ?: localBookmarks.size
                            ProfileScreen(
                                isGuestMode = viewModel.isGuestMode,
                                profileState = userProfileState,
                                vocabCount = vocabCount,
                                bookmarkCount = bmCount,
                                offlineWordCount = offlineWordCount,
                                onOpenProgress = { navController.navigate(ProgressRoute) },
                                onOpenSettings = { navController.navigate(SettingsRoute) },
                                onOpenAbout = { navController.navigate(AboutRoute) },
                                onSignInSuccess = onSignedIn,
                                onSignOutComplete = onSignedOut
                            )
                        }

                        composable<SettingsRoute> {
                            SettingsScreen(
                                isGuestMode = viewModel.isGuestMode,
                                prefs = prefs,
                                offlinePacks = offlinePacks,
                                onThemeChange = viewModel::updateThemeMode,
                                onReducedMotionChange = viewModel::updateReducedMotion,
                                onDirectionChange = viewModel::setSearchDirection,
                                onDailyGoalChange = viewModel::updateDailyGoal,
                                onSpeechRateChange = viewModel::updateSpeechRate,
                                onTogglePack = viewModel::togglePack,
                                onDeleteAccount = {
                                    viewModel.deleteAccount { res ->
                                        if (res.isSuccess) {
                                            signOut(credentialManager, scope, onSignedOut)
                                        }
                                    }
                                }
                            )
                        }

                        composable<AboutRoute> {
                            AboutScreen()
                        }
                    }
                }
            }
        }
    }
}
