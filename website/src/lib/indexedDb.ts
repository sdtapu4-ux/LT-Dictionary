import {
  DEFAULT_OFFLINE_PACKS,
  PACK_EXTRA_WORDS,
  SEED_CORE_WORDS
} from "../data/seedDictionary";
import {
  BookmarkItem,
  DictionaryEntry,
  OfflinePackInfo,
  SearchHistoryItem,
  UserPreferences
} from "../types/dictionary";

const DB_NAME = "lt_dictionary_web_db";
const DB_VERSION = 1;
const PREFS_KEY = "lt_dictionary_prefs_v1";
const MEM_FALLBACK_WORDS = new Map<string, DictionaryEntry>();
const MEM_FALLBACK_PACKS = new Map<string, OfflinePackInfo>();

function hasIndexedDb(): boolean {
  return typeof indexedDB !== "undefined";
}

function openDb(): Promise<IDBDatabase> {
  return new Promise((resolve, reject) => {
    if (!hasIndexedDb()) {
      reject(new Error("IndexedDB unavailable"));
      return;
    }
    const req = indexedDB.open(DB_NAME, DB_VERSION);
    req.onupgradeneeded = () => {
      const db = req.result;
      if (!db.objectStoreNames.contains("words")) {
        db.createObjectStore("words", { keyPath: "wordLower" });
      }
      if (!db.objectStoreNames.contains("packs")) {
        db.createObjectStore("packs", { keyPath: "id" });
      }
      if (!db.objectStoreNames.contains("bookmarks")) {
        db.createObjectStore("bookmarks", { keyPath: "id" });
      }
      if (!db.objectStoreNames.contains("history")) {
        db.createObjectStore("history", { keyPath: "id" });
      }
    };
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

async function idbGetAll<T>(storeName: string): Promise<T[]> {
  try {
    const db = await openDb();
    return await new Promise((resolve, reject) => {
      const tx = db.transaction(storeName, "readonly");
      const req = tx.objectStore(storeName).getAll();
      req.onsuccess = () => resolve(req.result as T[]);
      req.onerror = () => reject(req.error);
    });
  } catch {
    return [];
  }
}

async function idbPutMany<T>(storeName: string, items: T[]): Promise<void> {
  try {
    const db = await openDb();
    await new Promise<void>((resolve, reject) => {
      const tx = db.transaction(storeName, "readwrite");
      const store = tx.objectStore(storeName);
      items.forEach((item) => store.put(item));
      tx.oncomplete = () => resolve();
      tx.onerror = () => reject(tx.error);
    });
  } catch {
    // Fallback handled gracefully by caller
  }
}

async function idbDelete(storeName: string, key: string): Promise<void> {
  try {
    const db = await openDb();
    await new Promise<void>((resolve, reject) => {
      const tx = db.transaction(storeName, "readwrite");
      tx.objectStore(storeName).delete(key);
      tx.oncomplete = () => resolve();
      tx.onerror = () => reject(tx.error);
    });
  } catch {
    // Fallback
  }
}

export async function ensureOfflineSeeded(): Promise<void> {
  if (MEM_FALLBACK_WORDS.size === 0) {
    SEED_CORE_WORDS.forEach((w) => MEM_FALLBACK_WORDS.set(w.word.toLowerCase(), w));
  }
  if (MEM_FALLBACK_PACKS.size === 0) {
    DEFAULT_OFFLINE_PACKS.forEach((p) => MEM_FALLBACK_PACKS.set(p.id, p));
  }
  if (!hasIndexedDb()) return;

  const existing = await idbGetAll<DictionaryEntry & { wordLower: string }>("words");
  if (existing.length === 0) {
    await idbPutMany(
      "words",
      SEED_CORE_WORDS.map((w) => ({ ...w, wordLower: w.word.toLowerCase() }))
    );
  }
  const existingPacks = await idbGetAll<OfflinePackInfo>("packs");
  if (existingPacks.length === 0) {
    await idbPutMany("packs", DEFAULT_OFFLINE_PACKS);
  }
}

export async function getAllOfflineWords(): Promise<DictionaryEntry[]> {
  await ensureOfflineSeeded();
  if (!hasIndexedDb()) {
    return Array.from(MEM_FALLBACK_WORDS.values());
  }
  const rows = await idbGetAll<DictionaryEntry & { wordLower: string }>("words");
  return rows.length > 0 ? rows : SEED_CORE_WORDS;
}

export async function upsertOfflineWord(entry: DictionaryEntry): Promise<void> {
  MEM_FALLBACK_WORDS.set(entry.word.toLowerCase(), entry);
  await idbPutMany("words", [{ ...entry, wordLower: entry.word.toLowerCase() }]);
}

export async function getOfflinePacks(): Promise<OfflinePackInfo[]> {
  await ensureOfflineSeeded();
  if (!hasIndexedDb()) {
    return Array.from(MEM_FALLBACK_PACKS.values());
  }
  const rows = await idbGetAll<OfflinePackInfo>("packs");
  return rows.length > 0 ? rows : DEFAULT_OFFLINE_PACKS;
}

export async function installOfflinePack(packId: string): Promise<void> {
  const words = PACK_EXTRA_WORDS[packId] ?? [];
  words.forEach((w) => MEM_FALLBACK_WORDS.set(w.word.toLowerCase(), w));
  const pack = MEM_FALLBACK_PACKS.get(packId);
  if (pack) MEM_FALLBACK_PACKS.set(packId, { ...pack, installed: true });

  await idbPutMany(
    "words",
    words.map((w) => ({ ...w, wordLower: w.word.toLowerCase() }))
  );
  const packs = await getOfflinePacks();
  const updated = packs.map((p) => (p.id === packId ? { ...p, installed: true } : p));
  await idbPutMany("packs", updated);
}

export async function uninstallOfflinePack(packId: string): Promise<void> {
  if (packId === "pack_core") return;
  const words = PACK_EXTRA_WORDS[packId] ?? [];
  for (const w of words) {
    MEM_FALLBACK_WORDS.delete(w.word.toLowerCase());
    await idbDelete("words", w.word.toLowerCase());
  }
  const packs = await getOfflinePacks();
  const updated = packs.map((p) => (p.id === packId ? { ...p, installed: false } : p));
  updated.forEach((p) => MEM_FALLBACK_PACKS.set(p.id, p));
  await idbPutMany("packs", updated);
}

export async function getLocalBookmarks(): Promise<BookmarkItem[]> {
  return idbGetAll<BookmarkItem>("bookmarks");
}

export async function saveLocalBookmark(item: BookmarkItem): Promise<void> {
  await idbPutMany("bookmarks", [item]);
}

export async function deleteLocalBookmark(id: string): Promise<void> {
  await idbDelete("bookmarks", id);
}

export async function getLocalHistory(): Promise<SearchHistoryItem[]> {
  const rows = await idbGetAll<SearchHistoryItem>("history");
  return rows.sort((a, b) => b.createdAtMs - a.createdAtMs);
}

export async function saveLocalHistory(item: SearchHistoryItem): Promise<void> {
  await idbPutMany("history", [item]);
}

export async function deleteLocalHistory(id: string): Promise<void> {
  await idbDelete("history", id);
}

export async function clearLocalHistory(): Promise<void> {
  try {
    const db = await openDb();
    await new Promise<void>((resolve, reject) => {
      const tx = db.transaction("history", "readwrite");
      tx.objectStore("history").clear();
      tx.oncomplete = () => resolve();
      tx.onerror = () => reject(tx.error);
    });
  } catch {
    // ignore
  }
}

export const DEFAULT_PREFS: UserPreferences = {
  theme: "DARK_GLASS",
  reducedMotion: false,
  preferredLanguage: "EN_TO_BN",
  learningGoal: 15,
  speechRate: 1.0
};

export function loadPreferences(): UserPreferences {
  try {
    const raw = localStorage.getItem(PREFS_KEY);
    if (!raw) return DEFAULT_PREFS;
    return { ...DEFAULT_PREFS, ...JSON.parse(raw) };
  } catch {
    return DEFAULT_PREFS;
  }
}

export function savePreferences(prefs: UserPreferences): void {
  try {
    localStorage.setItem(PREFS_KEY, JSON.stringify(prefs));
  } catch {
    // ignore
  }
}
