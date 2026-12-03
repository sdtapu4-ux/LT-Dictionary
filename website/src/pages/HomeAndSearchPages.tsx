import React, { useState } from "react";
import {
  ArrowLeft,
  Bookmark,
  BookmarkCheck,
  BookOpen,
  Camera,
  Flame,
  History,
  ListPlus,
  Search,
  Sparkles,
  Trophy,
  Volume2
} from "lucide-react";
import { DirectionPill, GlassCard, SourceBadge } from "../components/GlassUI";
import { VoiceAccent } from "../lib/speech";
import { DictionaryLookupResult } from "../services/dictionaryService";
import {
  DictionaryEntry,
  SearchDirection,
  SearchHistoryItem,
  VocabularyDifficulty
} from "../types/dictionary";

interface HomePageProps {
  displayName: string;
  streakDays: number;
  dailyGoal: number;
  wordsReviewedToday: number;
  offlineCount: number;
  direction: SearchDirection;
  query: string;
  wordOfTheDay: DictionaryEntry | null;
  popularWords: DictionaryEntry[];
  recentHistory: SearchHistoryItem[];
  onQueryChange: (q: string) => void;
  onToggleDirection: () => void;
  onSubmitSearch: (q: string) => void;
  onOpenEntry: (entry: DictionaryEntry) => void;
  onNavigate: (page: any) => void;
  onSpeak: (text: string, accent: VoiceAccent, audioUrl?: string) => void;
}

export const HomePage: React.FC<HomePageProps> = ({
  displayName,
  streakDays,
  dailyGoal,
  wordsReviewedToday,
  offlineCount,
  direction,
  query,
  wordOfTheDay,
  popularWords,
  recentHistory,
  onQueryChange,
  onToggleDirection,
  onSubmitSearch,
  onOpenEntry,
  onNavigate,
  onSpeak
}) => {
  const pct = Math.min(100, Math.round((wordsReviewedToday / Math.max(1, dailyGoal)) * 100));

  return (
    <div className="space-y-6">
      <GlassCard elevated className="relative overflow-hidden">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <p className="text-xs font-semibold uppercase tracking-widest text-cyan-400">
              LT Dictionary • Words. Meaning. Knowledge.
            </p>
            <h1 className="mt-1 font-display text-2xl font-bold sm:text-3xl">
              Welcome back, {displayName}
            </h1>
            <p className="mt-1 text-sm text-[var(--text-secondary)]">
              {offlineCount} offline bilingual entries ready • Press <kbd className="rounded border border-white/20 px-1.5 py-0.5 text-xs">/</kbd> to focus search
            </p>
          </div>
          <div className="inline-flex items-center gap-2 rounded-full border border-amber-400/35 bg-amber-500/15 px-4 py-2 text-sm font-semibold text-amber-300">
            <Flame className="h-4 w-4" />
            <span>{streakDays}d Streak</span>
          </div>
        </div>

        <form
          className="mt-5 space-y-3"
          onSubmit={(e) => {
            e.preventDefault();
            onSubmitSearch(query);
          }}
        >
          <div className="flex flex-wrap items-center justify-between gap-2">
            <DirectionPill direction={direction} onToggle={onToggleDirection} />
            <span className="text-xs text-[var(--text-secondary)]">
              Real-time EN ↔ BN bilingual search
            </span>
          </div>
          <div className="flex flex-col gap-2 sm:flex-row">
            <div className="relative flex-1">
              <Search className="pointer-events-none absolute left-4 top-1/2 h-4 w-4 -translate-y-1/2 text-[var(--text-secondary)]" />
              <input
                id="lt-global-search"
                type="search"
                value={query}
                onChange={(e) => onQueryChange(e.target.value)}
                placeholder={
                  direction === "EN_TO_BN"
                    ? "Search English word (e.g. Epic, Serene)…"
                    : "বাংলা শব্দ খুঁজুন (যেমন: মহাকাব্য)…"
                }
                className="liquid-input w-full rounded-2xl py-3 pl-11 pr-4 text-sm focus:outline-none focus:ring-2 focus:ring-cyan-400"
              />
            </div>
            <button
              type="submit"
              className="rounded-2xl bg-gradient-to-r from-sky-500 to-emerald-500 px-6 py-3 text-sm font-semibold text-slate-950 shadow-lg hover:brightness-110 focus:outline-none focus:ring-2 focus:ring-cyan-300"
            >
              Search
            </button>
          </div>
        </form>
      </GlassCard>

      <div className="grid gap-5 md:grid-cols-2">
        <GlassCard>
          <div className="flex items-center justify-between">
            <h2 className="font-display text-lg font-semibold">Daily Learning Goal</h2>
            <span className="text-sm font-semibold text-emerald-400">
              {wordsReviewedToday} / {dailyGoal} words
            </span>
          </div>
          <div className="mt-3 h-2.5 w-full overflow-hidden rounded-full bg-white/10">
            <div
              className="h-full rounded-full bg-gradient-to-r from-sky-400 to-emerald-400 transition-all"
              style={{ width: `${pct}%` }}
            />
          </div>
          <p className="mt-2 text-xs text-[var(--text-secondary)]">
            {pct >= 100
              ? "Daily target achieved! Keep building mastery."
              : `${Math.max(0, dailyGoal - wordsReviewedToday)} more words to hit today's goal.`}
          </p>
        </GlassCard>

        <GlassCard>
          <h2 className="font-display text-lg font-semibold">Quick Workspace</h2>
          <div className="mt-3 grid grid-cols-2 gap-2.5 sm:grid-cols-3">
            <button
              type="button"
              onClick={() => onNavigate("ai-translator")}
              className="flex items-center gap-2 rounded-2xl border border-white/10 bg-white/5 px-3 py-2.5 text-left text-xs font-semibold hover:bg-white/10"
            >
              <Sparkles className="h-4 w-4 text-violet-400" />
              AI Translator
            </button>
            <button
              type="button"
              onClick={() => onNavigate("vocabulary")}
              className="flex items-center gap-2 rounded-2xl border border-white/10 bg-white/5 px-3 py-2.5 text-left text-xs font-semibold hover:bg-white/10"
            >
              <BookOpen className="h-4 w-4 text-emerald-400" />
              Flashcards
            </button>
            <button
              type="button"
              onClick={() => onNavigate("daily-quiz")}
              className="flex items-center gap-2 rounded-2xl border border-white/10 bg-white/5 px-3 py-2.5 text-left text-xs font-semibold hover:bg-white/10"
            >
              <Trophy className="h-4 w-4 text-amber-400" />
              Daily Quiz
            </button>
            <button
              type="button"
              onClick={() => onNavigate("saved-words")}
              className="flex items-center gap-2 rounded-2xl border border-white/10 bg-white/5 px-3 py-2.5 text-left text-xs font-semibold hover:bg-white/10"
            >
              <Bookmark className="h-4 w-4 text-sky-400" />
              Saved Words
            </button>
            <button
              type="button"
              onClick={() => onNavigate("search-history")}
              className="flex items-center gap-2 rounded-2xl border border-white/10 bg-white/5 px-3 py-2.5 text-left text-xs font-semibold hover:bg-white/10"
            >
              <History className="h-4 w-4 text-cyan-400" />
              History
            </button>
            <button
              type="button"
              onClick={() => onNavigate("english-learning")}
              className="flex items-center gap-2 rounded-2xl border border-white/10 bg-white/5 px-3 py-2.5 text-left text-xs font-semibold hover:bg-white/10"
            >
              <Camera className="h-4 w-4 text-rose-400" />
              Packs & Study
            </button>
          </div>
        </GlassCard>
      </div>

      {wordOfTheDay && (
        <GlassCard elevated>
          <div className="flex flex-wrap items-center justify-between gap-2">
            <span className="text-xs font-bold uppercase tracking-widest text-cyan-400">
              WORD OF THE DAY
            </span>
            <SourceBadge sourceType={wordOfTheDay.sourceType} />
          </div>
          <div className="mt-3 flex flex-wrap items-start justify-between gap-4">
            <div>
              <h2 className="font-display text-3xl font-bold">{wordOfTheDay.word}</h2>
              <p className="font-mono text-xs text-[var(--text-secondary)]">
                {wordOfTheDay.ipa} • {wordOfTheDay.banglaPronunciation} •{" "}
                {wordOfTheDay.partOfSpeech}
              </p>
              <p className="mt-2 font-bengali text-xl font-semibold text-emerald-400">
                {wordOfTheDay.banglaMeaning}
              </p>
              <p className="mt-2 max-w-2xl text-sm text-[var(--text-secondary)]">
                {wordOfTheDay.definition}
              </p>
            </div>
            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={() =>
                  onSpeak(wordOfTheDay.word, "en-US", wordOfTheDay.audioUrl)
                }
                aria-label="Pronounce word of the day"
                className="inline-flex h-11 w-11 items-center justify-center rounded-full border border-cyan-400/35 bg-cyan-500/15 text-cyan-300 hover:bg-cyan-500/25"
              >
                <Volume2 className="h-5 w-5" />
              </button>
              <button
                type="button"
                onClick={() => onOpenEntry(wordOfTheDay)}
                className="rounded-2xl border border-white/15 bg-white/10 px-4 py-2.5 text-xs font-semibold hover:bg-white/20"
              >
                Full Details →
              </button>
            </div>
          </div>
        </GlassCard>
      )}

      <div className="grid gap-5 lg:grid-cols-2">
        <GlassCard>
          <h2 className="font-display text-lg font-semibold">Popular Bilingual Words</h2>
          <div className="mt-3 grid gap-2.5 sm:grid-cols-2">
            {popularWords.slice(0, 6).map((w) => (
              <button
                key={w.word}
                type="button"
                onClick={() => onOpenEntry(w)}
                className="rounded-2xl border border-white/10 bg-white/5 p-3 text-left transition hover:border-cyan-400/40 hover:bg-white/10"
              >
                <div className="flex items-center justify-between gap-2">
                  <span className="font-display font-semibold">{w.word}</span>
                  <span className="text-[11px] text-[var(--text-secondary)]">
                    {w.partOfSpeech}
                  </span>
                </div>
                <p className="mt-1 truncate font-bengali text-sm text-emerald-400">
                  {w.banglaMeaning}
                </p>
              </button>
            ))}
          </div>
        </GlassCard>

        <GlassCard>
          <div className="flex items-center justify-between">
            <h2 className="font-display text-lg font-semibold">Recent Searches</h2>
            <button
              type="button"
              onClick={() => onNavigate("search-history")}
              className="text-xs font-semibold text-cyan-400 hover:underline"
            >
              View All
            </button>
          </div>
          {recentHistory.length === 0 ? (
            <p className="mt-3 text-sm text-[var(--text-secondary)]">
              No recent searches yet. Look up a word like Epic or Serene!
            </p>
          ) : (
            <div className="mt-3 space-y-2">
              {recentHistory.slice(0, 5).map((item) => (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => onSubmitSearch(item.query)}
                  className="flex w-full items-center justify-between rounded-2xl border border-white/10 bg-white/5 px-3.5 py-2.5 text-left hover:bg-white/10"
                >
                  <div>
                    <p className="text-sm font-semibold">{item.query}</p>
                    <p className="font-bengali text-xs text-emerald-400">
                      {item.banglaPreview}
                    </p>
                  </div>
                  <span className="text-[11px] text-[var(--text-secondary)]">
                    {item.direction === "EN_TO_BN" ? "EN → BN" : "BN → EN"}
                  </span>
                </button>
              ))}
            </div>
          )}
        </GlassCard>
      </div>
    </div>
  );
};

interface DictionaryPageProps {
  query: string;
  direction: SearchDirection;
  offlineOnly: boolean;
  loading: boolean;
  suggestions: DictionaryEntry[];
  result: DictionaryLookupResult | null;
  error: string | null;
  onQueryChange: (q: string) => void;
  onToggleDirection: () => void;
  onToggleOfflineOnly: (v: boolean) => void;
  onExecuteSearch: (q: string) => void;
  onOpenEntry: (entry: DictionaryEntry) => void;
  onRequestAiExplanation: (q: string) => void;
}

export const DictionaryPage: React.FC<DictionaryPageProps> = ({
  query,
  direction,
  offlineOnly,
  loading,
  suggestions,
  result,
  error,
  onQueryChange,
  onToggleDirection,
  onToggleOfflineOnly,
  onExecuteSearch,
  onOpenEntry,
  onRequestAiExplanation
}) => (
  <div className="space-y-5">
    <GlassCard elevated>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <DirectionPill direction={direction} onToggle={onToggleDirection} />
        <label className="inline-flex cursor-pointer items-center gap-2 text-xs font-semibold">
          <input
            type="checkbox"
            checked={offlineOnly}
            onChange={(e) => onToggleOfflineOnly(e.target.checked)}
            className="h-4 w-4 accent-cyan-400"
          />
          Offline Only Mode
        </label>
      </div>
      <form
        className="mt-4 flex flex-col gap-2 sm:flex-row"
        onSubmit={(e) => {
          e.preventDefault();
          onExecuteSearch(query);
        }}
      >
        <input
          type="search"
          value={query}
          onChange={(e) => onQueryChange(e.target.value)}
          placeholder="Search English or বাংলা word…"
          className="liquid-input flex-1 rounded-2xl px-4 py-3 text-sm focus:outline-none focus:ring-2 focus:ring-cyan-400"
        />
        <button
          type="submit"
          className="rounded-2xl bg-gradient-to-r from-sky-500 to-emerald-500 px-5 py-3 text-sm font-semibold text-slate-950"
        >
          Search Dictionary
        </button>
        <button
          type="button"
          onClick={() => onRequestAiExplanation(query)}
          className="inline-flex items-center justify-center gap-1.5 rounded-2xl border border-violet-400/40 bg-violet-500/15 px-4 py-3 text-sm font-semibold text-violet-300 hover:bg-violet-500/25"
        >
          <Sparkles className="h-4 w-4" />
          Ask AI
        </button>
      </form>
    </GlassCard>

    {query.trim() && suggestions.length > 0 && (
      <GlassCard>
        <h2 className="text-xs font-semibold uppercase tracking-wider text-[var(--text-secondary)]">
          Instant Autocomplete Suggestions
        </h2>
        <div className="mt-2.5 grid gap-2 sm:grid-cols-2">
          {suggestions.slice(0, 6).map((s) => (
            <button
              key={s.word}
              type="button"
              onClick={() => onOpenEntry(s)}
              className="flex items-center justify-between rounded-2xl border border-white/10 bg-white/5 px-3.5 py-2.5 text-left hover:bg-white/10"
            >
              <div>
                <p className="font-semibold">{s.word}</p>
                <p className="font-bengali text-xs text-emerald-400">{s.banglaMeaning}</p>
              </div>
              <SourceBadge sourceType={s.sourceType} />
            </button>
          ))}
        </div>
      </GlassCard>
    )}

    {loading && (
      <GlassCard>
        <div className="h-24 animate-pulse rounded-2xl bg-white/10" />
      </GlassCard>
    )}

    {error && (
      <GlassCard>
        <p className="text-sm text-rose-400">{error}</p>
      </GlassCard>
    )}

    {!loading && result?.kind === "found" && (
      <GlassCard elevated>
        <SourceBadge sourceType={result.entry.sourceType} />
        <h2 className="mt-3 font-display text-3xl font-bold">{result.entry.word}</h2>
        <p className="mt-1 font-bengali text-xl font-semibold text-emerald-400">
          {result.entry.banglaMeaning}
        </p>
        <p className="mt-2 text-sm text-[var(--text-secondary)]">
          {result.entry.definition}
        </p>
        <button
          type="button"
          onClick={() => onOpenEntry(result.entry)}
          className="mt-4 rounded-2xl bg-cyan-500/20 px-4 py-2 text-xs font-semibold text-cyan-300 hover:bg-cyan-500/30"
        >
          Open Complete Word Details →
        </button>
      </GlassCard>
    )}

    {!loading && result?.kind === "suggestions" && (
      <GlassCard>
        <h2 className="font-display text-lg font-semibold">
          Partial Matches for "{result.query}"
        </h2>
        <div className="mt-3 space-y-2">
          {result.items.map((item) => (
            <button
              key={item.word}
              type="button"
              onClick={() => onOpenEntry(item)}
              className="flex w-full items-center justify-between rounded-2xl border border-white/10 bg-white/5 p-3 text-left hover:bg-white/10"
            >
              <div>
                <p className="font-semibold">{item.word}</p>
                <p className="font-bengali text-sm text-emerald-400">{item.banglaMeaning}</p>
              </div>
              <SourceBadge sourceType={item.sourceType} />
            </button>
          ))}
        </div>
      </GlassCard>
    )}

    {!loading && result?.kind === "not_found" && (
      <GlassCard>
        <h2 className="font-display text-lg font-semibold">No Verified Entry Found</h2>
        <p className="mt-1 text-sm text-[var(--text-secondary)]">{result.reason}</p>
        {result.query && (
          <button
            type="button"
            onClick={() => onRequestAiExplanation(result.query)}
            className="mt-4 inline-flex items-center gap-2 rounded-2xl bg-violet-500/20 px-4 py-2.5 text-sm font-semibold text-violet-300 hover:bg-violet-500/30"
          >
            <Sparkles className="h-4 w-4" />
            Explain "{result.query}" with Gemini AI
          </button>
        )}
      </GlassCard>
    )}
  </div>
);

interface WordDetailsPageProps {
  entry: DictionaryEntry | null;
  isBookmarked: boolean;
  speechRate: number;
  aiLoading: boolean;
  aiError: string | null;
  onBack: () => void;
  onToggleBookmark: (entry: DictionaryEntry) => void;
  onAddToVocabulary: (
    entry: DictionaryEntry,
    collectionName: string,
    difficulty: VocabularyDifficulty
  ) => void;
  onSpeak: (text: string, accent: VoiceAccent, audioUrl?: string) => void;
  onSpeechRateChange: (rate: number) => void;
  onLookupWord: (word: string) => void;
  onRequestAiDeepDive: (word: string) => void;
}

export const WordDetailsPage: React.FC<WordDetailsPageProps> = ({
  entry,
  isBookmarked,
  speechRate,
  aiLoading,
  aiError,
  onBack,
  onToggleBookmark,
  onAddToVocabulary,
  onSpeak,
  onSpeechRateChange,
  onLookupWord,
  onRequestAiDeepDive
}) => {
  const [collection, setCollection] = useState("Daily Essentials");
  const [difficulty, setDifficulty] = useState<VocabularyDifficulty>(
    entry?.difficulty ?? "INTERMEDIATE"
  );
  const [addedBanner, setAddedBanner] = useState(false);

  if (!entry) {
    return (
      <GlassCard>
        <p className="text-sm text-[var(--text-secondary)]">
          Select or search any word to view full bilingual details.
        </p>
        <button
          type="button"
          onClick={onBack}
          className="mt-3 rounded-2xl bg-cyan-500/20 px-4 py-2 text-xs font-semibold text-cyan-300"
        >
          Back to Dictionary
        </button>
      </GlassCard>
    );
  }

  return (
    <div className="space-y-5">
      <GlassCard elevated>
        <div className="flex flex-wrap items-center justify-between gap-3">
          <button
            type="button"
            onClick={onBack}
            className="inline-flex items-center gap-1.5 rounded-full border border-white/15 bg-white/5 px-3.5 py-1.5 text-xs font-semibold hover:bg-white/10"
          >
            <ArrowLeft className="h-3.5 w-3.5" />
            Back
          </button>
          <SourceBadge sourceType={entry.sourceType} />
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => onToggleBookmark(entry)}
              className="inline-flex items-center gap-1.5 rounded-full border border-amber-400/35 bg-amber-500/15 px-3.5 py-1.5 text-xs font-semibold text-amber-300"
            >
              {isBookmarked ? (
                <BookmarkCheck className="h-3.5 w-3.5" />
              ) : (
                <Bookmark className="h-3.5 w-3.5" />
              )}
              {isBookmarked ? "Saved" : "Save"}
            </button>
          </div>
        </div>

        <h1 className="mt-4 font-display text-4xl font-bold">{entry.word}</h1>
        <p className="mt-1 font-bengali text-2xl font-semibold text-emerald-400">
          {entry.banglaMeaning}
        </p>
        <p className="mt-1 font-mono text-xs text-cyan-300">
          {[entry.ipa, entry.banglaPronunciation, entry.partOfSpeech]
            .filter(Boolean)
            .join("  •  ")}
        </p>

        <div className="mt-4 flex flex-wrap items-center gap-2">
          <button
            type="button"
            onClick={() => onSpeak(entry.word, "en-US", entry.audioUrl)}
            className="inline-flex items-center gap-1.5 rounded-full border border-cyan-400/30 bg-cyan-500/15 px-3.5 py-1.5 text-xs font-semibold text-cyan-300"
          >
            <Volume2 className="h-3.5 w-3.5" />
            US Voice
          </button>
          <button
            type="button"
            onClick={() => onSpeak(entry.word, "en-GB")}
            className="inline-flex items-center gap-1.5 rounded-full border border-cyan-400/30 bg-cyan-500/15 px-3.5 py-1.5 text-xs font-semibold text-cyan-300"
          >
            <Volume2 className="h-3.5 w-3.5" />
            UK Voice
          </button>
          <button
            type="button"
            onClick={() => onSpeak(entry.banglaMeaning, "bn-BD")}
            className="inline-flex items-center gap-1.5 rounded-full border border-emerald-400/30 bg-emerald-500/15 px-3.5 py-1.5 text-xs font-semibold text-emerald-300"
          >
            <Volume2 className="h-3.5 w-3.5" />
            বাংলা
          </button>
          {[0.75, 1.0, 1.25].map((rate) => (
            <button
              key={rate}
              type="button"
              onClick={() => onSpeechRateChange(rate)}
              className={`rounded-full px-3 py-1 text-xs font-semibold ${
                Math.abs(speechRate - rate) < 0.05
                  ? "bg-white text-slate-950"
                  : "border border-white/15 bg-white/5"
              }`}
            >
              {rate}x
            </button>
          ))}
        </div>
      </GlassCard>

      <div className="grid gap-5 md:grid-cols-2">
        <GlassCard>
          <h2 className="text-xs font-bold uppercase tracking-wider text-cyan-400">
            Detailed Definition
          </h2>
          <p className="mt-2 text-sm leading-relaxed">{entry.definition}</p>
        </GlassCard>
        <GlassCard>
          <h2 className="text-xs font-bold uppercase tracking-wider text-emerald-400">
            বাংলা ব্যাখ্যা (Bangla Explanation)
          </h2>
          <p className="mt-2 font-bengali text-sm leading-relaxed">
            {entry.banglaExplanation || entry.banglaMeaning}
          </p>
        </GlassCard>
      </div>

      {entry.examples.length > 0 && (
        <GlassCard>
          <h2 className="text-xs font-bold uppercase tracking-wider text-cyan-400">
            Example Sentences
          </h2>
          <ul className="mt-3 space-y-3">
            {entry.examples.map((ex, idx) => (
              <li key={idx} className="rounded-2xl border border-white/10 bg-white/5 p-3">
                <p className="text-sm font-medium">{ex.english}</p>
                {ex.bangla && (
                  <p className="mt-1 font-bengali text-xs text-emerald-400">
                    {ex.bangla}
                  </p>
                )}
              </li>
            ))}
          </ul>
        </GlassCard>
      )}

      {(entry.synonyms.length > 0 || entry.antonyms.length > 0) && (
        <GlassCard>
          {entry.synonyms.length > 0 && (
            <div>
              <h2 className="text-xs font-bold uppercase tracking-wider text-emerald-400">
                Synonyms
              </h2>
              <div className="mt-2 flex flex-wrap gap-2">
                {entry.synonyms.map((s) => (
                  <button
                    key={s}
                    type="button"
                    onClick={() => onLookupWord(s)}
                    className="rounded-full border border-emerald-400/30 bg-emerald-500/10 px-3 py-1 text-xs font-semibold hover:bg-emerald-500/25"
                  >
                    {s}
                  </button>
                ))}
              </div>
            </div>
          )}
          {entry.antonyms.length > 0 && (
            <div className="mt-4">
              <h2 className="text-xs font-bold uppercase tracking-wider text-rose-400">
                Antonyms
              </h2>
              <div className="mt-2 flex flex-wrap gap-2">
                {entry.antonyms.map((a) => (
                  <button
                    key={a}
                    type="button"
                    onClick={() => onLookupWord(a)}
                    className="rounded-full border border-rose-400/30 bg-rose-500/10 px-3 py-1 text-xs font-semibold hover:bg-rose-500/25"
                  >
                    {a}
                  </button>
                ))}
              </div>
            </div>
          )}
        </GlassCard>
      )}

      <GlassCard>
        <div className="grid gap-4 md:grid-cols-2">
          <div>
            {entry.wordForms.length > 0 && (
              <div className="mb-3">
                <h3 className="text-xs font-bold uppercase tracking-wider text-[var(--text-secondary)]">
                  Word Forms
                </h3>
                <p className="mt-1 text-sm">{entry.wordForms.join(" • ")}</p>
              </div>
            )}
            {entry.commonPhrases.length > 0 && (
              <div className="mb-3">
                <h3 className="text-xs font-bold uppercase tracking-wider text-[var(--text-secondary)]">
                  Common Phrases
                </h3>
                <p className="mt-1 text-sm">{entry.commonPhrases.join(" • ")}</p>
              </div>
            )}
            {entry.grammarInfo && (
              <div>
                <h3 className="text-xs font-bold uppercase tracking-wider text-cyan-400">
                  Grammar Information
                </h3>
                <p className="mt-1 text-sm text-[var(--text-secondary)]">
                  {entry.grammarInfo}
                </p>
              </div>
            )}
          </div>

          <div className="rounded-2xl border border-white/10 bg-white/5 p-4">
            <h3 className="flex items-center gap-2 text-sm font-semibold">
              <ListPlus className="h-4 w-4 text-emerald-400" />
              Add to Spaced Repetition Vocabulary
            </h3>
            <div className="mt-3 flex flex-wrap gap-2">
              <input
                type="text"
                value={collection}
                onChange={(e) => setCollection(e.target.value)}
                placeholder="Collection name"
                className="liquid-input flex-1 rounded-xl px-3 py-1.5 text-xs"
              />
              <select
                value={difficulty}
                onChange={(e) =>
                  setDifficulty(e.target.value as VocabularyDifficulty)
                }
                className="liquid-input rounded-xl px-3 py-1.5 text-xs"
              >
                <option value="BEGINNER">Beginner</option>
                <option value="INTERMEDIATE">Intermediate</option>
                <option value="ADVANCED">Advanced</option>
              </select>
            </div>
            <button
              type="button"
              onClick={() => {
                onAddToVocabulary(entry, collection, difficulty);
                setAddedBanner(true);
              }}
              className="mt-3 w-full rounded-xl bg-emerald-500/20 py-2 text-xs font-semibold text-emerald-300 hover:bg-emerald-500/30"
            >
              {addedBanner ? "Added to Vocabulary & Synced ✓" : "Add Flashcard"}
            </button>
          </div>
        </div>
      </GlassCard>

      <GlassCard>
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h2 className="font-display text-lg font-semibold">
              Gemini AI Deep Explanation
            </h2>
            <p className="text-xs text-[var(--text-secondary)]">
              Get memory tips, word forms, and conversational Bangla context.
            </p>
          </div>
          <button
            type="button"
            disabled={aiLoading}
            onClick={() => onRequestAiDeepDive(entry.word)}
            className="inline-flex items-center gap-1.5 rounded-2xl bg-violet-500/25 px-4 py-2 text-xs font-semibold text-violet-200 hover:bg-violet-500/35 disabled:opacity-50"
          >
            <Sparkles className="h-4 w-4" />
            {aiLoading ? "Analyzing…" : "Ask Gemini AI"}
          </button>
        </div>
        {aiError && <p className="mt-2 text-xs text-rose-400">{aiError}</p>}
      </GlassCard>
    </div>
  );
};
