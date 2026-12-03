import React, { useMemo, useState } from "react";
import {
  BookOpen,
  CheckCircle2,
  Download,
  RotateCw,
  Sparkles,
  Trash2,
  Trophy,
  Volume2,
  XCircle
} from "lucide-react";
import { DirectionPill, GlassCard, SourceBadge } from "../components/GlassUI";
import { generateQuizQuestions } from "../lib/quizEngine";
import { VoiceAccent } from "../lib/speech";
import {
  AiTranslationResult,
  BookmarkItem,
  DictionaryEntry,
  OfflinePackInfo,
  QuizQuestion,
  QuizResultRecord,
  QuizType,
  ReviewQuality,
  SearchDirection,
  SearchHistoryItem,
  VocabularyCard,
  VocabularyDifficulty
} from "../types/dictionary";

export const AiTranslatorPage: React.FC<{
  direction: SearchDirection;
  loading: boolean;
  result: AiTranslationResult | null;
  error: string | null;
  onToggleDirection: () => void;
  onTranslate: (text: string, tone: string) => void;
  onSpeak: (text: string, accent: VoiceAccent) => void;
}> = ({
  direction,
  loading,
  result,
  error,
  onToggleDirection,
  onTranslate,
  onSpeak
}) => {
  const [text, setText] = useState("");
  const [tone, setTone] = useState("Natural");

  return (
    <div className="space-y-5">
      <GlassCard elevated>
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h1 className="font-display text-2xl font-bold">
              AI Bilingual Translator & Grammar Coach
            </h1>
            <p className="text-xs text-[var(--text-secondary)]">
              Context-aware English ↔ বাংলা translation with sentence correction and grammar notes.
            </p>
          </div>
          <DirectionPill direction={direction} onToggle={onToggleDirection} />
        </div>

        <textarea
          rows={4}
          value={text}
          onChange={(e) => setText(e.target.value)}
          placeholder={
            direction === "EN_TO_BN"
              ? "Enter English sentence or paragraph…"
              : "বাংলা বাক্য লিখুন…"
          }
          className="liquid-input mt-4 w-full rounded-2xl p-4 text-sm focus:outline-none focus:ring-2 focus:ring-cyan-400"
        />

        <div className="mt-3 flex flex-wrap items-center justify-between gap-3">
          <div className="flex flex-wrap gap-2">
            {["Natural", "Formal", "Academic", "Simple Bangla"].map((t) => (
              <button
                key={t}
                type="button"
                onClick={() => setTone(t)}
                className={`rounded-full px-3 py-1 text-xs font-semibold ${
                  tone === t
                    ? "bg-cyan-500 text-slate-950"
                    : "border border-white/15 bg-white/5"
                }`}
              >
                {t}
              </button>
            ))}
          </div>
          <button
            type="button"
            disabled={loading || !text.trim()}
            onClick={() => onTranslate(text, tone)}
            className="inline-flex items-center gap-2 rounded-2xl bg-gradient-to-r from-violet-500 to-cyan-500 px-5 py-2.5 text-sm font-semibold text-white disabled:opacity-50"
          >
            <Sparkles className="h-4 w-4" />
            {loading ? "Translating…" : "Translate with AI"}
          </button>
        </div>
      </GlassCard>

      {error && (
        <GlassCard>
          <p className="text-sm text-rose-400">{error}</p>
        </GlassCard>
      )}

      {result && (
        <GlassCard elevated>
          <div className="flex items-center justify-between">
            <SourceBadge sourceType="AI_EXPLANATION" />
            <button
              type="button"
              onClick={() =>
                onSpeak(
                  result.translatedText,
                  direction === "EN_TO_BN" ? "bn-BD" : "en-US"
                )
              }
              className="inline-flex items-center gap-1.5 rounded-full border border-white/15 bg-white/10 px-3 py-1 text-xs font-semibold"
            >
              <Volume2 className="h-3.5 w-3.5" />
              Listen
            </button>
          </div>
          <p className="mt-3 font-bengali text-xl font-semibold text-emerald-400">
            {result.translatedText}
          </p>
          {result.correctedSentence && (
            <div className="mt-4 rounded-2xl border border-white/10 bg-white/5 p-3">
              <p className="text-xs font-bold uppercase text-cyan-400">
                Polished / Corrected Sentence
              </p>
              <p className="mt-1 text-sm">{result.correctedSentence}</p>
            </div>
          )}
          {result.grammarBreakdown && (
            <div className="mt-3">
              <p className="text-xs font-bold uppercase text-cyan-400">
                Grammar Breakdown
              </p>
              <p className="mt-1 text-sm text-[var(--text-secondary)]">
                {result.grammarBreakdown}
              </p>
            </div>
          )}
          {result.simpleBanglaNote && (
            <div className="mt-3">
              <p className="text-xs font-bold uppercase text-emerald-400">
                সহজ বাংলা ব্যাখ্যা
              </p>
              <p className="mt-1 font-bengali text-sm">
                {result.simpleBanglaNote}
              </p>
            </div>
          )}
          {result.keyVocabulary.length > 0 && (
            <div className="mt-3 flex flex-wrap gap-2">
              {result.keyVocabulary.map((kv) => (
                <span
                  key={kv}
                  className="rounded-full border border-white/15 bg-white/5 px-3 py-1 text-xs"
                >
                  {kv}
                </span>
              ))}
            </div>
          )}
        </GlassCard>
      )}
    </div>
  );
};

export const VocabularyPage: React.FC<{
  cards: VocabularyCard[];
  onReviewCard: (card: VocabularyCard, quality: ReviewQuality) => void;
  onAddManualCard: (
    word: string,
    bangla: string,
    collection: string,
    difficulty: VocabularyDifficulty
  ) => void;
  onDeleteCard: (id: string) => void;
  onSpeak: (text: string, accent: VoiceAccent) => void;
}> = ({ cards, onReviewCard, onAddManualCard, onDeleteCard, onSpeak }) => {
  const [selectedCollection, setSelectedCollection] = useState("All");
  const [reviewMode, setReviewMode] = useState(false);
  const [flipped, setFlipped] = useState(false);
  const [word, setWord] = useState("");
  const [bangla, setBangla] = useState("");
  const [collection, setCollection] = useState("Daily Essentials");
  const [difficulty, setDifficulty] =
    useState<VocabularyDifficulty>("INTERMEDIATE");

  const collections = useMemo(
    () => ["All", ...Array.from(new Set(cards.map((c) => c.collectionName)))],
    [cards]
  );

  const filtered = cards.filter(
    (c) => selectedCollection === "All" || c.collectionName === selectedCollection
  );
  const dueCards = filtered.filter(
    (c) => c.nextReviewEpochMs <= Date.now() || c.repetitions === 0
  );
  const activeCard = dueCards[0] ?? filtered[0] ?? null;

  return (
    <div className="space-y-5">
      <GlassCard elevated>
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h1 className="font-display text-2xl font-bold">
              Vocabulary & Spaced Repetition (SM-2)
            </h1>
            <p className="text-xs text-[var(--text-secondary)]">
              {dueCards.length} due for review • {cards.length} total cards synced
            </p>
          </div>
          <button
            type="button"
            disabled={!activeCard}
            onClick={() => {
              setReviewMode((v) => !v);
              setFlipped(false);
            }}
            className="rounded-2xl bg-gradient-to-r from-sky-500 to-emerald-500 px-4 py-2 text-xs font-semibold text-slate-950 disabled:opacity-40"
          >
            {reviewMode ? "Exit Flashcards" : "Start SM-2 Review"}
          </button>
        </div>

        <div className="mt-4 flex flex-wrap gap-2">
          {collections.map((col) => (
            <button
              key={col}
              type="button"
              onClick={() => setSelectedCollection(col)}
              className={`rounded-full px-3 py-1 text-xs font-semibold ${
                selectedCollection === col
                  ? "bg-cyan-500 text-slate-950"
                  : "border border-white/15 bg-white/5"
              }`}
            >
              {col}
            </button>
          ))}
        </div>
      </GlassCard>

      {reviewMode && activeCard && (
        <GlassCard elevated className="text-center">
          <p className="text-xs uppercase tracking-wider text-cyan-400">
            {activeCard.collectionName} • Interval {activeCard.intervalDays}d • Ease{" "}
            {activeCard.easeFactor.toFixed(2)}
          </p>
          <h2 className="mt-4 font-display text-4xl font-bold">
            {activeCard.word}
          </h2>
          {flipped ? (
            <div className="mt-4 space-y-2">
              <p className="font-bengali text-2xl font-semibold text-emerald-400">
                {activeCard.banglaMeaning}
              </p>
              <p className="text-xs text-[var(--text-secondary)]">
                {activeCard.partOfSpeech} {activeCard.phonetic}
              </p>
            </div>
          ) : (
            <button
              type="button"
              onClick={() => setFlipped(true)}
              className="mt-5 inline-flex items-center gap-2 rounded-2xl border border-cyan-400/35 bg-cyan-500/15 px-5 py-2.5 text-sm font-semibold text-cyan-300"
            >
              <RotateCw className="h-4 w-4" />
              Reveal Meaning
            </button>
          )}
          <div className="mt-6 flex flex-wrap justify-center gap-2">
            {(["AGAIN", "HARD", "GOOD", "EASY"] as ReviewQuality[]).map((q) => (
              <button
                key={q}
                type="button"
                onClick={() => {
                  onReviewCard(activeCard, q);
                  setFlipped(false);
                }}
                className="rounded-xl border border-white/15 bg-white/10 px-4 py-2 text-xs font-semibold hover:bg-white/20"
              >
                {q}
              </button>
            ))}
          </div>
        </GlassCard>
      )}

      <GlassCard>
        <h2 className="font-display text-lg font-semibold">Add Custom Flashcard</h2>
        <form
          className="mt-3 grid gap-2 sm:grid-cols-4"
          onSubmit={(e) => {
            e.preventDefault();
            if (!word.trim() || !bangla.trim()) return;
            onAddManualCard(word.trim(), bangla.trim(), collection, difficulty);
            setWord("");
            setBangla("");
          }}
        >
          <input
            type="text"
            value={word}
            onChange={(e) => setWord(e.target.value)}
            placeholder="English word"
            className="liquid-input rounded-xl px-3 py-2 text-xs"
          />
          <input
            type="text"
            value={bangla}
            onChange={(e) => setBangla(e.target.value)}
            placeholder="বাংলা অর্থ"
            className="liquid-input rounded-xl px-3 py-2 text-xs"
          />
          <select
            value={difficulty}
            onChange={(e) =>
              setDifficulty(e.target.value as VocabularyDifficulty)
            }
            className="liquid-input rounded-xl px-3 py-2 text-xs"
          >
            <option value="BEGINNER">Beginner</option>
            <option value="INTERMEDIATE">Intermediate</option>
            <option value="ADVANCED">Advanced</option>
          </select>
          <button
            type="submit"
            className="rounded-xl bg-emerald-500/25 px-4 py-2 text-xs font-semibold text-emerald-300"
          >
            Save Card
          </button>
        </form>
      </GlassCard>

      <div className="grid gap-3 sm:grid-cols-2">
        {filtered.map((card) => (
          <GlassCard key={card.id}>
            <div className="flex items-start justify-between gap-2">
              <div>
                <h3 className="font-display text-lg font-semibold">{card.word}</h3>
                <p className="font-bengali text-sm text-emerald-400">
                  {card.banglaMeaning}
                </p>
                <p className="mt-1 text-[11px] text-[var(--text-secondary)]">
                  {card.collectionName} • {card.difficulty} • Next:{" "}
                  {card.intervalDays}d
                </p>
              </div>
              <div className="flex gap-1">
                <button
                  type="button"
                  onClick={() => onSpeak(card.word, "en-US")}
                  aria-label="Pronounce vocabulary word"
                  className="rounded-lg p-2 hover:bg-white/10"
                >
                  <Volume2 className="h-4 w-4 text-cyan-300" />
                </button>
                <button
                  type="button"
                  onClick={() => onDeleteCard(card.id)}
                  aria-label="Delete vocabulary card"
                  className="rounded-lg p-2 hover:bg-white/10"
                >
                  <Trash2 className="h-4 w-4 text-rose-400" />
                </button>
              </div>
            </div>
          </GlassCard>
        ))}
      </div>
    </div>
  );
};

export const SavedWordsPage: React.FC<{
  bookmarks: BookmarkItem[];
  onOpenWord: (word: string) => void;
  onRemoveBookmark: (item: BookmarkItem) => void;
}> = ({ bookmarks, onOpenWord, onRemoveBookmark }) => {
  const [filter, setFilter] = useState("");
  const items = bookmarks.filter(
    (b) =>
      b.word.toLowerCase().includes(filter.toLowerCase()) ||
      b.banglaMeaning.toLowerCase().includes(filter.toLowerCase())
  );

  const exportJson = () => {
    const blob = new Blob([JSON.stringify(bookmarks, null, 2)], {
      type: "application/json"
    });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = "lt-dictionary-saved-words.json";
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div className="space-y-5">
      <GlassCard elevated>
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h1 className="font-display text-2xl font-bold">Saved Words</h1>
            <p className="text-xs text-[var(--text-secondary)]">
              {bookmarks.length} bookmarked bilingual entries
            </p>
          </div>
          <button
            type="button"
            onClick={exportJson}
            disabled={bookmarks.length === 0}
            className="inline-flex items-center gap-1.5 rounded-2xl border border-white/15 bg-white/10 px-4 py-2 text-xs font-semibold disabled:opacity-40"
          >
            <Download className="h-3.5 w-3.5" />
            Export JSON
          </button>
        </div>
        <input
          type="search"
          value={filter}
          onChange={(e) => setFilter(e.target.value)}
          placeholder="Filter saved words…"
          className="liquid-input mt-4 w-full rounded-2xl px-4 py-2.5 text-sm"
        />
      </GlassCard>

      {items.length === 0 ? (
        <GlassCard>
          <p className="text-sm text-[var(--text-secondary)]">
            No saved words match right now.
          </p>
        </GlassCard>
      ) : (
        <div className="grid gap-3 sm:grid-cols-2">
          {items.map((item) => (
            <GlassCard key={item.id}>
              <div className="flex items-start justify-between gap-2">
                <button
                  type="button"
                  onClick={() => onOpenWord(item.word)}
                  className="text-left"
                >
                  <h2 className="font-display text-lg font-semibold">
                    {item.word}
                  </h2>
                  <p className="font-bengali text-sm text-emerald-400">
                    {item.banglaMeaning}
                  </p>
                  <p className="mt-1 text-xs text-[var(--text-secondary)]">
                    {item.partOfSpeech} {item.phonetic}
                  </p>
                </button>
                <button
                  type="button"
                  onClick={() => onRemoveBookmark(item)}
                  aria-label="Remove saved word"
                  className="rounded-lg p-2 hover:bg-white/10"
                >
                  <Trash2 className="h-4 w-4 text-rose-400" />
                </button>
              </div>
            </GlassCard>
          ))}
        </div>
      )}
    </div>
  );
};

export const SearchHistoryPage: React.FC<{
  history: SearchHistoryItem[];
  onReopenQuery: (query: string) => void;
  onDeleteItem: (item: SearchHistoryItem) => void;
  onClearAll: () => void;
}> = ({ history, onReopenQuery, onDeleteItem, onClearAll }) => (
  <div className="space-y-5">
    <GlassCard elevated>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="font-display text-2xl font-bold">Search History</h1>
          <p className="text-xs text-[var(--text-secondary)]">
            {history.length} recent bilingual lookups
          </p>
        </div>
        <button
          type="button"
          onClick={onClearAll}
          disabled={history.length === 0}
          className="rounded-2xl border border-rose-400/35 bg-rose-500/15 px-4 py-2 text-xs font-semibold text-rose-300 disabled:opacity-40"
        >
          Clear All History
        </button>
      </div>
    </GlassCard>

    <div className="space-y-2.5">
      {history.length === 0 ? (
        <GlassCard>
          <p className="text-sm text-[var(--text-secondary)]">
            Your search history is empty.
          </p>
        </GlassCard>
      ) : (
        history.map((item) => (
          <GlassCard key={item.id} className="flex items-center justify-between">
            <button
              type="button"
              onClick={() => onReopenQuery(item.query)}
              className="flex-1 text-left"
            >
              <p className="font-display font-semibold">{item.query}</p>
              <p className="font-bengali text-xs text-emerald-400">
                {item.banglaPreview}
              </p>
            </button>
            <button
              type="button"
              onClick={() => onDeleteItem(item)}
              aria-label="Delete history item"
              className="rounded-lg p-2 hover:bg-white/10"
            >
              <Trash2 className="h-4 w-4 text-rose-400" />
            </button>
          </GlassCard>
        ))
      )}
    </div>
  </div>
);

export const EnglishLearningPage: React.FC<{
  packs: OfflinePackInfo[];
  onTogglePack: (pack: OfflinePackInfo) => void;
  onOpenWord: (word: string) => void;
}> = ({ packs, onTogglePack, onOpenWord }) => {
  const lessons = [
    {
      title: "Tense Precision: Present Perfect vs Past Simple",
      rule: "Use Present Perfect (have + V3) for experience without a fixed past timestamp; use Past Simple when the time is stated.",
      bangla: "নির্দিষ্ট অতীত সময় উল্লেখ থাকলে Past Simple, আর অভিজ্ঞতা বা ফলাফল এখনও প্রাসঙ্গিক হলে Present Perfect ব্যবহৃত হয়।",
      example: "I have learned 20 words today. / I learned 20 words yesterday."
    },
    {
      title: "Adjective Order in Formal English",
      rule: "Opinion → Size → Age → Shape → Color → Origin → Material → Purpose.",
      bangla: "ইংরেজিতে একাধিক বিশেষণ বসলে মতামত, আকার, বয়স ও রঙের নির্দিষ্ট ক্রম মেনে বসতে হয়।",
      example: "A serene ancient blue Himalayan lake."
    },
    {
      title: "High-Value Academic Connectors",
      rule: "Contrast: Nevertheless, Albeit, Conversely. Cause/Effect: Consequently, Thereby.",
      bangla: "রচনা বা IELTS লেখায় যুক্তি সংযোগ করতে Nevertheless, Consequently এর মতো শব্দ ব্যবহার করুন।",
      example: "The journey was arduous; nevertheless, their resolve remained unbroken."
    }
  ];

  return (
    <div className="space-y-5">
      <GlassCard elevated>
        <h1 className="font-display text-2xl font-bold">
          English Learning Studio & Offline Dataset Packs
        </h1>
        <p className="text-xs text-[var(--text-secondary)]">
          Bilingual grammar guides + IndexedDB downloadable offline dictionary packs.
        </p>
      </GlassCard>

      <div className="grid gap-4 md:grid-cols-3">
        {lessons.map((l) => (
          <GlassCard key={l.title}>
            <BookOpen className="h-5 w-5 text-cyan-400" />
            <h2 className="mt-2 font-display text-base font-semibold">
              {l.title}
            </h2>
            <p className="mt-2 text-xs text-[var(--text-secondary)]">{l.rule}</p>
            <p className="mt-2 font-bengali text-xs text-emerald-400">
              {l.bangla}
            </p>
            <p className="mt-2 rounded-xl bg-white/5 p-2 text-xs italic">
              {l.example}
            </p>
          </GlassCard>
        ))}
      </div>

      <GlassCard>
        <h2 className="font-display text-lg font-semibold">
          Offline Dictionary Dataset Manager (IndexedDB)
        </h2>
        <div className="mt-3 grid gap-3 sm:grid-cols-2">
          {packs.map((pack) => (
            <div
              key={pack.id}
              className="flex flex-col justify-between rounded-2xl border border-white/10 bg-white/5 p-4"
            >
              <div>
                <div className="flex items-center justify-between gap-2">
                  <h3 className="font-semibold">{pack.title}</h3>
                  <span className="text-[11px] text-cyan-300">
                    {pack.entryCount} words • {pack.sizeLabel}
                  </span>
                </div>
                <p className="mt-1 text-xs text-[var(--text-secondary)]">
                  {pack.description}
                </p>
              </div>
              <button
                type="button"
                disabled={pack.id === "pack_core"}
                onClick={() => onTogglePack(pack)}
                className={`mt-3 rounded-xl py-2 text-xs font-semibold ${
                  pack.installed
                    ? "border border-emerald-400/35 bg-emerald-500/15 text-emerald-300"
                    : "bg-cyan-500 text-slate-950"
                } disabled:opacity-60`}
              >
                {pack.id === "pack_core"
                  ? "Core Pack Active"
                  : pack.installed
                    ? "Installed (Click to Remove)"
                    : "Download Pack Offline"}
              </button>
            </div>
          ))}
        </div>
        <div className="mt-4 flex flex-wrap gap-2">
          {["Pragmatic", "Ubiquitous", "Hospitality", "Algorithm"].map((w) => (
            <button
              key={w}
              type="button"
              onClick={() => onOpenWord(w)}
              className="rounded-full border border-white/15 bg-white/5 px-3 py-1 text-xs hover:bg-white/10"
            >
              Try "{w}"
            </button>
          ))}
        </div>
      </GlassCard>
    </div>
  );
};

export const DailyQuizPage: React.FC<{
  entries: DictionaryEntry[];
  vocab: VocabularyCard[];
  recentResults: QuizResultRecord[];
  onRecordResult: (record: QuizResultRecord) => void;
}> = ({ entries, vocab, recentResults, onRecordResult }) => {
  const [quizType, setQuizType] = useState<QuizType>("EN_TO_BN");
  const [difficulty, setDifficulty] =
    useState<VocabularyDifficulty>("INTERMEDIATE");
  const [questions, setQuestions] = useState<QuizQuestion[]>([]);
  const [idx, setIdx] = useState(0);
  const [selected, setSelected] = useState<number | null>(null);
  const [score, setScore] = useState(0);
  const [startedAt, setStartedAt] = useState(0);
  const [finished, setFinished] = useState(false);

  const quizModes: { id: QuizType; label: string }[] = [
    { id: "EN_TO_BN", label: "English → Bangla" },
    { id: "BN_TO_EN", label: "Bangla → English" },
    { id: "MULTIPLE_CHOICE", label: "Multiple Choice" },
    { id: "SYNONYMS", label: "Synonyms" },
    { id: "ANTONYMS", label: "Antonyms" },
    { id: "FILL_IN_BLANKS", label: "Fill in Blanks" },
    { id: "CORRECT_WORD", label: "Correct Word" },
    { id: "VOCAB_REVISION", label: "Vocab Revision" }
  ];

  const startQuiz = () => {
    const generated = generateQuizQuestions(quizType, difficulty, entries, vocab, 6);
    setQuestions(generated);
    setIdx(0);
    setSelected(null);
    setScore(0);
    setFinished(false);
    setStartedAt(Date.now());
  };

  const current = questions[idx];

  const choose = (optIdx: number) => {
    if (selected !== null || !current) return;
    setSelected(optIdx);
    if (optIdx === current.correctIndex) {
      setScore((s) => s + 1);
    }
  };

  const next = () => {
    if (idx + 1 < questions.length) {
      setIdx((i) => i + 1);
      setSelected(null);
    } else {
      const total = questions.length;
      const pct = Math.round((score / Math.max(1, total)) * 100);
      setFinished(true);
      onRecordResult({
        id: `quiz_${Date.now()}`,
        quizType,
        difficulty,
        totalQuestions: total,
        correctCount: score,
        scorePercent: pct,
        durationSeconds: Math.max(1, Math.round((Date.now() - startedAt) / 1000)),
        createdAtMs: Date.now()
      });
    }
  };

  return (
    <div className="space-y-5">
      <GlassCard elevated>
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h1 className="font-display text-2xl font-bold">Daily Bilingual Quiz</h1>
            <p className="text-xs text-[var(--text-secondary)]">
              8 interactive quiz modes synced with your LT Dictionary profile.
            </p>
          </div>
          <Trophy className="h-6 w-6 text-amber-400" />
        </div>

        <div className="mt-4 flex flex-wrap gap-2">
          {quizModes.map((m) => (
            <button
              key={m.id}
              type="button"
              onClick={() => setQuizType(m.id)}
              className={`rounded-full px-3 py-1.5 text-xs font-semibold ${
                quizType === m.id
                  ? "bg-cyan-500 text-slate-950"
                  : "border border-white/15 bg-white/5"
              }`}
            >
              {m.label}
            </button>
          ))}
        </div>

        <div className="mt-3 flex flex-wrap items-center justify-between gap-3">
          <div className="flex gap-2">
            {(["BEGINNER", "INTERMEDIATE", "ADVANCED"] as VocabularyDifficulty[]).map(
              (d) => (
                <button
                  key={d}
                  type="button"
                  onClick={() => setDifficulty(d)}
                  className={`rounded-full px-3 py-1 text-xs font-semibold ${
                    difficulty === d
                      ? "bg-emerald-500 text-slate-950"
                      : "border border-white/15 bg-white/5"
                  }`}
                >
                  {d}
                </button>
              )
            )}
          </div>
          <button
            type="button"
            onClick={startQuiz}
            className="rounded-2xl bg-gradient-to-r from-sky-500 to-emerald-500 px-5 py-2 text-xs font-semibold text-slate-950"
          >
            {questions.length > 0 ? "Restart Quiz" : "Start Quiz"}
          </button>
        </div>
      </GlassCard>

      {finished && (
        <GlassCard elevated>
          <h2 className="font-display text-xl font-bold text-emerald-400">
            Quiz Completed: {score} / {questions.length} (
            {Math.round((score / Math.max(1, questions.length)) * 100)}%)
          </h2>
          <p className="mt-1 text-xs text-[var(--text-secondary)]">
            Score recorded in your learning history.
          </p>
        </GlassCard>
      )}

      {!finished && current && (
        <GlassCard elevated>
          <p className="text-xs font-semibold text-cyan-400">
            Question {idx + 1} of {questions.length} • Score: {score}
          </p>
          <h2 className="mt-2 font-display text-xl font-semibold">
            {current.prompt}
          </h2>
          <p className="mt-1 font-bengali text-xs text-[var(--text-secondary)]">
            {current.subtitle}
          </p>
          <div className="mt-4 space-y-2.5">
            {current.options.map((opt, optIdx) => {
              const isChosen = selected === optIdx;
              const isCorrect = optIdx === current.correctIndex;
              let cls = "border-white/15 bg-white/5 hover:bg-white/10";
              if (selected !== null) {
                if (isCorrect) cls = "border-emerald-400 bg-emerald-500/20";
                else if (isChosen) cls = "border-rose-400 bg-rose-500/20";
              }
              return (
                <button
                  key={optIdx}
                  type="button"
                  onClick={() => choose(optIdx)}
                  className={`flex w-full items-center justify-between rounded-2xl border px-4 py-3 text-left text-sm ${cls}`}
                >
                  <span className="font-bengali">{opt}</span>
                  {selected !== null && isCorrect && (
                    <CheckCircle2 className="h-4 w-4 text-emerald-400" />
                  )}
                  {selected !== null && isChosen && !isCorrect && (
                    <XCircle className="h-4 w-4 text-rose-400" />
                  )}
                </button>
              );
            })}
          </div>
          {selected !== null && (
            <div className="mt-4 flex flex-wrap items-center justify-between gap-3 rounded-2xl bg-white/5 p-3">
              <p className="font-bengali text-xs text-[var(--text-secondary)]">
                {current.explanation}
              </p>
              <button
                type="button"
                onClick={next}
                className="rounded-xl bg-cyan-500 px-4 py-2 text-xs font-semibold text-slate-950"
              >
                {idx + 1 < questions.length ? "Next Question →" : "Finish Quiz"}
              </button>
            </div>
          )}
        </GlassCard>
      )}

      {recentResults.length > 0 && (
        <GlassCard>
          <h2 className="font-display text-lg font-semibold">Recent Quiz Scores</h2>
          <div className="mt-3 space-y-2">
            {recentResults.slice(0, 6).map((r) => (
              <div
                key={r.id}
                className="flex items-center justify-between rounded-xl border border-white/10 bg-white/5 px-3.5 py-2 text-xs"
              >
                <span>
                  {r.quizType} ({r.difficulty})
                </span>
                <span className="font-semibold text-emerald-400">
                  {r.correctCount}/{r.totalQuestions} ({r.scorePercent}%)
                </span>
              </div>
            ))}
          </div>
        </GlassCard>
      )}
    </div>
  );
};
