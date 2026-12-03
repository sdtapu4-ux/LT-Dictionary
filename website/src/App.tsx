import React, { useEffect, useMemo, useState } from "react";
import { User } from "firebase/auth";
import {
  Bookmark,
  BookOpen,
  GraduationCap,
  History,
  Home,
  Info,
  Search,
  Settings,
  Sparkles,
  Trophy,
  User as UserIcon
} from "lucide-react";
import {
  DEFAULT_OFFLINE_PACKS,
  SEED_CORE_WORDS
} from "./data/seedDictionary";
import {
  clearLocalHistory,
  deleteLocalBookmark,
  deleteLocalHistory,
  getAllOfflineWords,
  getLocalBookmarks,
  getLocalHistory,
  getOfflinePacks,
  installOfflinePack,
  loadPreferences,
  saveLocalBookmark,
  saveLocalHistory,
  savePreferences,
  uninstallOfflinePack
} from "./lib/indexedDb";
import { VoiceAccent, speakText } from "./lib/speech";
import { applySm2Review } from "./lib/srsEngine";
import {
  AboutPage,
  SettingsPage,
  UserProfilePage
} from "./pages/AccountAndInfoPages";
import {
  DictionaryPage,
  HomePage,
  WordDetailsPage
} from "./pages/HomeAndSearchPages";
import {
  AiTranslatorPage,
  DailyQuizPage,
  EnglishLearningPage,
  SavedWordsPage,
  SearchHistoryPage,
  VocabularyPage
} from "./pages/LearningAndVocabPages";
import {
  explainWordWithCloudAi,
  translateWithCloudAi
} from "./services/aiService";
import {
  DictionaryLookupResult,
  lookupDictionaryWord,
  searchSuggestionsOffline
} from "./services/dictionaryService";
import {
  isFirebaseWebConfigured,
  safeFirestoreDocId,
  signInWithGoogleWeb,
  signOutWeb,
  subscribeAuthUser
} from "./services/firebase";
import {
  deleteBookmarkCloud,
  deleteHistoryCloud,
  deleteVocabularyCloud,
  saveQuizResultCloud,
  subscribeUserCollections,
  syncBookmarkCloud,
  syncHistoryCloud,
  syncPreferencesCloud,
  syncUserProfileOnSignIn,
  upsertVocabularyCloud
} from "./services/syncService";
import {
  AiTranslationResult,
  AppThemeMode,
  BookmarkItem,
  DictionaryEntry,
  OfflinePackInfo,
  QuizResultRecord,
  ReviewQuality,
  SearchDirection,
  SearchHistoryItem,
  UserPreferences,
  UserProfileData,
  VocabularyCard,
  VocabularyDifficulty,
  WebPageId
} from "./types/dictionary";

const NAV_ITEMS: { id: WebPageId; label: string; icon: React.ReactNode }[] = [
  { id: "home", label: "Home", icon: <Home className="h-4 w-4" /> },
  { id: "dictionary", label: "Dictionary", icon: <Search className="h-4 w-4" /> },
  { id: "ai-translator", label: "AI Translator", icon: <Sparkles className="h-4 w-4" /> },
  { id: "vocabulary", label: "Vocabulary", icon: <BookOpen className="h-4 w-4" /> },
  { id: "daily-quiz", label: "Daily Quiz", icon: <Trophy className="h-4 w-4" /> },
  { id: "saved-words", label: "Saved Words", icon: <Bookmark className="h-4 w-4" /> },
  { id: "search-history", label: "Search History", icon: <History className="h-4 w-4" /> },
  { id: "english-learning", label: "English Learning", icon: <GraduationCap className="h-4 w-4" /> },
  { id: "profile", label: "Profile", icon: <UserIcon className="h-4 w-4" /> },
  { id: "settings", label: "Settings", icon: <Settings className="h-4 w-4" /> },
  { id: "about", label: "About", icon: <Info className="h-4 w-4" /> }
];

function resolveTheme(mode: AppThemeMode): Exclude<AppThemeMode, "SYSTEM_DEFAULT"> {
  if (mode !== "SYSTEM_DEFAULT") return mode;
  if (
    typeof window !== "undefined" &&
    window.matchMedia?.("(prefers-color-scheme: light)")?.matches
  ) {
    return "LIGHT_GLASS";
  }
  return "DARK_GLASS";
}

export const App: React.FC = () => {
  const [page, setPage] = useState<WebPageId>("home");
  const [prefs, setPrefs] = useState<UserPreferences>(() => loadPreferences());
  const [direction, setDirection] = useState<SearchDirection>(
    prefs.preferredLanguage
  );
  const [query, setQuery] = useState("");
  const [offlineOnly, setOfflineOnly] = useState(false);

  const [offlineEntries, setOfflineEntries] =
    useState<DictionaryEntry[]>(SEED_CORE_WORDS);
  const [packs, setPacks] = useState<OfflinePackInfo[]>(DEFAULT_OFFLINE_PACKS);
  const [suggestions, setSuggestions] = useState<DictionaryEntry[]>([]);
  const [lookupLoading, setLookupLoading] = useState(false);
  const [lookupError, setLookupError] = useState<string | null>(null);
  const [lookupResult, setLookupResult] =
    useState<DictionaryLookupResult | null>(null);
  const [selectedEntry, setSelectedEntry] = useState<DictionaryEntry | null>(
    SEED_CORE_WORDS[0]
  );

  const [aiWordLoading, setAiWordLoading] = useState(false);
  const [aiWordError, setAiWordError] = useState<string | null>(null);
  const [translateLoading, setTranslateLoading] = useState(false);
  const [translateError, setTranslateError] = useState<string | null>(null);
  const [translateResult, setTranslateResult] =
    useState<AiTranslationResult | null>(null);

  const [user, setUser] = useState<User | null>(null);
  const [authError, setAuthError] = useState<string | null>(null);
  const [profile, setProfile] = useState<UserProfileData | null>(null);
  const [bookmarks, setBookmarks] = useState<BookmarkItem[]>([]);
  const [history, setHistory] = useState<SearchHistoryItem[]>([]);
  const [vocab, setVocab] = useState<VocabularyCard[]>([]);
  const [quizResults, setQuizResults] = useState<QuizResultRecord[]>([]);
  const [toast, setToast] = useState<string | null>(null);

  const showToast = (msg: string) => {
    setToast(msg);
    window.setTimeout(() => setToast(null), 3200);
  };

  // Theme & reduced motion application
  useEffect(() => {
    const resolved = resolveTheme(prefs.theme);
    document.documentElement.setAttribute("data-theme", resolved);
    if (prefs.reducedMotion) {
      document.documentElement.classList.add("reduced-motion");
    } else {
      document.documentElement.classList.remove("reduced-motion");
    }
  }, [prefs.theme, prefs.reducedMotion]);

  // Keyboard "/" shortcut to focus search
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (
        e.key === "/" &&
        document.activeElement?.tagName !== "INPUT" &&
        document.activeElement?.tagName !== "TEXTAREA"
      ) {
        e.preventDefault();
        const input = document.getElementById("lt-global-search");
        if (input) input.focus();
        else setPage("dictionary");
      }
    };
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, []);

  // Load offline IndexedDB dictionary & local collections
  useEffect(() => {
    void (async () => {
      const [words, loadedPacks, localBm, localHist] = await Promise.all([
        getAllOfflineWords(),
        getOfflinePacks(),
        getLocalBookmarks(),
        getLocalHistory()
      ]);
      setOfflineEntries(words);
      setPacks(loadedPacks);
      setBookmarks((prev) => (prev.length > 0 ? prev : localBm));
      setHistory((prev) => (prev.length > 0 ? prev : localHist));
    })();
  }, []);

  // Firebase Auth & Firestore cross-platform sync subscription
  useEffect(() => {
    let unsubCollections: () => void = () => undefined;
    const unsubAuth = subscribeAuthUser((authUser) => {
      setUser(authUser);
      unsubCollections();
      if (authUser) {
        void syncUserProfileOnSignIn(authUser, prefs).catch(() => undefined);
        unsubCollections = subscribeUserCollections(authUser, {
          onProfile: setProfile,
          onBookmarks: setBookmarks,
          onHistory: setHistory,
          onVocabulary: setVocab,
          onQuizzes: setQuizResults
        });
      }
    });
    return () => {
      unsubCollections();
      unsubAuth();
    };
  }, []);

  // Live debounced autocomplete suggestions
  useEffect(() => {
    if (!query.trim()) {
      setSuggestions([]);
      return;
    }
    const timer = window.setTimeout(() => {
      void searchSuggestionsOffline(query).then(setSuggestions);
    }, 150);
    return () => window.clearTimeout(timer);
  }, [query]);

  const wordOfTheDay = useMemo(() => {
    if (offlineEntries.length === 0) return SEED_CORE_WORDS[0];
    const dayIdx = Math.floor(Date.now() / 86_400_000) % offlineEntries.length;
    return offlineEntries[dayIdx] ?? offlineEntries[0];
  }, [offlineEntries]);

  const popularWords = useMemo(
    () => offlineEntries.filter((w) => w.isPopular).slice(0, 6),
    [offlineEntries]
  );

  const handleUpdatePrefs = (patch: Partial<UserPreferences>) => {
    const next = { ...prefs, ...patch };
    setPrefs(next);
    savePreferences(next);
    if (patch.preferredLanguage) setDirection(patch.preferredLanguage);
    void syncPreferencesCloud(user, next).catch(() => undefined);
  };

  const handleSearch = async (raw: string) => {
    const clean = raw.trim();
    if (!clean) return;
    setQuery(clean);
    setPage("dictionary");
    setLookupLoading(true);
    setLookupError(null);
    try {
      const res = await lookupDictionaryWord(clean, direction, {
        allowNetwork: !offlineOnly,
        uid: user?.uid
      });
      setLookupResult(res);
      if (res.kind === "found") {
        setSelectedEntry(res.entry);
        const histItem: SearchHistoryItem = {
          id: safeFirestoreDocId("hist", `${direction}_${res.entry.word}`),
          query: res.entry.word,
          direction,
          banglaPreview: res.entry.banglaMeaning,
          sourceType: res.entry.sourceType,
          createdAtMs: Date.now()
        };
        await saveLocalHistory(histItem);
        setHistory((prev) => [
          histItem,
          ...prev.filter((h) => h.id !== histItem.id)
        ]);
        void syncHistoryCloud(user, histItem).catch(() => undefined);
        const refreshed = await getAllOfflineWords();
        setOfflineEntries(refreshed);
      }
    } catch (e: any) {
      setLookupError(e?.message || "Lookup failed.");
    } finally {
      setLookupLoading(false);
    }
  };

  const handleOpenEntry = (entry: DictionaryEntry) => {
    setSelectedEntry(entry);
    setAiWordError(null);
    setPage("word-details");
  };

  const handleRequestAiWord = async (rawWord: string) => {
    const clean = rawWord.trim();
    if (!clean) return;
    setAiWordLoading(true);
    setAiWordError(null);
    try {
      const aiEntry = await explainWordWithCloudAi(clean, direction, user);
      setSelectedEntry(aiEntry);
      setPage("word-details");
    } catch (e: any) {
      const msg = e?.message || "Unable to fetch AI explanation.";
      setAiWordError(msg);
      showToast(msg);
    } finally {
      setAiWordLoading(false);
    }
  };

  const handleTranslateAi = async (text: string, tone: string) => {
    setTranslateLoading(true);
    setTranslateError(null);
    try {
      const res = await translateWithCloudAi(text, direction, tone, user);
      setTranslateResult(res);
    } catch (e: any) {
      setTranslateError(e?.message || "Translation request failed.");
    } finally {
      setTranslateLoading(false);
    }
  };

  const handleToggleBookmark = async (entry: DictionaryEntry) => {
    const existing = bookmarks.find(
      (b) => b.word.toLowerCase() === entry.word.toLowerCase()
    );
    if (existing) {
      await deleteLocalBookmark(existing.id);
      setBookmarks((prev) => prev.filter((b) => b.id !== existing.id));
      void deleteBookmarkCloud(user, entry.word).catch(() => undefined);
      showToast(`Removed "${entry.word}" from Saved Words.`);
    } else {
      const item: BookmarkItem = {
        id: safeFirestoreDocId("bm", entry.word.toLowerCase()),
        word: entry.word,
        banglaMeaning: entry.banglaMeaning,
        partOfSpeech: entry.partOfSpeech,
        phonetic: entry.ipa || entry.banglaPronunciation,
        sourceType: entry.sourceType,
        createdAtMs: Date.now()
      };
      await saveLocalBookmark(item);
      setBookmarks((prev) => [item, ...prev]);
      void syncBookmarkCloud(user, item).catch(() => undefined);
      showToast(`Saved "${entry.word}" to bookmarks.`);
    }
  };

  const handleAddToVocab = (
    entry: DictionaryEntry,
    collectionName: string,
    difficulty: VocabularyDifficulty
  ) => {
    const card: VocabularyCard = {
      id: safeFirestoreDocId("voc", entry.word.toLowerCase()),
      word: entry.word,
      banglaMeaning: entry.banglaMeaning,
      collectionName: collectionName || "Daily Essentials",
      difficulty,
      notes: "",
      phonetic: entry.ipa || entry.banglaPronunciation,
      partOfSpeech: entry.partOfSpeech,
      repetitions: 0,
      intervalDays: 0,
      easeFactor: 2.5,
      nextReviewEpochMs: 0,
      lastQuality: "NEW",
      createdAtMs: Date.now()
    };
    setVocab((prev) => [card, ...prev.filter((c) => c.id !== card.id)]);
    void upsertVocabularyCloud(user, card).catch(() => undefined);
    showToast(`Added "${entry.word}" to ${card.collectionName}.`);
  };

  const handleReviewCard = (card: VocabularyCard, quality: ReviewQuality) => {
    const updated = applySm2Review(card, quality);
    setVocab((prev) => prev.map((c) => (c.id === updated.id ? updated : c)));
    void upsertVocabularyCloud(user, updated).catch(() => undefined);
  };

  const handleTogglePack = async (pack: OfflinePackInfo) => {
    if (pack.installed) {
      await uninstallOfflinePack(pack.id);
      showToast(`Removed ${pack.title}`);
    } else {
      await installOfflinePack(pack.id);
      showToast(`Downloaded ${pack.title} offline`);
    }
    const [nextPacks, nextWords] = await Promise.all([
      getOfflinePacks(),
      getAllOfflineWords()
    ]);
    setPacks(nextPacks);
    setOfflineEntries(nextWords);
  };

  const handleSpeak = (text: string, accent: VoiceAccent, audioUrl?: string) => {
    const err = speakText(text, accent, prefs.speechRate, audioUrl);
    if (err) showToast(err);
  };

  const isSelectedBookmarked = Boolean(
    selectedEntry &&
      bookmarks.some(
        (b) => b.word.toLowerCase() === selectedEntry.word.toLowerCase()
      )
  );

  return (
    <div className="min-h-screen pb-24 lg:flex lg:pb-0">
      {/* Desktop Sidebar */}
      <aside className="liquid-glass hidden w-64 shrink-0 flex-col justify-between border-r border-white/10 p-4 lg:sticky lg:top-0 lg:flex lg:h-screen">
        <div>
          <div className="mb-6 px-2">
            <p className="font-display text-xl font-bold tracking-tight">
              LT Dictionary
            </p>
            <p className="text-[11px] text-cyan-400">Words. Meaning. Knowledge.</p>
          </div>
          <nav aria-label="Main navigation" className="space-y-1">
            {NAV_ITEMS.map((item) => {
              const active =
                page === item.id ||
                (page === "word-details" && item.id === "dictionary");
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => setPage(item.id)}
                  className={`flex w-full items-center gap-3 rounded-2xl px-3.5 py-2.5 text-left text-xs font-semibold transition ${
                    active
                      ? "bg-gradient-to-r from-sky-500/25 to-emerald-500/20 text-cyan-300 ring-1 ring-cyan-400/35"
                      : "text-[var(--text-secondary)] hover:bg-white/5 hover:text-[var(--text-primary)]"
                  }`}
                >
                  {item.icon}
                  <span>{item.label}</span>
                </button>
              );
            })}
          </nav>
        </div>
        <div className="rounded-2xl border border-white/10 bg-white/5 p-3 text-[11px] text-[var(--text-secondary)]">
          <p className="font-semibold text-[var(--text-primary)]">
            {user ? user.displayName || "Signed In" : "Offline & Guest Mode"}
          </p>
          <p className="mt-0.5">Developer: LT Tapu Sutradhar</p>
        </div>
      </aside>

      {/* Main Content */}
      <div className="flex-1">
        <header className="liquid-glass sticky top-0 z-20 flex items-center justify-between border-b border-white/10 px-4 py-3 lg:hidden">
          <div>
            <p className="font-display text-lg font-bold">LT Dictionary</p>
            <p className="text-[11px] text-cyan-400">English ↔ বাংলা</p>
          </div>
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => setPage("english-learning")}
              className="rounded-full border border-white/15 bg-white/5 px-3 py-1.5 text-xs font-semibold"
            >
              Study
            </button>
            <button
              type="button"
              onClick={() => setPage("settings")}
              className="rounded-full border border-white/15 bg-white/5 p-2"
              aria-label="Open Settings"
            >
              <Settings className="h-4 w-4" />
            </button>
          </div>
        </header>

        <main className="mx-auto max-w-5xl p-4 sm:p-6">
          {toast && (
            <div
              role="status"
              className="mb-4 rounded-2xl border border-cyan-400/40 bg-cyan-500/15 px-4 py-2.5 text-xs font-semibold text-cyan-200"
            >
              {toast}
            </div>
          )}

          {page === "home" && (
            <HomePage
              displayName={
                user?.displayName || profile?.displayName || "Learner"
              }
              streakDays={profile?.streakDays ?? 1}
              dailyGoal={prefs.learningGoal}
              wordsReviewedToday={profile?.wordsLearnedToday ?? 0}
              offlineCount={offlineEntries.length}
              direction={direction}
              query={query}
              wordOfTheDay={wordOfTheDay}
              popularWords={popularWords}
              recentHistory={history}
              onQueryChange={setQuery}
              onToggleDirection={() =>
                setDirection((d) =>
                  d === "EN_TO_BN" ? "BN_TO_EN" : "EN_TO_BN"
                )
              }
              onSubmitSearch={handleSearch}
              onOpenEntry={handleOpenEntry}
              onNavigate={setPage}
              onSpeak={handleSpeak}
            />
          )}

          {page === "dictionary" && (
            <DictionaryPage
              query={query}
              direction={direction}
              offlineOnly={offlineOnly}
              loading={lookupLoading}
              suggestions={suggestions}
              result={lookupResult}
              error={lookupError}
              onQueryChange={setQuery}
              onToggleDirection={() =>
                setDirection((d) =>
                  d === "EN_TO_BN" ? "BN_TO_EN" : "EN_TO_BN"
                )
              }
              onToggleOfflineOnly={setOfflineOnly}
              onExecuteSearch={handleSearch}
              onOpenEntry={handleOpenEntry}
              onRequestAiExplanation={handleRequestAiWord}
            />
          )}

          {page === "word-details" && (
            <WordDetailsPage
              entry={selectedEntry}
              isBookmarked={isSelectedBookmarked}
              speechRate={prefs.speechRate}
              aiLoading={aiWordLoading}
              aiError={aiWordError}
              onBack={() => setPage("dictionary")}
              onToggleBookmark={handleToggleBookmark}
              onAddToVocabulary={handleAddToVocab}
              onSpeak={handleSpeak}
              onSpeechRateChange={(r) => handleUpdatePrefs({ speechRate: r })}
              onLookupWord={handleSearch}
              onRequestAiDeepDive={handleRequestAiWord}
            />
          )}

          {page === "ai-translator" && (
            <AiTranslatorPage
              direction={direction}
              loading={translateLoading}
              result={translateResult}
              error={translateError}
              onToggleDirection={() =>
                setDirection((d) =>
                  d === "EN_TO_BN" ? "BN_TO_EN" : "EN_TO_BN"
                )
              }
              onTranslate={handleTranslateAi}
              onSpeak={(txt, acc) => handleSpeak(txt, acc)}
            />
          )}

          {page === "vocabulary" && (
            <VocabularyPage
              cards={vocab}
              onReviewCard={handleReviewCard}
              onAddManualCard={(word, bangla, col, diff) =>
                handleAddToVocab(
                  {
                    word,
                    banglaMeaning: bangla,
                    banglaPronunciation: "",
                    ipa: "",
                    partOfSpeech: "Custom",
                    definition: bangla,
                    banglaExplanation: bangla,
                    synonyms: [],
                    antonyms: [],
                    examples: [],
                    wordForms: [],
                    relatedWords: [],
                    commonPhrases: [],
                    grammarInfo: "",
                    sourceType: "OFFLINE_DICTIONARY",
                    difficulty: diff
                  },
                  col,
                  diff
                )
              }
              onDeleteCard={(id) => {
                setVocab((prev) => prev.filter((c) => c.id !== id));
                void deleteVocabularyCloud(user, id).catch(() => undefined);
              }}
              onSpeak={(txt, acc) => handleSpeak(txt, acc)}
            />
          )}

          {page === "saved-words" && (
            <SavedWordsPage
              bookmarks={bookmarks}
              onOpenWord={handleSearch}
              onRemoveBookmark={async (bm) => {
                await deleteLocalBookmark(bm.id);
                setBookmarks((prev) => prev.filter((x) => x.id !== bm.id));
                void deleteBookmarkCloud(user, bm.word).catch(() => undefined);
              }}
            />
          )}

          {page === "search-history" && (
            <SearchHistoryPage
              history={history}
              onReopenQuery={handleSearch}
              onDeleteItem={async (item) => {
                await deleteLocalHistory(item.id);
                setHistory((prev) => prev.filter((x) => x.id !== item.id));
                void deleteHistoryCloud(user, item.id).catch(() => undefined);
              }}
              onClearAll={async () => {
                await clearLocalHistory();
                setHistory([]);
              }}
            />
          )}

          {page === "english-learning" && (
            <EnglishLearningPage
              packs={packs}
              onTogglePack={handleTogglePack}
              onOpenWord={handleSearch}
            />
          )}

          {page === "daily-quiz" && (
            <DailyQuizPage
              entries={offlineEntries}
              vocab={vocab}
              recentResults={quizResults}
              onRecordResult={(rec) => {
                setQuizResults((prev) => [rec, ...prev]);
                void saveQuizResultCloud(user, rec).catch(() => undefined);
              }}
            />
          )}

          {page === "profile" && (
            <UserProfilePage
              user={user}
              profile={profile}
              isFirebaseConfigured={isFirebaseWebConfigured}
              bookmarkCount={bookmarks.length}
              vocabCount={vocab.length}
              quizzes={quizResults}
              authError={authError}
              onSignIn={async () => {
                setAuthError(null);
                try {
                  await signInWithGoogleWeb();
                } catch (e: any) {
                  setAuthError(e?.message || "Google sign-in failed.");
                }
              }}
              onSignOut={() => void signOutWeb()}
            />
          )}

          {page === "settings" && (
            <SettingsPage prefs={prefs} onUpdatePrefs={handleUpdatePrefs} />
          )}

          {page === "about" && <AboutPage />}
        </main>
      </div>

      {/* Mobile Bottom Navigation */}
      <nav
        aria-label="Mobile bottom navigation"
        className="liquid-glass-elevated fixed bottom-0 left-0 right-0 z-30 flex items-center justify-around border-t border-white/10 px-2 py-2 lg:hidden"
      >
        {(
          [
            { id: "home", label: "Home", icon: <Home className="h-4 w-4" /> },
            { id: "dictionary", label: "Search", icon: <Search className="h-4 w-4" /> },
            { id: "ai-translator", label: "AI", icon: <Sparkles className="h-4 w-4" /> },
            { id: "vocabulary", label: "Vocab", icon: <BookOpen className="h-4 w-4" /> },
            { id: "daily-quiz", label: "Quiz", icon: <Trophy className="h-4 w-4" /> },
            { id: "profile", label: "Profile", icon: <UserIcon className="h-4 w-4" /> }
          ] as { id: WebPageId; label: string; icon: React.ReactNode }[]
        ).map((item) => (
          <button
            key={item.id}
            type="button"
            onClick={() => setPage(item.id)}
            className={`flex flex-col items-center gap-0.5 rounded-xl px-2.5 py-1 text-[10px] font-semibold ${
              page === item.id ? "text-cyan-300" : "text-[var(--text-secondary)]"
            }`}
          >
            {item.icon}
            <span>{item.label}</span>
          </button>
        ))}
      </nav>
    </div>
  );
};

export default App;
