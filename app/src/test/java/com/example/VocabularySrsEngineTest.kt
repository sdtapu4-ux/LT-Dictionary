package com.example

import com.example.data.repository.VocabularySrsEngine
import com.example.domain.model.ReviewQuality
import com.example.domain.model.VocabularyCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VocabularySrsEngineTest {

    private fun baseCard() = VocabularyCard(
        id = "card_1",
        userId = "u1",
        word = "Epic",
        banglaMeaning = "মহাকাব্য"
    )

    @Test
    fun `first good review schedules 1 day interval and increments repetitions`() {
        val now = 1_700_000_000_000L
        val reviewed = VocabularySrsEngine.applyReview(baseCard(), ReviewQuality.GOOD, now)
        assertEquals(1L, reviewed.repetitions)
        assertEquals(1L, reviewed.intervalDays)
        assertEquals(now + 86_400_000L, reviewed.nextReviewEpochMs)
        assertEquals("GOOD", reviewed.lastQuality)
    }

    @Test
    fun `second easy review schedules 6 days and increases ease factor`() {
        val now = 1_700_000_000_000L
        val first = VocabularySrsEngine.applyReview(baseCard(), ReviewQuality.GOOD, now)
        val second = VocabularySrsEngine.applyReview(first, ReviewQuality.EASY, now + 86_400_000L)
        assertEquals(2L, second.repetitions)
        assertEquals(6L, second.intervalDays)
        assertTrue(second.easeFactor > first.easeFactor)
    }

    @Test
    fun `again review resets repetitions and sets 10 minute retry`() {
        val now = 1_700_000_000_000L
        val progressed = baseCard().copy(repetitions = 4L, intervalDays = 14L, easeFactor = 2.6)
        val failed = VocabularySrsEngine.applyReview(progressed, ReviewQuality.AGAIN, now)
        assertEquals(0L, failed.repetitions)
        assertEquals(1L, failed.intervalDays)
        assertEquals(now + 10 * 60_000L, failed.nextReviewEpochMs)
    }
}
