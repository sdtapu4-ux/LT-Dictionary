package com.example.data.repository

import com.example.domain.model.ReviewQuality
import com.example.domain.model.VocabularyCard
import kotlin.math.roundToLong

object VocabularySrsEngine {
    private const val DAY_MS = 86_400_000L

    fun applyReview(
        card: VocabularyCard,
        quality: ReviewQuality,
        nowMs: Long = System.currentTimeMillis()
    ): VocabularyCard {
        val q = quality.sm2Score.coerceIn(0, 5)
        val currentReps = card.repetitions.toInt().coerceAtLeast(0)
        val currentInterval = card.intervalDays.toInt().coerceAtLeast(0)
        val currentEase = card.easeFactor.coerceIn(1.3, 4.5)

        val newReps: Int
        val newInterval: Int
        if (q < 3) {
            newReps = 0
            newInterval = 1
        } else {
            newReps = currentReps + 1
            newInterval = when (newReps) {
                1 -> 1
                2 -> 6
                else -> (currentInterval * currentEase).roundToLong().toInt().coerceAtLeast(1)
            }
        }

        val delta = 0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)
        val updatedEase = (currentEase + delta).coerceIn(1.3, 4.5)
        val nextReviewMs = if (quality == ReviewQuality.AGAIN) {
            nowMs + 10 * 60_000L // 10 minutes retry
        } else {
            nowMs + newInterval.toLong() * DAY_MS
        }

        return card.copy(
            repetitions = newReps.toLong(),
            intervalDays = newInterval.toLong(),
            easeFactor = (updatedEase * 100).roundToLong() / 100.0,
            nextReviewEpochMs = nextReviewMs,
            lastQuality = quality.name
        )
    }
}
