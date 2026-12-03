import { ReviewQuality, VocabularyCard } from "../types/dictionary";

const DAY_MS = 86_400_000;

const QUALITY_SCORE: Record<ReviewQuality, number> = {
  NEW: 0,
  AGAIN: 1,
  HARD: 3,
  GOOD: 4,
  EASY: 5
};

export function applySm2Review(
  card: VocabularyCard,
  quality: ReviewQuality,
  nowMs: number = Date.now()
): VocabularyCard {
  const q = QUALITY_SCORE[quality] ?? 4;
  const currentReps = Math.max(0, card.repetitions);
  const currentInterval = Math.max(0, card.intervalDays);
  const currentEase = Math.min(4.5, Math.max(1.3, card.easeFactor || 2.5));

  let newReps: number;
  let newInterval: number;
  if (q < 3) {
    newReps = 0;
    newInterval = 1;
  } else {
    newReps = currentReps + 1;
    if (newReps === 1) newInterval = 1;
    else if (newReps === 2) newInterval = 6;
    else newInterval = Math.max(1, Math.round(currentInterval * currentEase));
  }

  const delta = 0.1 - (5 - q) * (0.08 + (5 - q) * 0.02);
  const updatedEase = Math.round(Math.min(4.5, Math.max(1.3, currentEase + delta)) * 100) / 100;
  const nextReviewEpochMs =
    quality === "AGAIN" ? nowMs + 10 * 60_000 : nowMs + newInterval * DAY_MS;

  return {
    ...card,
    repetitions: newReps,
    intervalDays: newInterval,
    easeFactor: updatedEase,
    nextReviewEpochMs,
    lastQuality: quality
  };
}
