package com.example.data.repository

import com.example.domain.model.DictionaryEntry
import com.example.domain.model.QuizQuestion
import com.example.domain.model.QuizType
import com.example.domain.model.VocabularyCard
import com.example.domain.model.VocabularyDifficulty

object QuizEngine {

    fun generateQuestions(
        type: QuizType,
        difficulty: VocabularyDifficulty,
        entries: List<DictionaryEntry>,
        userVocabulary: List<VocabularyCard>,
        count: Int = 6
    ): List<QuizQuestion> {
        val pool = entries.filter {
            it.difficulty == difficulty
        }.ifEmpty { entries }

        if (pool.size < 4 && userVocabulary.size < 4) {
            return emptyList()
        }

        return when (type) {
            QuizType.VOCAB_REVISION -> buildVocabRevision(userVocabulary, pool, count)
            QuizType.EN_TO_BN -> buildEnToBn(pool, entries, count)
            QuizType.BN_TO_EN -> buildBnToEn(pool, entries, count)
            QuizType.MULTIPLE_CHOICE -> buildMultipleChoice(pool, entries, count)
            QuizType.SYNONYMS -> buildSynonyms(pool, entries, count)
            QuizType.ANTONYMS -> buildAntonyms(pool, entries, count)
            QuizType.FILL_IN_BLANKS -> buildFillInBlanks(pool, entries, count)
            QuizType.CORRECT_WORD -> buildCorrectWord(pool, entries, count)
        }
    }

    private fun buildEnToBn(
        pool: List<DictionaryEntry>,
        all: List<DictionaryEntry>,
        count: Int
    ): List<QuizQuestion> {
        return pool.shuffled().take(count).mapIndexed { idx, target ->
            val distractors = all.filter { it.word != target.word }
                .shuffled().take(3).map { it.banglaMeaning }
            val options = (distractors + target.banglaMeaning).shuffled()
            QuizQuestion(
                id = "en_bn_$idx",
                prompt = "What is the Bangla meaning of \"${target.word}\"?",
                subtitle = "${target.partOfSpeech} • ${target.ipa}",
                options = options,
                correctIndex = options.indexOf(target.banglaMeaning),
                explanation = "${target.word} (${target.banglaPronunciation}): ${target.banglaExplanation}",
                relatedWord = target.word
            )
        }
    }

    private fun buildBnToEn(
        pool: List<DictionaryEntry>,
        all: List<DictionaryEntry>,
        count: Int
    ): List<QuizQuestion> {
        return pool.shuffled().take(count).mapIndexed { idx, target ->
            val distractors = all.filter { it.word != target.word }
                .shuffled().take(3).map { it.word }
            val options = (distractors + target.word).shuffled()
            QuizQuestion(
                id = "bn_en_$idx",
                prompt = "Select the English word for: \"${target.banglaMeaning}\"",
                subtitle = target.partOfSpeech,
                options = options,
                correctIndex = options.indexOf(target.word),
                explanation = "\"${target.word}\" means ${target.banglaMeaning}. ${target.definition}",
                relatedWord = target.word
            )
        }
    }

    private fun buildMultipleChoice(
        pool: List<DictionaryEntry>,
        all: List<DictionaryEntry>,
        count: Int
    ): List<QuizQuestion> {
        return pool.shuffled().take(count).mapIndexed { idx, target ->
            val distractors = all.filter { it.word != target.word }
                .shuffled().take(3).map { it.definition }
            val options = (distractors + target.definition).shuffled()
            QuizQuestion(
                id = "mc_$idx",
                prompt = "Choose the accurate definition of \"${target.word}\":",
                subtitle = "${target.banglaMeaning} (${target.partOfSpeech})",
                options = options,
                correctIndex = options.indexOf(target.definition),
                explanation = "${target.word}: ${target.banglaExplanation}",
                relatedWord = target.word
            )
        }
    }

    private fun buildSynonyms(
        pool: List<DictionaryEntry>,
        all: List<DictionaryEntry>,
        count: Int
    ): List<QuizQuestion> {
        val withSyns = pool.filter { it.synonyms.isNotEmpty() }.ifEmpty { all.filter { it.synonyms.isNotEmpty() } }
        return withSyns.shuffled().take(count).mapIndexed { idx, target ->
            val correct = target.synonyms.first()
            val distractors = all.filter { it.word != target.word }
                .flatMap { it.antonyms + listOf(it.word) }
                .filter { it != correct && !target.synonyms.contains(it) }
                .distinct().shuffled().take(3)
            val options = (distractors + correct).shuffled()
            QuizQuestion(
                id = "syn_$idx",
                prompt = "Which word is a synonym of \"${target.word}\"?",
                subtitle = "${target.banglaMeaning} • ${target.partOfSpeech}",
                options = options,
                correctIndex = options.indexOf(correct),
                explanation = "\"$correct\" shares a similar meaning with \"${target.word}\" (${target.banglaMeaning}).",
                relatedWord = target.word
            )
        }
    }

    private fun buildAntonyms(
        pool: List<DictionaryEntry>,
        all: List<DictionaryEntry>,
        count: Int
    ): List<QuizQuestion> {
        val withAnts = pool.filter { it.antonyms.isNotEmpty() }.ifEmpty { all.filter { it.antonyms.isNotEmpty() } }
        return withAnts.shuffled().take(count).mapIndexed { idx, target ->
            val correct = target.antonyms.first()
            val distractors = all.filter { it.word != target.word }
                .flatMap { it.synonyms }
                .filter { it != correct && !target.antonyms.contains(it) }
                .distinct().shuffled().take(3)
            val options = (distractors + correct).shuffled()
            QuizQuestion(
                id = "ant_$idx",
                prompt = "Which word is an antonym (opposite) of \"${target.word}\"?",
                subtitle = "${target.banglaMeaning} • ${target.partOfSpeech}",
                options = options,
                correctIndex = options.indexOf(correct),
                explanation = "\"$correct\" means the opposite of \"${target.word}\" (${target.banglaMeaning}).",
                relatedWord = target.word
            )
        }
    }

    private fun buildFillInBlanks(
        pool: List<DictionaryEntry>,
        all: List<DictionaryEntry>,
        count: Int
    ): List<QuizQuestion> {
        val withExamples = pool.filter { entry ->
            entry.examples.any { it.english.contains(entry.word, ignoreCase = true) }
        }.ifEmpty {
            all.filter { entry -> entry.examples.any { it.english.contains(entry.word, ignoreCase = true) } }
        }
        return withExamples.shuffled().take(count).mapIndexed { idx, target ->
            val example = target.examples.first { it.english.contains(target.word, ignoreCase = true) }
            val blanked = example.english.replace(
                Regex("\\b${Regex.escape(target.word)}\\b", RegexOption.IGNORE_CASE),
                "_____"
            )
            val distractors = all.filter { it.word != target.word }.shuffled().take(3).map { it.word }
            val options = (distractors + target.word).shuffled()
            QuizQuestion(
                id = "fill_$idx",
                prompt = blanked,
                subtitle = "Hint (বাংলা): ${example.bangla}",
                options = options,
                correctIndex = options.indexOf(target.word),
                explanation = "Complete sentence: \"${example.english}\" (${example.bangla})",
                relatedWord = target.word
            )
        }
    }

    private fun buildCorrectWord(
        pool: List<DictionaryEntry>,
        all: List<DictionaryEntry>,
        count: Int
    ): List<QuizQuestion> {
        return pool.shuffled().take(count).mapIndexed { idx, target ->
            val distractors = all.filter { it.word != target.word }.shuffled().take(3).map { it.word }
            val options = (distractors + target.word).shuffled()
            QuizQuestion(
                id = "cw_$idx",
                prompt = "Which word matches: \"${target.definition}\"?",
                subtitle = "বাংলা অর্থ: ${target.banglaMeaning}",
                options = options,
                correctIndex = options.indexOf(target.word),
                explanation = "${target.word} (${target.ipa}) — ${target.banglaExplanation}",
                relatedWord = target.word
            )
        }
    }

    private fun buildVocabRevision(
        vocab: List<VocabularyCard>,
        fallbackEntries: List<DictionaryEntry>,
        count: Int
    ): List<QuizQuestion> {
        if (vocab.size >= 4) {
            return vocab.shuffled().take(count).mapIndexed { idx, card ->
                val distractors = vocab.filter { it.word != card.word }
                    .shuffled().take(3).map { it.banglaMeaning }
                val options = (distractors + card.banglaMeaning).shuffled()
                QuizQuestion(
                    id = "vrev_$idx",
                    prompt = "Recall your saved word: \"${card.word}\"",
                    subtitle = "${card.collectionName} • ${card.difficulty}",
                    options = options,
                    correctIndex = options.indexOf(card.banglaMeaning),
                    explanation = "${card.word} = ${card.banglaMeaning}",
                    relatedWord = card.word
                )
            }
        }
        return buildEnToBn(fallbackEntries, fallbackEntries, count)
    }
}
