export type SearchDirection = "EN_TO_BN" | "BN_TO_EN";

export type DataSourceType =
  | "OFFLINE_DICTIONARY"
  | "ONLINE_API"
  | "AI_EXPLANATION";

export type AppThemeMode =
  | "DARK_GLASS"
  | "LIGHT_GLASS"
  | "AMOLED_BLACK"
  | "SYSTEM_DEFAULT";

export type VocabularyDifficulty = "BEGINNER" | "INTERMEDIATE" | "ADVANCED";

export type ReviewQuality = "NEW" | "AGAIN" | "HARD" | "GOOD" | "EASY";

export type QuizType =
  | "EN_TO_BN"
  | "BN_TO_EN"
  | "MULTIPLE_CHOICE"
  | "SYNONYMS"
  | "ANTONYMS"
  | "FILL_IN_BLANKS"
  | "CORRECT_WORD"
  | "VOCAB_REVISION";

export type WebPageId =
  | "home"
  | "dictionary"
  | "word-details"
  | "ai-translator"
  | "vocabulary"
  | "saved-words"
  | "search-history"
  | "english-learning"
  | "daily-quiz"
  | "profile"
  | "settings"
  | "about";

export interface DictionaryExample {
  english: string;
  bangla: string;
}

export interface DictionaryEntry {
  word: string;
  banglaMeaning: string;
  banglaPronunciation: string;
  ipa: string;
  audioUrl?: string;
  partOfSpeech: string;
  definition: string;
  banglaExplanation: string;
  synonyms: string[];
  antonyms: string[];
  examples: DictionaryExample[];
  wordForms: string[];
  relatedWords: string[];
  commonPhrases: string[];
  grammarInfo: string;
  sourceType: DataSourceType;
  difficulty: VocabularyDifficulty;
  packId?: string;
  isPopular?: boolean;
}

export interface OfflinePackInfo {
  id: string;
  title: string;
  description: string;
  entryCount: number;
  sizeLabel: string;
  installed: boolean;
}

export interface BookmarkItem {
  id: string;
  userId?: string;
  word: string;
  banglaMeaning: string;
  partOfSpeech: string;
  phonetic: string;
  notes?: string;
  sourceType: DataSourceType;
  createdAtMs: number;
}

export interface SearchHistoryItem {
  id: string;
  userId?: string;
  query: string;
  direction: SearchDirection;
  banglaPreview: string;
  sourceType: DataSourceType;
  createdAtMs: number;
}

export interface VocabularyCard {
  id: string;
  userId?: string;
  word: string;
  banglaMeaning: string;
  collectionName: string;
  difficulty: VocabularyDifficulty;
  notes: string;
  phonetic: string;
  partOfSpeech: string;
  repetitions: number;
  intervalDays: number;
  easeFactor: number;
  nextReviewEpochMs: number;
  lastQuality: ReviewQuality;
  createdAtMs: number;
}

export interface QuizQuestion {
  id: string;
  prompt: string;
  subtitle: string;
  options: string[];
  correctIndex: number;
  explanation: string;
  relatedWord: string;
}

export interface QuizResultRecord {
  id: string;
  quizType: QuizType;
  difficulty: VocabularyDifficulty;
  totalQuestions: number;
  correctCount: number;
  scorePercent: number;
  durationSeconds: number;
  createdAtMs: number;
}

export interface AiTranslationResult {
  sourceText: string;
  translatedText: string;
  detectedDirection: string;
  grammarBreakdown: string;
  correctedSentence: string;
  simpleBanglaNote: string;
  keyVocabulary: string[];
}

export interface UserPreferences {
  theme: AppThemeMode;
  reducedMotion: boolean;
  preferredLanguage: SearchDirection;
  learningGoal: number;
  speechRate: number;
}

export interface UserProfileData {
  userId: string;
  displayName: string;
  email: string;
  photoURL: string;
  preferredLanguage: SearchDirection;
  theme: AppThemeMode;
  learningGoal: number;
  reducedMotion: boolean;
  streakDays: number;
  wordsLearnedToday: number;
  lastActiveDate: string;
}
