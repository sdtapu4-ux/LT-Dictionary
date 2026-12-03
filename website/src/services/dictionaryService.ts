import { doc, getDoc, serverTimestamp, setDoc } from "firebase/firestore";
import {
  getAllOfflineWords,
  upsertOfflineWord
} from "../lib/indexedDb";
import {
  DictionaryEntry,
  DictionaryExample,
  SearchDirection
} from "../types/dictionary";
import { getFirebaseClient, safeFirestoreDocId } from "./firebase";

export type DictionaryLookupResult =
  | { kind: "found"; entry: DictionaryEntry }
  | { kind: "suggestions"; query: string; items: DictionaryEntry[] }
  | { kind: "not_found"; query: string; reason: string };

interface FreeDictPhonetic {
  text?: string;
  audio?: string;
}

interface FreeDictDefinition {
  definition?: string;
  example?: string;
  synonyms?: string[];
  antonyms?: string[];
}

interface FreeDictMeaning {
  partOfSpeech?: string;
  definitions?: FreeDictDefinition[];
  synonyms?: string[];
  antonyms?: string[];
}

interface FreeDictResponse {
  word: string;
  phonetic?: string;
  phonetics?: FreeDictPhonetic[];
  meanings?: FreeDictMeaning[];
}

async function translateViaMyMemory(
  text: string,
  from: "en" | "bn",
  to: "en" | "bn"
): Promise<string | null> {
  if (!text.trim()) return null;
  try {
    const url = `https://api.mymemory.translated.net/get?q=${encodeURIComponent(
      text
    )}&langpair=${from}|${to}`;
    const res = await fetch(url);
    if (!res.ok) return null;
    const json = (await res.json()) as {
      responseData?: { translatedText?: string };
    };
    const translated = json.responseData?.translatedText?.trim();
    if (!translated || translated.toUpperCase().includes("MYMEMORY WARNING")) {
      return null;
    }
    return translated;
  } catch {
    return null;
  }
}

export async function searchSuggestionsOffline(
  rawQuery: string
): Promise<DictionaryEntry[]> {
  const q = rawQuery.trim().toLowerCase();
  if (!q) return [];
  const all = await getAllOfflineWords();
  return all
    .filter(
      (entry) =>
        entry.word.toLowerCase().includes(q) ||
        entry.banglaMeaning.toLowerCase().includes(q)
    )
    .sort((a, b) => {
      const aStarts = a.word.toLowerCase().startsWith(q) ? 0 : 1;
      const bStarts = b.word.toLowerCase().startsWith(q) ? 0 : 1;
      if (aStarts !== bStarts) return aStarts - bStarts;
      return a.word.localeCompare(b.word);
    })
    .slice(0, 10);
}

export async function lookupDictionaryWord(
  rawQuery: string,
  direction: SearchDirection,
  options: { allowNetwork?: boolean; uid?: string | null } = {}
): Promise<DictionaryLookupResult> {
  const queryText = rawQuery.trim();
  if (!queryText) {
    return {
      kind: "not_found",
      query: "",
      reason: "Enter an English or Bangla word to search."
    };
  }

  const allowNetwork = options.allowNetwork ?? true;
  const allOffline = await getAllOfflineWords();
  const qLower = queryText.toLowerCase();

  // 1. Offline exact English match
  const exactEn = allOffline.find((e) => e.word.toLowerCase() === qLower);
  if (exactEn) {
    return { kind: "found", entry: exactEn };
  }

  // 2. Offline Bangla or partial matches
  const partialMatches = allOffline.filter(
    (e) =>
      e.word.toLowerCase().includes(qLower) ||
      e.banglaMeaning.toLowerCase().includes(qLower)
  );

  if (direction === "BN_TO_EN") {
    const exactBn = partialMatches.find((e) =>
      e.banglaMeaning.toLowerCase().includes(qLower)
    );
    if (exactBn) {
      return { kind: "found", entry: exactBn };
    }
  }

  if (!allowNetwork) {
    if (partialMatches.length > 0) {
      return { kind: "suggestions", query: queryText, items: partialMatches };
    }
    return {
      kind: "not_found",
      query: queryText,
      reason: `"${queryText}" is not in your installed offline packs. Switch online or request an AI Explanation.`
    };
  }

  // 3. Shared Firestore dictionaryCache (if signed in)
  const { db } = getFirebaseClient();
  if (db && options.uid) {
    try {
      const docId = safeFirestoreDocId("word", qLower);
      const snap = await getDoc(doc(db, "dictionaryCache", docId));
      if (snap.exists()) {
        const d = snap.data();
        const examples: DictionaryExample[] = Array.isArray(d.examples)
          ? d.examples.map((line: string) => {
              const [en = "", bn = ""] = String(line).split(" — ", 2);
              return { english: en, bangla: bn };
            })
          : [];
        const cachedEntry: DictionaryEntry = {
          word: String(d.word || queryText),
          banglaMeaning: String(d.banglaMeaning || ""),
          banglaPronunciation: String(d.pronunciationBn || ""),
          ipa: String(d.ipa || ""),
          partOfSpeech: String(d.partOfSpeech || ""),
          definition: String(d.definition || ""),
          banglaExplanation: String(d.banglaExplanation || ""),
          synonyms: Array.isArray(d.synonyms) ? d.synonyms : [],
          antonyms: Array.isArray(d.antonyms) ? d.antonyms : [],
          examples,
          wordForms: [],
          relatedWords: [],
          commonPhrases: [],
          grammarInfo: "Synced from LT Dictionary Cloud Cache.",
          sourceType: d.sourceType || "ONLINE_API",
          difficulty: "INTERMEDIATE"
        };
        await upsertOfflineWord(cachedEntry);
        return { kind: "found", entry: cachedEntry };
      }
    } catch {
      // Continue to verified online API
    }
  }

  // 4. Online Free Dictionary API + MyMemory Bilingual Translation
  try {
    let englishLookup = queryText;
    if (direction === "BN_TO_EN") {
      const enCandidate = await translateViaMyMemory(queryText, "bn", "en");
      if (enCandidate) {
        englishLookup = enCandidate.split(/\s+/)[0].replace(/[^a-zA-Z-]/g, "");
      }
    }

    const res = await fetch(
      `https://api.dictionaryapi.dev/api/v2/entries/en/${encodeURIComponent(
        englishLookup
      )}`
    );
    if (res.ok) {
      const list = (await res.json()) as FreeDictResponse[];
      const dto = list[0];
      if (dto && dto.meanings && dto.meanings.length > 0) {
        const primary = dto.meanings[0];
        const primaryDef =
          primary.definitions?.[0]?.definition ?? "Verified lexical entry.";
        const ipa =
          dto.phonetic ||
          dto.phonetics?.find((p) => p.text)?.text ||
          "";
        const audioUrl =
          dto.phonetics?.find((p) => p.audio)?.audio || "";

        const [wordBn, defBn] = await Promise.all([
          translateViaMyMemory(dto.word, "en", "bn"),
          translateViaMyMemory(primaryDef.slice(0, 260), "en", "bn")
        ]);

        const rawExamples = (primary.definitions ?? [])
          .filter((d) => d.example)
          .slice(0, 2);
        const examples: DictionaryExample[] = await Promise.all(
          rawExamples.map(async (d) => ({
            english: d.example ?? "",
            bangla:
              (await translateViaMyMemory((d.example ?? "").slice(0, 200), "en", "bn")) ??
              ""
          }))
        );

        const synonyms = Array.from(
          new Set([
            ...(primary.synonyms ?? []),
            ...(primary.definitions ?? []).flatMap((d) => d.synonyms ?? [])
          ])
        ).slice(0, 8);

        const antonyms = Array.from(
          new Set([
            ...(primary.antonyms ?? []),
            ...(primary.definitions ?? []).flatMap((d) => d.antonyms ?? [])
          ])
        ).slice(0, 8);

        const capWord =
          dto.word.charAt(0).toUpperCase() + dto.word.slice(1);
        const entry: DictionaryEntry = {
          word: capWord,
          banglaMeaning: wordBn || (direction === "BN_TO_EN" ? queryText : "অনুবাদ অনুপলব্ধ"),
          banglaPronunciation: "",
          ipa,
          audioUrl,
          partOfSpeech: dto.meanings
            .map((m) => m.partOfSpeech || "")
            .filter(Boolean)
            .join(" / "),
          definition: primaryDef,
          banglaExplanation: defBn || wordBn || primaryDef,
          synonyms,
          antonyms,
          examples,
          wordForms: [],
          relatedWords: [],
          commonPhrases: [],
          grammarInfo: `Retrieved from verified Free Dictionary API (${dto.meanings.length} sense group(s)).`,
          sourceType: "ONLINE_API",
          difficulty: "INTERMEDIATE"
        };

        await upsertOfflineWord(entry);
        if (db && options.uid) {
          const docId = safeFirestoreDocId("word", entry.word.toLowerCase());
          void setDoc(doc(db, "dictionaryCache", docId), {
            word: entry.word,
            wordLower: entry.word.toLowerCase(),
            banglaMeaning: entry.banglaMeaning,
            ipa: entry.ipa,
            partOfSpeech: entry.partOfSpeech || "Unknown",
            definition: entry.definition,
            banglaExplanation: entry.banglaExplanation,
            synonyms: entry.synonyms,
            antonyms: entry.antonyms,
            examples: entry.examples.map((ex) => `${ex.english} — ${ex.bangla}`),
            sourceType: entry.sourceType,
            sharedPublic: true,
            createdBy: options.uid,
            createdAt: serverTimestamp(),
            updatedAt: serverTimestamp()
          }).catch(() => undefined);
        }
        return { kind: "found", entry };
      }
    }
  } catch {
    // Fall back to offline partial suggestions below
  }

  if (partialMatches.length > 0) {
    return { kind: "suggestions", query: queryText, items: partialMatches };
  }

  return {
    kind: "not_found",
    query: queryText,
    reason: `No verified dictionary entry found for "${queryText}". You can request a clearly labeled AI Explanation below.`
  };
}
