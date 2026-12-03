import { describe, expect, it } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import App from "../App";
import { SEED_CORE_WORDS } from "../data/seedDictionary";
import { generateQuizQuestions } from "../lib/quizEngine";
import { applySm2Review } from "../lib/srsEngine";
import { lookupDictionaryWord } from "../services/dictionaryService";

describe("LT Dictionary Web Ecosystem", () => {
  it("renders Home page with Word of the Day and bilingual search", () => {
    render(<App />);
    expect(screen.getAllByText(/LT Dictionary/i).length).toBeGreaterThan(0);
    expect(screen.getByText(/WORD OF THE DAY/i)).toBeInTheDocument();
  });

  it("finds Epic in English->Bangla and মহাকাব্য in Bangla->English offline lookup", async () => {
    const enRes = await lookupDictionaryWord("Epic", "EN_TO_BN", {
      allowNetwork: false
    });
    expect(enRes.kind).toBe("found");
    if (enRes.kind === "found") {
      expect(enRes.entry.banglaMeaning).toContain("মহাকাব্য");
    }

    const bnRes = await lookupDictionaryWord("মহাকাব্য", "BN_TO_EN", {
      allowNetwork: false
    });
    expect(bnRes.kind).toBe("found");
    if (bnRes.kind === "found") {
      expect(bnRes.entry.word).toBe("Epic");
    }
  });

  it("navigates to Settings and switches Liquid Glass theme modes", async () => {
    render(<App />);
    fireEvent.click(screen.getByRole("button", { name: "Settings" }));
    await waitFor(() =>
      expect(screen.getByText(/Appearance & Preferences/i)).toBeInTheDocument()
    );
    fireEvent.click(screen.getByRole("button", { name: /AMOLED Black/i }));
    expect(document.documentElement.getAttribute("data-theme")).toBe(
      "AMOLED_BLACK"
    );
  });

  it("computes SM-2 spaced repetition intervals correctly", () => {
    const base = {
      id: "v1",
      word: "Epic",
      banglaMeaning: "মহাকাব্য",
      collectionName: "Core",
      difficulty: "INTERMEDIATE" as const,
      notes: "",
      phonetic: "/ˈɛpɪk/",
      partOfSpeech: "Noun",
      repetitions: 0,
      intervalDays: 0,
      easeFactor: 2.5,
      nextReviewEpochMs: 0,
      lastQuality: "NEW" as const,
      createdAtMs: 0
    };
    const r1 = applySm2Review(base, "GOOD", 1_700_000_000_000);
    expect(r1.repetitions).toBe(1);
    expect(r1.intervalDays).toBe(1);
    const r2 = applySm2Review(r1, "EASY", 1_700_086_400_000);
    expect(r2.repetitions).toBe(2);
    expect(r2.intervalDays).toBe(6);
  });

  it("generates all 8 quiz types cleanly", () => {
    const modes = [
      "EN_TO_BN",
      "BN_TO_EN",
      "MULTIPLE_CHOICE",
      "SYNONYMS",
      "ANTONYMS",
      "FILL_IN_BLANKS",
      "CORRECT_WORD",
      "VOCAB_REVISION"
    ] as const;

    for (const mode of modes) {
      const qs = generateQuizQuestions(mode, "INTERMEDIATE", SEED_CORE_WORDS, [], 3);
      expect(qs.length).toBeGreaterThan(0);
      qs.forEach((q) => {
        expect(q.options.length).toBe(4);
        expect(q.correctIndex).toBeGreaterThanOrEqual(0);
      });
    }
  });
});
