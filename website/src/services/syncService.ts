import { User } from "firebase/auth";
import {
  collection,
  deleteDoc,
  doc,
  limit,
  onSnapshot,
  orderBy,
  query,
  serverTimestamp,
  setDoc,
  where
} from "firebase/firestore";
import {
  BookmarkItem,
  QuizResultRecord,
  SearchHistoryItem,
  UserPreferences,
  UserProfileData,
  VocabularyCard
} from "../types/dictionary";
import { getFirebaseClient, safeFirestoreDocId } from "./firebase";

export function subscribeUserCollections(
  user: User,
  callbacks: {
    onProfile: (p: UserProfileData | null) => void;
    onBookmarks: (items: BookmarkItem[]) => void;
    onHistory: (items: SearchHistoryItem[]) => void;
    onVocabulary: (items: VocabularyCard[]) => void;
    onQuizzes: (items: QuizResultRecord[]) => void;
  }
): () => void {
  const { db } = getFirebaseClient();
  if (!db) return () => undefined;

  const uid = user.uid;
  const unsubProfile = onSnapshot(doc(db, "users", uid), (snap) => {
    if (!snap.exists()) {
      callbacks.onProfile(null);
      return;
    }
    const d = snap.data();
    callbacks.onProfile({
      userId: uid,
      displayName: String(d.displayName || user.displayName || "Learner"),
      email: String(d.email || user.email || ""),
      photoURL: String(d.photoURL || user.photoURL || ""),
      preferredLanguage: d.preferredLanguage === "BN_TO_EN" ? "BN_TO_EN" : "EN_TO_BN",
      theme: d.theme || "DARK_GLASS",
      learningGoal: Number(d.learningGoal || 15),
      reducedMotion: Boolean(d.reducedMotion),
      streakDays: Number(d.streakDays || 1),
      wordsLearnedToday: Number(d.wordsLearnedToday || 0),
      lastActiveDate: String(d.lastActiveDate || "")
    });
  });

  const unsubBookmarks = onSnapshot(
    query(
      collection(db, "bookmarks"),
      where("userId", "==", uid),
      orderBy("createdAt", "desc"),
      limit(120)
    ),
    (snap) => {
      callbacks.onBookmarks(
        snap.docs.map((docSnap) => {
          const d = docSnap.data();
          return {
            id: docSnap.id,
            userId: uid,
            word: String(d.word || ""),
            banglaMeaning: String(d.banglaMeaning || ""),
            partOfSpeech: String(d.partOfSpeech || ""),
            phonetic: String(d.phonetic || ""),
            notes: String(d.notes || ""),
            sourceType: d.sourceType || "OFFLINE_DICTIONARY",
            createdAtMs: d.createdAt?.toMillis?.() ?? Date.now()
          };
        })
      );
    }
  );

  const unsubHistory = onSnapshot(
    query(
      collection(db, "searchHistory"),
      where("userId", "==", uid),
      orderBy("createdAt", "desc"),
      limit(80)
    ),
    (snap) => {
      callbacks.onHistory(
        snap.docs.map((docSnap) => {
          const d = docSnap.data();
          return {
            id: docSnap.id,
            userId: uid,
            query: String(d.query || ""),
            direction: d.direction === "BN_TO_EN" ? "BN_TO_EN" : "EN_TO_BN",
            banglaPreview: String(d.banglaPreview || ""),
            sourceType: d.sourceType || "OFFLINE_DICTIONARY",
            createdAtMs: d.createdAt?.toMillis?.() ?? Date.now()
          };
        })
      );
    }
  );

  const unsubVocab = onSnapshot(
    query(
      collection(db, "vocabulary"),
      where("userId", "==", uid),
      orderBy("updatedAt", "desc"),
      limit(200)
    ),
    (snap) => {
      callbacks.onVocabulary(
        snap.docs.map((docSnap) => {
          const d = docSnap.data();
          return {
            id: docSnap.id,
            userId: uid,
            word: String(d.word || ""),
            banglaMeaning: String(d.banglaMeaning || ""),
            collectionName: String(d.collectionName || "Daily Essentials"),
            difficulty: d.difficulty || "INTERMEDIATE",
            notes: String(d.notes || ""),
            phonetic: String(d.phonetic || ""),
            partOfSpeech: String(d.partOfSpeech || ""),
            repetitions: Number(d.repetitions || 0),
            intervalDays: Number(d.intervalDays || 0),
            easeFactor: Number(d.easeFactor || 2.5),
            nextReviewEpochMs: Number(d.nextReviewEpochMs || 0),
            lastQuality: d.lastQuality || "NEW",
            createdAtMs: d.createdAt?.toMillis?.() ?? Date.now()
          };
        })
      );
    }
  );

  const unsubQuiz = onSnapshot(
    query(
      collection(db, "quizResults"),
      where("userId", "==", uid),
      orderBy("createdAt", "desc"),
      limit(40)
    ),
    (snap) => {
      callbacks.onQuizzes(
        snap.docs.map((docSnap) => {
          const d = docSnap.data();
          return {
            id: docSnap.id,
            quizType: d.quizType || "EN_TO_BN",
            difficulty: d.difficulty || "INTERMEDIATE",
            totalQuestions: Number(d.totalQuestions || 0),
            correctCount: Number(d.correctCount || 0),
            scorePercent: Number(d.scorePercent || 0),
            durationSeconds: Number(d.durationSeconds || 0),
            createdAtMs: d.createdAt?.toMillis?.() ?? Date.now()
          };
        })
      );
    }
  );

  return () => {
    unsubProfile();
    unsubBookmarks();
    unsubHistory();
    unsubVocab();
    unsubQuiz();
  };
}

export async function syncUserProfileOnSignIn(
  user: User,
  prefs: UserPreferences
): Promise<void> {
  const { db } = getFirebaseClient();
  if (!db) return;
  const today = new Date().toISOString().slice(0, 10);
  await setDoc(
    doc(db, "users", user.uid),
    {
      userId: user.uid,
      displayName: (user.displayName || "LT Learner").slice(0, 120),
      email: (user.email || "").slice(0, 180),
      photoURL: (user.photoURL || "").slice(0, 500),
      preferredLanguage: prefs.preferredLanguage,
      theme: prefs.theme,
      learningGoal: prefs.learningGoal,
      reducedMotion: prefs.reducedMotion,
      lastActiveDate: today,
      lastLoginAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    },
    { merge: true }
  );
}

export async function syncPreferencesCloud(
  user: User | null,
  prefs: UserPreferences
): Promise<void> {
  if (!user) return;
  const { db } = getFirebaseClient();
  if (!db) return;
  await setDoc(
    doc(db, "users", user.uid),
    {
      userId: user.uid,
      preferredLanguage: prefs.preferredLanguage,
      theme: prefs.theme,
      learningGoal: prefs.learningGoal,
      reducedMotion: prefs.reducedMotion,
      updatedAt: serverTimestamp()
    },
    { merge: true }
  );
}

export async function syncBookmarkCloud(
  user: User | null,
  item: BookmarkItem
): Promise<void> {
  if (!user) return;
  const { db } = getFirebaseClient();
  if (!db) return;
  const docId = safeFirestoreDocId(`${user.uid}_bm`, item.word.toLowerCase());
  await setDoc(doc(db, "bookmarks", docId), {
    userId: user.uid,
    word: item.word.slice(0, 120),
    banglaMeaning: item.banglaMeaning.slice(0, 600),
    partOfSpeech: item.partOfSpeech.slice(0, 80),
    phonetic: item.phonetic.slice(0, 120),
    notes: (item.notes || "").slice(0, 1000),
    sourceType: item.sourceType,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  });
}

export async function deleteBookmarkCloud(
  user: User | null,
  word: string
): Promise<void> {
  if (!user) return;
  const { db } = getFirebaseClient();
  if (!db) return;
  const docId = safeFirestoreDocId(`${user.uid}_bm`, word.toLowerCase());
  await deleteDoc(doc(db, "bookmarks", docId));
}

export async function syncHistoryCloud(
  user: User | null,
  item: SearchHistoryItem
): Promise<void> {
  if (!user) return;
  const { db } = getFirebaseClient();
  if (!db) return;
  const docId = safeFirestoreDocId(
    `${user.uid}_hist`,
    `${item.direction}_${item.query.toLowerCase()}`
  );
  await setDoc(doc(db, "searchHistory", docId), {
    userId: user.uid,
    query: item.query.slice(0, 160),
    direction: item.direction,
    banglaPreview: item.banglaPreview.slice(0, 300),
    sourceType: item.sourceType,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  });
}

export async function deleteHistoryCloud(
  user: User | null,
  docId: string
): Promise<void> {
  if (!user) return;
  const { db } = getFirebaseClient();
  if (!db) return;
  await deleteDoc(doc(db, "searchHistory", docId));
}

export async function upsertVocabularyCloud(
  user: User | null,
  card: VocabularyCard
): Promise<void> {
  if (!user) return;
  const { db } = getFirebaseClient();
  if (!db) return;
  const docId = card.id || safeFirestoreDocId(`${user.uid}_voc`, card.word.toLowerCase());
  await setDoc(
    doc(db, "vocabulary", docId),
    {
      userId: user.uid,
      word: card.word.slice(0, 120),
      banglaMeaning: card.banglaMeaning.slice(0, 600),
      collectionName: card.collectionName.slice(0, 60),
      difficulty: card.difficulty,
      notes: card.notes.slice(0, 1000),
      phonetic: card.phonetic.slice(0, 120),
      partOfSpeech: card.partOfSpeech.slice(0, 80),
      repetitions: card.repetitions,
      intervalDays: card.intervalDays,
      easeFactor: card.easeFactor,
      nextReviewEpochMs: card.nextReviewEpochMs,
      lastQuality: card.lastQuality,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    },
    { merge: true }
  );
}

export async function deleteVocabularyCloud(
  user: User | null,
  cardId: string
): Promise<void> {
  if (!user) return;
  const { db } = getFirebaseClient();
  if (!db) return;
  await deleteDoc(doc(db, "vocabulary", cardId));
}

export async function saveQuizResultCloud(
  user: User | null,
  record: QuizResultRecord
): Promise<void> {
  if (!user) return;
  const { db } = getFirebaseClient();
  if (!db) return;
  const docId = record.id || safeFirestoreDocId(`${user.uid}_quiz`, String(Date.now()));
  await setDoc(doc(db, "quizResults", docId), {
    userId: user.uid,
    quizType: record.quizType,
    difficulty: record.difficulty,
    totalQuestions: record.totalQuestions,
    correctCount: record.correctCount,
    scorePercent: record.scorePercent,
    durationSeconds: record.durationSeconds,
    createdAt: serverTimestamp()
  });
}
