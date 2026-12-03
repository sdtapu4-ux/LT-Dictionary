import {
  DictionaryEntry,
  QuizQuestion,
  QuizType,
  VocabularyCard,
  VocabularyDifficulty
} from "../types/dictionary";

function shuffle<T>(arr: T[]): T[] {
  const copy = [...arr];
  for (let i = copy.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [copy[i], copy[j]] = [copy[j], copy[i]];
  }
  return copy;
}

export function generateQuizQuestions(
  type: QuizType,
  difficulty: VocabularyDifficulty,
  entries: DictionaryEntry[],
  vocab: VocabularyCard[],
  count = 6
): QuizQuestion[] {
  const filtered = entries.filter((e) => e.difficulty === difficulty);
  const pool = filtered.length >= 4 ? filtered : entries;
  if (pool.length < 4 && vocab.length < 4) return [];

  if (type === "VOCAB_REVISION" && vocab.length >= 4) {
    return shuffle(vocab)
      .slice(0, count)
      .map((card, idx) => {
        const distractors = shuffle(vocab.filter((c) => c.word !== card.word))
          .slice(0, 3)
          .map((c) => c.banglaMeaning);
        const options = shuffle([...distractors, card.banglaMeaning]);
        return {
          id: `vrev_${idx}`,
          prompt: `Recall your saved word: "${card.word}"`,
          subtitle: `${card.collectionName} • ${card.difficulty}`,
          options,
          correctIndex: options.indexOf(card.banglaMeaning),
          explanation: `${card.word} = ${card.banglaMeaning}`,
          relatedWord: card.word
        };
      });
  }

  return shuffle(pool)
    .slice(0, count)
    .map((target, idx) => {
      const others = shuffle(entries.filter((e) => e.word !== target.word));
      switch (type) {
        case "BN_TO_EN": {
          const options = shuffle([
            ...others.slice(0, 3).map((e) => e.word),
            target.word
          ]);
          return {
            id: `bn_en_${idx}`,
            prompt: `Select the English word for: "${target.banglaMeaning}"`,
            subtitle: target.partOfSpeech,
            options,
            correctIndex: options.indexOf(target.word),
            explanation: `${target.word} = ${target.banglaMeaning}. ${target.definition}`,
            relatedWord: target.word
          };
        }
        case "MULTIPLE_CHOICE": {
          const options = shuffle([
            ...others.slice(0, 3).map((e) => e.definition),
            target.definition
          ]);
          return {
            id: `mc_${idx}`,
            prompt: `Choose the accurate definition of "${target.word}":`,
            subtitle: `${target.banglaMeaning} (${target.partOfSpeech})`,
            options,
            correctIndex: options.indexOf(target.definition),
            explanation: `${target.word}: ${target.banglaExplanation}`,
            relatedWord: target.word
          };
        }
        case "SYNONYMS": {
          const syn = target.synonyms[0] ?? target.relatedWords[0] ?? "Notable";
          const dist = others
            .flatMap((e) => e.antonyms)
            .filter((x) => x !== syn && !target.synonyms.includes(x))
            .slice(0, 3);
          while (dist.length < 3) {
            const candidate = others[dist.length]?.word;
            if (candidate && candidate !== syn) dist.push(candidate);
            else break;
          }
          const options = shuffle([...dist, syn]);
          return {
            id: `syn_${idx}`,
            prompt: `Which word is a synonym of "${target.word}"?`,
            subtitle: `${target.banglaMeaning} • ${target.partOfSpeech}`,
            options,
            correctIndex: options.indexOf(syn),
            explanation: `"${syn}" shares a similar meaning with "${target.word}".`,
            relatedWord: target.word
          };
        }
        case "ANTONYMS": {
          const ant = target.antonyms[0] ?? "Ordinary";
          const dist = others
            .flatMap((e) => e.synonyms)
            .filter((x) => x !== ant && !target.antonyms.includes(x))
            .slice(0, 3);
          while (dist.length < 3) {
            const candidate = others[dist.length]?.word;
            if (candidate && candidate !== ant) dist.push(candidate);
            else break;
          }
          const options = shuffle([...dist, ant]);
          return {
            id: `ant_${idx}`,
            prompt: `Which word is an antonym of "${target.word}"?`,
            subtitle: `${target.banglaMeaning} • ${target.partOfSpeech}`,
            options,
            correctIndex: options.indexOf(ant),
            explanation: `"${ant}" means the opposite of "${target.word}".`,
            relatedWord: target.word
          };
        }
        case "FILL_IN_BLANKS": {
          const ex = target.examples[0] ?? {
            english: `Learning ${target.word} improves expression.`,
            bangla: target.banglaExplanation
          };
          const blanked = ex.english.replace(
            new RegExp(`\\b${target.word}\\b`, "i"),
            "_____"
          );
          const options = shuffle([
            ...others.slice(0, 3).map((e) => e.word),
            target.word
          ]);
          return {
            id: `fill_${idx}`,
            prompt: blanked,
            subtitle: `বাংলা ইঙ্গিত: ${ex.bangla}`,
            options,
            correctIndex: options.indexOf(target.word),
            explanation: `Complete sentence: "${ex.english}"`,
            relatedWord: target.word
          };
        }
        case "CORRECT_WORD": {
          const options = shuffle([
            ...others.slice(0, 3).map((e) => e.word),
            target.word
          ]);
          return {
            id: `cw_${idx}`,
            prompt: `Which word matches: "${target.definition}"?`,
            subtitle: `বাংলা অর্থ: ${target.banglaMeaning}`,
            options,
            correctIndex: options.indexOf(target.word),
            explanation: `${target.word} (${target.ipa}) — ${target.banglaExplanation}`,
            relatedWord: target.word
          };
        }
        case "EN_TO_BN":
        default: {
          const options = shuffle([
            ...others.slice(0, 3).map((e) => e.banglaMeaning),
            target.banglaMeaning
          ]);
          return {
            id: `en_bn_${idx}`,
            prompt: `What is the Bangla meaning of "${target.word}"?`,
            subtitle: `${target.partOfSpeech} • ${target.ipa}`,
            options,
            correctIndex: options.indexOf(target.banglaMeaning),
            explanation: `${target.word} (${target.banglaPronunciation}): ${target.banglaExplanation}`,
            relatedWord: target.word
          };
        }
      }
    });
}
