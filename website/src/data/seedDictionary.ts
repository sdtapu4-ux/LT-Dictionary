import { DictionaryEntry, OfflinePackInfo } from "../types/dictionary";

export const PACK_CORE = "pack_core";
export const PACK_ACADEMIC = "pack_academic";
export const PACK_DAILY = "pack_daily";
export const PACK_TECH = "pack_tech";

export const DEFAULT_OFFLINE_PACKS: OfflinePackInfo[] = [
  {
    id: PACK_CORE,
    title: "Core English–Bangla Essentials",
    description:
      "Verified foundational English & Bangla words with IPA, pronunciation, examples, and grammar notes.",
    entryCount: 15,
    sizeLabel: "Built-in",
    installed: true
  },
  {
    id: PACK_ACADEMIC,
    title: "Academic & IELTS Mastery Pack",
    description:
      "High-frequency academic verbs, adjectives, and formal Bangla equivalents for exams.",
    entryCount: 5,
    sizeLabel: "145 KB",
    installed: false
  },
  {
    id: PACK_DAILY,
    title: "Daily Conversation & Expressions",
    description:
      "Everyday bilingual phrases, polite expressions, and real-life conversational vocabulary.",
    entryCount: 5,
    sizeLabel: "128 KB",
    installed: false
  },
  {
    id: PACK_TECH,
    title: "Technology & Career Lexicon",
    description:
      "Modern software, science, communication, and workplace English–Bangla terms.",
    entryCount: 5,
    sizeLabel: "132 KB",
    installed: false
  }
];

export const SEED_CORE_WORDS: DictionaryEntry[] = [
  {
    word: "Epic",
    banglaMeaning: "মহাকাব্য, মহাকাব্যিক, অসাধারণ",
    banglaPronunciation: "এপিক",
    ipa: "/ˈɛpɪk/",
    partOfSpeech: "Noun / Adjective",
    definition:
      "A long narrative poem about heroic events or legendary figures; remarkably grand or impressive.",
    banglaExplanation:
      "বীরত্বপূর্ণ ঘটনা অথবা কিংবদন্তির চরিত্র নিয়ে রচিত দীর্ঘ কাব্য বা বিশাল ও অসাধারণ কোনো ঘটনা।",
    synonyms: ["Legendary", "Heroic", "Grand", "Monumental"],
    antonyms: ["Ordinary", "Common", "Trivial"],
    examples: [
      { english: "The story was epic.", bangla: "গল্পটি ছিল অসাধারণ।" },
      {
        english: "Homer composed an epic about ancient heroes.",
        bangla: "হোমার প্রাচীন বীরদের নিয়ে একটি মহাকাব্য রচনা করেছিলেন।"
      }
    ],
    wordForms: ["epics (plural)", "epically (adverb)"],
    relatedWords: ["Saga", "Odyssey", "Legend"],
    commonPhrases: ["epic journey", "epic proportions", "modern epic"],
    grammarInfo: "Countable noun (an epic) or gradable adjective before nouns.",
    sourceType: "OFFLINE_DICTIONARY",
    difficulty: "INTERMEDIATE",
    packId: PACK_CORE,
    isPopular: true
  },
  {
    word: "Serene",
    banglaMeaning: "শান্ত, প্রশান্ত, নির্মল",
    banglaPronunciation: "সেরিন",
    ipa: "/səˈriːn/",
    partOfSpeech: "Adjective",
    definition: "Calm, peaceful, and untroubled; tranquil in appearance or mood.",
    banglaExplanation: "গভীরভাবে শান্ত, অচঞ্চল ও নির্মল পরিবেশ বা মানসিক অবস্থা।",
    synonyms: ["Calm", "Tranquil", "Peaceful", "Placid"],
    antonyms: ["Agitated", "Turbulent", "Chaotic"],
    examples: [
      {
        english: "The lake looked serene at dawn.",
        bangla: "ভোরবেলা হ্রদটি অত্যন্ত শান্ত দেখাচ্ছিল।"
      }
    ],
    wordForms: ["serenely (adverb)", "serenity (noun)"],
    relatedWords: ["Tranquility", "Composure"],
    commonPhrases: ["serene atmosphere", "serene expression"],
    grammarInfo: "Gradable adjective (more serene, most serene).",
    sourceType: "OFFLINE_DICTIONARY",
    difficulty: "INTERMEDIATE",
    packId: PACK_CORE,
    isPopular: true
  },
  {
    word: "Resilient",
    banglaMeaning: "স্থিতিস্থাপক, দৃঢ়চেতা, সহনশীল",
    banglaPronunciation: "রেজিলিয়েন্ট",
    ipa: "/rɪˈzɪljənt/",
    partOfSpeech: "Adjective",
    definition:
      "Able to withstand or recover quickly from difficult conditions or setbacks.",
    banglaExplanation: "কঠিন পরিস্থিতি বা আঘাত সামলে দ্রুত ঘুরে দাঁড়াতে সক্ষম।",
    synonyms: ["Tough", "Adaptable", "Flexible", "Hardy"],
    antonyms: ["Fragile", "Brittle", "Vulnerable"],
    examples: [
      {
        english: "Communities remain resilient after hardship.",
        bangla: "কষ্টের পরও মানুষ দৃঢ়চেতা থাকে।"
      }
    ],
    wordForms: ["resilience (noun)", "resiliently (adverb)"],
    relatedWords: ["Perseverance", "Endurance"],
    commonPhrases: ["resilient mindset", "economically resilient"],
    grammarInfo: "Adjective commonly paired with 'against' or 'in the face of'.",
    sourceType: "OFFLINE_DICTIONARY",
    difficulty: "INTERMEDIATE",
    packId: PACK_CORE,
    isPopular: true
  },
  {
    word: "Eloquence",
    banglaMeaning: "বাগ্মিতা, সুন্দর ও প্রাঞ্জল বক্তৃতা",
    banglaPronunciation: "এলোকুয়েন্স",
    ipa: "/ˈɛləkwəns/",
    partOfSpeech: "Noun",
    definition: "Fluent, persuasive, and graceful speaking or writing.",
    banglaExplanation: "সুন্দর, প্রাঞ্জল এবং হৃদয়গ্রাহীভাবে কথা বলা বা লেখার দক্ষতা।",
    synonyms: ["Fluency", "Articulateness", "Persuasiveness"],
    antonyms: ["Inarticulateness", "Hesitation"],
    examples: [
      {
        english: "She spoke with remarkable eloquence.",
        bangla: "তিনি অসাধারণ বাগ্মিতার সাথে বক্তব্য রাখলেন।"
      }
    ],
    wordForms: ["eloquent (adjective)", "eloquently (adverb)"],
    relatedWords: ["Rhetoric", "Expression"],
    commonPhrases: ["quiet eloquence", "speak with eloquence"],
    grammarInfo: "Uncountable abstract noun.",
    sourceType: "OFFLINE_DICTIONARY",
    difficulty: "ADVANCED",
    packId: PACK_CORE,
    isPopular: true
  },
  {
    word: "Diligent",
    banglaMeaning: "পরিশ্রমী, অধ্যবসায়ী, মনোযোগী",
    banglaPronunciation: "ডিলিজেন্ট",
    ipa: "/ˈdɪlɪdʒənt/",
    partOfSpeech: "Adjective",
    definition: "Having or showing care and conscientiousness in one's work or duties.",
    banglaExplanation: "নিষ্ঠা ও মনোযোগের সাথে নিয়মিত পরিশ্রম করে এমন।",
    synonyms: ["Industrious", "Hardworking", "Assiduous", "Thorough"],
    antonyms: ["Lazy", "Negligent", "Careless"],
    examples: [
      {
        english: "Diligent students master new vocabulary quickly.",
        bangla: "পরিশ্রমী শিক্ষার্থীরা দ্রুত নতুন শব্দভাণ্ডার আয়ত্ত করে।"
      }
    ],
    wordForms: ["diligence (noun)", "diligently (adverb)"],
    relatedWords: ["Dedicated", "Meticulous"],
    commonPhrases: ["diligent effort", "due diligence"],
    grammarInfo: "Gradable adjective.",
    sourceType: "OFFLINE_DICTIONARY",
    difficulty: "INTERMEDIATE",
    packId: PACK_CORE,
    isPopular: true
  },
  {
    word: "Empathy",
    banglaMeaning: "সহমর্মিতা, সমানুভূতি",
    banglaPronunciation: "এম্প্যাথি",
    ipa: "/ˈɛmpəθi/",
    partOfSpeech: "Noun",
    definition: "The ability to understand and share the feelings of another person.",
    banglaExplanation: "অন্যের অবস্থানে নিজেকে কল্পনা করে তার অনুভূতি বোঝার ক্ষমতা।",
    synonyms: ["Compassion", "Understanding", "Sensitivity"],
    antonyms: ["Callousness", "Apathy"],
    examples: [
      {
        english: "Empathy builds trust in every relationship.",
        bangla: "সহমর্মিতা প্রতিটি সম্পর্কে বিশ্বাস গড়ে তোলে।"
      }
    ],
    wordForms: ["empathetic (adjective)", "empathize (verb)"],
    relatedWords: ["Sympathy", "Rapport"],
    commonPhrases: ["show empathy", "lack of empathy"],
    grammarInfo: "Uncountable noun.",
    sourceType: "OFFLINE_DICTIONARY",
    difficulty: "INTERMEDIATE",
    packId: PACK_CORE,
    isPopular: true
  },
  {
    word: "Gratitude",
    banglaMeaning: "কৃতজ্ঞতা, ধন্যবাদবোধ",
    banglaPronunciation: "গ্র্যাটিচিউড",
    ipa: "/ˈɡrætɪtjuːd/",
    partOfSpeech: "Noun",
    definition: "The quality of being thankful and readiness to show appreciation.",
    banglaExplanation: "উপকার বা প্রাপ্তির জন্য আন্তরিক কৃতজ্ঞতা ও ধন্যবাদ প্রকাশের মানসিকতা।",
    synonyms: ["Thankfulness", "Appreciation", "Recognition"],
    antonyms: ["Ingratitude", "Resentment"],
    examples: [
      {
        english: "She expressed gratitude to her mentors.",
        bangla: "তিনি তার শিক্ষকদের প্রতি কৃতজ্ঞতা প্রকাশ করেছেন।"
      }
    ],
    wordForms: ["grateful (adjective)", "gratefully (adverb)"],
    relatedWords: ["Kindness", "Politeness"],
    commonPhrases: ["deep gratitude", "express gratitude"],
    grammarInfo: "Uncountable noun.",
    sourceType: "OFFLINE_DICTIONARY",
    difficulty: "BEGINNER",
    packId: PACK_CORE,
    isPopular: true
  },
  {
    word: "Knowledge",
    banglaMeaning: "জ্ঞান, বিদ্যা, অবগতি",
    banglaPronunciation: "নলেজ",
    ipa: "/ˈnɒlɪdʒ/",
    partOfSpeech: "Noun",
    definition:
      "Facts, information, and skills acquired through experience or education.",
    banglaExplanation: "অভিজ্ঞতা, অধ্যয়ন বা শিক্ষার মাধ্যমে অর্জিত তথ্য ও গভীর উপলব্ধি।",
    synonyms: ["Wisdom", "Understanding", "Expertise", "Learning"],
    antonyms: ["Ignorance", "Illiteracy"],
    examples: [
      {
        english: "Reading daily expands your knowledge.",
        bangla: "প্রতিদিন পড়া আপনার জ্ঞান বৃদ্ধি করে।"
      }
    ],
    wordForms: ["knowledgeable (adjective)", "know (verb)"],
    relatedWords: ["Insight", "Scholarship"],
    commonPhrases: ["general knowledge", "pursuit of knowledge"],
    grammarInfo: "Uncountable noun.",
    sourceType: "OFFLINE_DICTIONARY",
    difficulty: "BEGINNER",
    packId: PACK_CORE,
    isPopular: true
  },
  {
    word: "Curiosity",
    banglaMeaning: "কৌতূহল, জানার আগ্রহ",
    banglaPronunciation: "কিউরিওসিটি",
    ipa: "/ˌkjʊəriˈɒsəti/",
    partOfSpeech: "Noun",
    definition: "A strong desire to know or learn something.",
    banglaExplanation: "নতুন কিছু জানার বা শেখার প্রবল আগ্রহ ও কৌতূহল।",
    synonyms: ["Inquisitiveness", "Interest", "Wonder"],
    antonyms: ["Indifference", "Apathy"],
    examples: [
      {
        english: "Curiosity drives scientific discovery.",
        bangla: "কৌতূহল বৈজ্ঞানিক আবিষ্কারকে এগিয়ে নিয়ে যায়।"
      }
    ],
    wordForms: ["curious (adjective)", "curiously (adverb)"],
    relatedWords: ["Exploration", "Inquiry"],
    commonPhrases: ["out of curiosity", "spark curiosity"],
    grammarInfo: "Usually uncountable.",
    sourceType: "OFFLINE_DICTIONARY",
    difficulty: "BEGINNER",
    packId: PACK_CORE,
    isPopular: false
  },
  {
    word: "Illuminate",
    banglaMeaning: "আলোকিত করা, স্পষ্ট করা, ব্যাখ্যা করা",
    banglaPronunciation: "ইলুমিনেট",
    ipa: "/ɪˈluːmɪneɪt/",
    partOfSpeech: "Verb",
    definition: "To light up brightly; to clarify or make something easier to understand.",
    banglaExplanation: "কোনো স্থান আলো দিয়ে উজ্জ্বল করা অথবা জটিল বিষয় সহজভাবে ব্যাখ্যা করা।",
    synonyms: ["Brighten", "Clarify", "Enlighten", "Explain"],
    antonyms: ["Darken", "Obscure", "Confuse"],
    examples: [
      {
        english: "Examples illuminate difficult grammar rules.",
        bangla: "উদাহরণ কঠিন ব্যাকরণের নিয়ম স্পষ্ট করে দেয়।"
      }
    ],
    wordForms: ["illuminates", "illuminated", "illumination (noun)"],
    relatedWords: ["Clarity", "Insight"],
    commonPhrases: ["illuminate the path", "illuminate the issue"],
    grammarInfo: "Transitive verb.",
    sourceType: "OFFLINE_DICTIONARY",
    difficulty: "INTERMEDIATE",
    packId: PACK_CORE,
    isPopular: false
  },
  {
    word: "Harmony",
    banglaMeaning: "সঙ্গতি, সম্প্রীতি, ঐক্যতান",
    banglaPronunciation: "হারমনি",
    ipa: "/ˈhɑːməni/",
    partOfSpeech: "Noun",
    definition:
      "Agreement in action, opinion, or feeling; pleasing combination of musical notes.",
    banglaExplanation: "মিল, শান্তিপূর্ণ সহাবস্থান অথবা সুরের মধুর সামঞ্জস্য।",
    synonyms: ["Agreement", "Accord", "Unity", "Peace"],
    antonyms: ["Discord", "Conflict", "Clash"],
    examples: [
      {
        english: "They live together in peace and harmony.",
        bangla: "তারা শান্তি ও সম্প্রীতির সাথে একসাথে বাস করে।"
      }
    ],
    wordForms: ["harmonious (adjective)", "harmonize (verb)"],
    relatedWords: ["Balance", "Symmetry"],
    commonPhrases: ["in harmony with", "social harmony"],
    grammarInfo: "Uncountable noun.",
    sourceType: "OFFLINE_DICTIONARY",
    difficulty: "BEGINNER",
    packId: PACK_CORE,
    isPopular: false
  },
  {
    word: "Vibrant",
    banglaMeaning: "প্রাণবন্ত, উজ্জ্বল, জীবন্ত",
    banglaPronunciation: "ভাইব্র্যান্ট",
    ipa: "/ˈvaɪbrənt/",
    partOfSpeech: "Adjective",
    definition: "Full of energy, enthusiasm, and bright color.",
    banglaExplanation: "শক্তি, উদ্দীপনা ও উজ্জ্বলতায় ভরপুর এবং প্রাণচঞ্চল।",
    synonyms: ["Lively", "Energetic", "Vivid", "Dynamic"],
    antonyms: ["Dull", "Lifeless", "Drab"],
    examples: [
      {
        english: "Dhaka has a vibrant cultural heritage.",
        bangla: "ঢাকার একটি প্রাণবন্ত সাংস্কৃতিক ঐতিহ্য রয়েছে।"
      }
    ],
    wordForms: ["vibrancy (noun)", "vibrantly (adverb)"],
    relatedWords: ["Spirited", "Colorful"],
    commonPhrases: ["vibrant community", "vibrant colors"],
    grammarInfo: "Gradable adjective.",
    sourceType: "OFFLINE_DICTIONARY",
    difficulty: "BEGINNER",
    packId: PACK_CORE,
    isPopular: false
  },
  {
    word: "Innovate",
    banglaMeaning: "নতুনত্ব আনা, উদ্ভাবন করা",
    banglaPronunciation: "ইনোভেট",
    ipa: "/ˈɪnəveɪt/",
    partOfSpeech: "Verb",
    definition: "Make changes in something established by introducing new methods or ideas.",
    banglaExplanation: "নতুন ধারণা, পদ্ধতি বা প্রযুক্তি প্রবর্তন করে পরিবর্তন আনা।",
    synonyms: ["Invent", "Modernize", "Pioneer"],
    antonyms: ["Imitate", "Stagnate"],
    examples: [
      {
        english: "Engineers constantly innovate to improve battery life.",
        bangla: "ব্যাটারির স্থায়িত্ব বাড়াতে প্রকৌশলীরা প্রতিনিয়ত নতুন উদ্ভাবন করেন।"
      }
    ],
    wordForms: ["innovates", "innovated", "innovation (noun)", "innovative (adjective)"],
    relatedWords: ["Creativity", "Breakthrough"],
    commonPhrases: ["innovate rapidly", "ability to innovate"],
    grammarInfo: "Intransitive or transitive verb.",
    sourceType: "OFFLINE_DICTIONARY",
    difficulty: "INTERMEDIATE",
    packId: PACK_CORE,
    isPopular: false
  },
  {
    word: "Wisdom",
    banglaMeaning: "প্রজ্ঞা, গভীর জ্ঞান, বিচক্ষণতা",
    banglaPronunciation: "উইজডম",
    ipa: "/ˈwɪzdəm/",
    partOfSpeech: "Noun",
    definition:
      "The quality of having experience, knowledge, and good judgment.",
    banglaExplanation: "অভিজ্ঞতা ও গভীর উপলব্ধি থেকে আসা সঠিক সিদ্ধান্ত নেওয়ার ক্ষমতা।",
    synonyms: ["Insight", "Prudence", "Sagacity"],
    antonyms: ["Folly", "Foolishness"],
    examples: [
      {
        english: "Experience brings quiet wisdom.",
        bangla: "অভিজ্ঞতা নীরব প্রজ্ঞা নিয়ে আসে।"
      }
    ],
    wordForms: ["wise (adjective)", "wisely (adverb)"],
    relatedWords: ["Knowledge", "Judgment"],
    commonPhrases: ["words of wisdom", "conventional wisdom"],
    grammarInfo: "Uncountable noun.",
    sourceType: "OFFLINE_DICTIONARY",
    difficulty: "BEGINNER",
    packId: PACK_CORE,
    isPopular: false
  },
  {
    word: "Endeavor",
    banglaMeaning: "প্রচেষ্টা, উদ্যোগ, সাধনা",
    banglaPronunciation: "এনডেভার",
    ipa: "/ɪnˈdɛvər/",
    partOfSpeech: "Verb / Noun",
    definition: "Try hard to achieve something; an earnest attempt toward a goal.",
    banglaExplanation: "কোনো লক্ষ্য অর্জনের জন্য আন্তরিক ও ধারাবাহিক প্রচেষ্টা।",
    synonyms: ["Attempt", "Strive", "Effort", "Undertaking"],
    antonyms: ["Abandon", "Neglect"],
    examples: [
      {
        english: "We endeavor to make bilingual learning effortless.",
        bangla: "আমরা দ্বিভাষিক শেখাকে সহজ করার চেষ্টা করি।"
      }
    ],
    wordForms: ["endeavors", "endeavored", "endeavoring"],
    relatedWords: ["Pursuit", "Mission"],
    commonPhrases: ["creative endeavor", "endeavor to succeed"],
    grammarInfo: "Formal verb followed by to-infinitive.",
    sourceType: "OFFLINE_DICTIONARY",
    difficulty: "INTERMEDIATE",
    packId: PACK_CORE,
    isPopular: false
  }
];

export const PACK_EXTRA_WORDS: Record<string, DictionaryEntry[]> = {
  [PACK_ACADEMIC]: [
    {
      word: "Pragmatic",
      banglaMeaning: "বাস্তববাদী, ব্যবহারিক",
      banglaPronunciation: "প্র্যাগম্যাটিক",
      ipa: "/præɡˈmætɪk/",
      partOfSpeech: "Adjective",
      definition: "Dealing with things sensibly and realistically in a practical way.",
      banglaExplanation: "তাত্ত্বিক ধারণার বদলে বাস্তব ও কার্যকর সমাধানের ওপর গুরুত্ব দেওয়া।",
      synonyms: ["Practical", "Realistic", "Sensible"],
      antonyms: ["Idealistic", "Impractical"],
      examples: [
        {
          english: "We need a pragmatic plan to finish on time.",
          bangla: "সময়মতো শেষ করতে আমাদের একটি বাস্তবসম্মত পরিকল্পনা প্রয়োজন।"
        }
      ],
      wordForms: ["pragmatism (noun)", "pragmatically (adverb)"],
      relatedWords: ["Rational", "Empirical"],
      commonPhrases: ["pragmatic approach"],
      grammarInfo: "Gradable adjective.",
      sourceType: "OFFLINE_DICTIONARY",
      difficulty: "ADVANCED",
      packId: PACK_ACADEMIC
    },
    {
      word: "Ubiquitous",
      banglaMeaning: "সর্বব্যাপী, সর্বত্র বিরাজমান",
      banglaPronunciation: "ইউবিকুইটাস",
      ipa: "/juːˈbɪkwɪtəs/",
      partOfSpeech: "Adjective",
      definition: "Present, appearing, or found everywhere.",
      banglaExplanation: "একই সময়ে সর্বত্র বিদ্যমান বা সহজেই দেখা যায় এমন।",
      synonyms: ["Omnipresent", "Pervasive", "Universal"],
      antonyms: ["Rare", "Scarce"],
      examples: [
        {
          english: "Smartphones have become ubiquitous in modern life.",
          bangla: "আধুনিক জীবনে স্মার্টফোন সর্বব্যাপী হয়ে উঠেছে।"
        }
      ],
      wordForms: ["ubiquity (noun)"],
      relatedWords: ["Widespread", "Global"],
      commonPhrases: ["ubiquitous technology"],
      grammarInfo: "Formal adjective.",
      sourceType: "OFFLINE_DICTIONARY",
      difficulty: "ADVANCED",
      packId: PACK_ACADEMIC
    },
    {
      word: "Ambiguous",
      banglaMeaning: "দ্ব্যর্থবোধক, অস্পষ্ট",
      banglaPronunciation: "অ্যাম্বিগুয়াস",
      ipa: "/æmˈbɪɡjuəs/",
      partOfSpeech: "Adjective",
      definition: "Open to more than one interpretation; not having one obvious meaning.",
      banglaExplanation: "একাধিক অর্থ বোঝায় এমন বা স্পষ্ট নয় এমন বক্তব্য।",
      synonyms: ["Vague", "Unclear", "Equivocal"],
      antonyms: ["Clear", "Explicit", "Unambiguous"],
      examples: [
        {
          english: "The rule was phrased in an ambiguous way.",
          bangla: "নিয়মটি অস্পষ্টভাবে লেখা হয়েছিল।"
        }
      ],
      wordForms: ["ambiguity (noun)", "ambiguously (adverb)"],
      relatedWords: ["Obscure", "Cryptic"],
      commonPhrases: ["ambiguous answer"],
      grammarInfo: "Gradable adjective.",
      sourceType: "OFFLINE_DICTIONARY",
      difficulty: "ADVANCED",
      packId: PACK_ACADEMIC
    },
    {
      word: "Alleviate",
      banglaMeaning: "উপশম করা, কমানো, লাঘব করা",
      banglaPronunciation: "অ্যালিভিয়েট",
      ipa: "/əˈliːvieɪt/",
      partOfSpeech: "Verb",
      definition: "To make suffering, deficiency, or a problem less severe.",
      banglaExplanation: "যন্ত্রণা, কষ্ট বা সমস্যার তীব্রতা কমিয়ে আনা।",
      synonyms: ["Ease", "Relieve", "Mitigate", "Soothe"],
      antonyms: ["Aggravate", "Worsen"],
      examples: [
        {
          english: "Good healthcare helps alleviate pain.",
          bangla: "ভালো স্বাস্থ্যসেবা কষ্ট লাঘব করতে সাহায্য করে।"
        }
      ],
      wordForms: ["alleviation (noun)", "alleviated (past)"],
      relatedWords: ["Assuage", "Lessen"],
      commonPhrases: ["alleviate poverty"],
      grammarInfo: "Transitive verb.",
      sourceType: "OFFLINE_DICTIONARY",
      difficulty: "ADVANCED",
      packId: PACK_ACADEMIC
    },
    {
      word: "Coherent",
      banglaMeaning: "সুসঙ্গত, যুক্তিপূর্ণ, ধারাবাহিক",
      banglaPronunciation: "কোহিয়ারেন্ট",
      ipa: "/kəʊˈhɪərənt/",
      partOfSpeech: "Adjective",
      definition: "Logical, consistent, and easy to understand as a unified whole.",
      banglaExplanation: "যুক্তি ও ধারাবাহিকতায় সুসংবদ্ধ ও পরিষ্কার।",
      synonyms: ["Logical", "Consistent", "Lucid"],
      antonyms: ["Incoherent", "Disjointed"],
      examples: [
        {
          english: "She presented a coherent argument.",
          bangla: "তিনি একটি সুসঙ্গত যুক্তি উপস্থাপন করেছেন।"
        }
      ],
      wordForms: ["coherence (noun)", "coherently (adverb)"],
      relatedWords: ["Structured", "Unified"],
      commonPhrases: ["coherent essay"],
      grammarInfo: "Gradable adjective.",
      sourceType: "OFFLINE_DICTIONARY",
      difficulty: "INTERMEDIATE",
      packId: PACK_ACADEMIC
    }
  ],
  [PACK_DAILY]: [
    {
      word: "Hospitality",
      banglaMeaning: "আতিথেয়তা, মেহমানদারি",
      banglaPronunciation: "হসপিটালিটি",
      ipa: "/ˌhɒspɪˈtælɪti/",
      partOfSpeech: "Noun",
      definition:
        "The friendly and generous reception and entertainment of guests or strangers.",
      banglaExplanation: "অতিথিদের আন্তরিক ও উদারভাবে আপ্যায়ন করার গুণ।",
      synonyms: ["Warmth", "Welcome", "Generosity"],
      antonyms: ["Hostility", "Coldness"],
      examples: [
        {
          english: "Bangladeshi hospitality is famous worldwide.",
          bangla: "বাংলাদেশের আতিথেয়তা বিশ্বজুড়ে পরিচিত।"
        }
      ],
      wordForms: ["hospitable (adjective)"],
      relatedWords: ["Kindness", "Courtesy"],
      commonPhrases: ["warm hospitality"],
      grammarInfo: "Uncountable noun.",
      sourceType: "OFFLINE_DICTIONARY",
      difficulty: "BEGINNER",
      packId: PACK_DAILY
    },
    {
      word: "Commute",
      banglaMeaning: "যাতায়াত করা (কর্মস্থলে)",
      banglaPronunciation: "কমিউট",
      ipa: "/kəˈmjuːt/",
      partOfSpeech: "Verb / Noun",
      definition:
        "Travel some distance between one's home and place of work on a regular basis.",
      banglaExplanation: "নিয়মিত বাড়ি থেকে কর্মস্থল বা শিক্ষাপ্রতিষ্ঠানে যাতায়াত করা।",
      synonyms: ["Travel", "Journey", "Shuttle"],
      antonyms: ["Stay", "Remain"],
      examples: [
        {
          english: "Many people commute by metro rail.",
          bangla: "অনেক মানুষ মেট্রোরেলে যাতায়াত করে।"
        }
      ],
      wordForms: ["commuter (noun)", "commuting (gerund)"],
      relatedWords: ["Transit", "Transport"],
      commonPhrases: ["daily commute"],
      grammarInfo: "Intransitive verb or countable noun.",
      sourceType: "OFFLINE_DICTIONARY",
      difficulty: "BEGINNER",
      packId: PACK_DAILY
    },
    {
      word: "Appreciate",
      banglaMeaning: "প্রশংসা করা, মূল্যায়ন করা, কৃতজ্ঞ হওয়া",
      banglaPronunciation: "অ্যাপ্রিশিয়েট",
      ipa: "/əˈpriːʃieɪt/",
      partOfSpeech: "Verb",
      definition: "Recognize the full worth of; be grateful for something.",
      banglaExplanation: "কারো কাজের বা সাহায্যের যথাযথ মূল্যায়ন ও প্রশংসা করা।",
      synonyms: ["Value", "Respect", "Acknowledge"],
      antonyms: ["Undervalue", "Depreciate"],
      examples: [
        {
          english: "I truly appreciate your help.",
          bangla: "আমি আপনার সাহায্যের জন্য সত্যিই কৃতজ্ঞ।"
        }
      ],
      wordForms: ["appreciation (noun)", "appreciative (adjective)"],
      relatedWords: ["Gratitude", "Esteem"],
      commonPhrases: ["appreciate effort"],
      grammarInfo: "Transitive verb.",
      sourceType: "OFFLINE_DICTIONARY",
      difficulty: "BEGINNER",
      packId: PACK_DAILY
    },
    {
      word: "Reliable",
      banglaMeaning: "নির্ভরযোগ্য, বিশ্বাসযোগ্য",
      banglaPronunciation: "রিলায়েবল",
      ipa: "/rɪˈlaɪəbl/",
      partOfSpeech: "Adjective",
      definition: "Consistently good in quality or performance; able to be trusted.",
      banglaExplanation: "যার ওপর নিশ্চিন্তে ভরসা বা নির্ভর করা যায়।",
      synonyms: ["Trustworthy", "Dependable", "Consistent"],
      antonyms: ["Unreliable", "Erratic"],
      examples: [
        {
          english: "Offline dictionaries are reliable during travel.",
          bangla: "ভ্রমণের সময় অফলাইন অভিধান অত্যন্ত নির্ভরযোগ্য।"
        }
      ],
      wordForms: ["reliability (noun)", "rely (verb)"],
      relatedWords: ["Authentic", "Steady"],
      commonPhrases: ["reliable source"],
      grammarInfo: "Gradable adjective.",
      sourceType: "OFFLINE_DICTIONARY",
      difficulty: "BEGINNER",
      packId: PACK_DAILY
    },
    {
      word: "Milestone",
      banglaMeaning: "মাইলফলক, গুরুত্বপূর্ণ পর্যায়",
      banglaPronunciation: "মাইলস্টোন",
      ipa: "/ˈmaɪlstəʊn/",
      partOfSpeech: "Noun",
      definition: "A significant stage or event in the development of something.",
      banglaExplanation: "কোনো কাজের বা জীবনের উল্লেখযোগ্য ও গুরুত্বপূর্ণ অর্জন বা পর্যায়।",
      synonyms: ["Landmark", "Breakthrough", "Achievement"],
      antonyms: ["Setback", "Stagnation"],
      examples: [
        {
          english: "Learning 500 words is a great milestone.",
          bangla: "৫০০টি শব্দ শেখা একটি চমৎকার মাইলফলক।"
        }
      ],
      wordForms: ["milestones (plural)"],
      relatedWords: ["Progress", "Goal"],
      commonPhrases: ["major milestone"],
      grammarInfo: "Countable noun.",
      sourceType: "OFFLINE_DICTIONARY",
      difficulty: "INTERMEDIATE",
      packId: PACK_DAILY
    }
  ],
  [PACK_TECH]: [
    {
      word: "Algorithm",
      banglaMeaning: "অ্যালগরিদম, ধাপে ধাপে সমাধান পদ্ধতি",
      banglaPronunciation: "অ্যালগরিদম",
      ipa: "/ˈælɡərɪðəm/",
      partOfSpeech: "Noun",
      definition:
        "A process or set of rules to be followed in calculations or problem-solving operations.",
      banglaExplanation: "কোনো সমস্যা সমাধানের জন্য সুনির্দিষ্ট ও ক্রমিক নির্দেশনার সেট।",
      synonyms: ["Procedure", "Formula", "Method"],
      antonyms: ["Randomness", "Guesswork"],
      examples: [
        {
          english: "Spaced repetition uses a memory algorithm.",
          bangla: "স্পেসড রিপিটিশন একটি স্মৃতি অ্যালগরিদম ব্যবহার করে।"
        }
      ],
      wordForms: ["algorithms (plural)", "algorithmic (adjective)"],
      relatedWords: ["Computation", "Logic"],
      commonPhrases: ["search algorithm"],
      grammarInfo: "Countable noun.",
      sourceType: "OFFLINE_DICTIONARY",
      difficulty: "INTERMEDIATE",
      packId: PACK_TECH
    },
    {
      word: "Synchronize",
      banglaMeaning: "সমন্বয় করা, একসাথে হালনাগাদ রাখা",
      banglaPronunciation: "সিনক্রোনাইজ",
      ipa: "/ˈsɪŋkrənaɪz/",
      partOfSpeech: "Verb",
      definition:
        "Cause to occur or operate at the exact same time or rate; keep data identical across devices.",
      banglaExplanation: "একাধিক ডিভাইস বা ব্যবস্থার মধ্যে তথ্য বা সময়কে অভিন্ন রাখা।",
      synonyms: ["Sync", "Coordinate", "Align"],
      antonyms: ["Desynchronize", "Separate"],
      examples: [
        {
          english: "Your vocabulary synchronizes across Android and Web.",
          bangla: "আপনার শব্দভাণ্ডার অ্যান্ড্রয়েড ও ওয়েবে সমন্বিত থাকে।"
        }
      ],
      wordForms: ["synchronization (noun)", "synchronized (past)"],
      relatedWords: ["Cloud", "Update"],
      commonPhrases: ["synchronize data"],
      grammarInfo: "Transitive or intransitive verb.",
      sourceType: "OFFLINE_DICTIONARY",
      difficulty: "INTERMEDIATE",
      packId: PACK_TECH
    },
    {
      word: "Latency",
      banglaMeaning: "বিলম্বকাল, প্রতিক্রিয়া সময়",
      banglaPronunciation: "লেটেন্সি",
      ipa: "/ˈleɪtənsi/",
      partOfSpeech: "Noun",
      definition:
        "The delay before a transfer of data begins following an instruction.",
      banglaExplanation: "নির্দেশ দেওয়ার পর সাড়া পেতে যে সময় লাগে বা বিলম্ব ঘটে।",
      synonyms: ["Delay", "Lag", "Response time"],
      antonyms: ["Immediacy", "Instantaneousness"],
      examples: [
        {
          english: "Low latency makes search feel instant.",
          bangla: "কম বিলম্বকাল অনুসন্ধানকে তাৎক্ষণিক অনুভূত করায়।"
        }
      ],
      wordForms: ["latent (adjective)"],
      relatedWords: ["Bandwidth", "Throughput"],
      commonPhrases: ["low latency"],
      grammarInfo: "Usually uncountable noun.",
      sourceType: "OFFLINE_DICTIONARY",
      difficulty: "ADVANCED",
      packId: PACK_TECH
    },
    {
      word: "Encryption",
      banglaMeaning: "এনক্রিপশন, তথ্য-গুপ্তকরণ",
      banglaPronunciation: "এনক্রিপশন",
      ipa: "/ɪnˈkrɪpʃən/",
      partOfSpeech: "Noun",
      definition:
        "The process of converting information or data into a code to prevent unauthorized access.",
      banglaExplanation: "অননুমোদিত প্রবেশ ঠেকাতে তথ্যকে গোপন সংকেতে রূপান্তর করার প্রক্রিয়া।",
      synonyms: ["Ciphering", "Encoding", "Securing"],
      antonyms: ["Decryption", "Exposure"],
      examples: [
        {
          english: "Encryption protects user privacy.",
          bangla: "এনক্রিপশন ব্যবহারকারীর গোপনীয়তা রক্ষা করে।"
        }
      ],
      wordForms: ["encrypt (verb)", "encrypted (adjective)"],
      relatedWords: ["Security", "Privacy"],
      commonPhrases: ["end-to-end encryption"],
      grammarInfo: "Uncountable noun.",
      sourceType: "OFFLINE_DICTIONARY",
      difficulty: "ADVANCED",
      packId: PACK_TECH
    },
    {
      word: "Bandwidth",
      banglaMeaning: "ব্যান্ডউইথ, তথ্য পরিবহন ক্ষমতা",
      banglaPronunciation: "ব্যান্ডউইথ",
      ipa: "/ˈbændwɪdθ/",
      partOfSpeech: "Noun",
      definition:
        "The capacity for data transfer of an electronic communications system.",
      banglaExplanation:
        "নির্দিষ্ট সময়ে কোনো নেটওয়ার্ক দিয়ে কতটুকু তথ্য আদান-প্রদান করা যায় তার ক্ষমতা।",
      synonyms: ["Capacity", "Throughput"],
      antonyms: ["Bottleneck"],
      examples: [
        {
          english: "Offline caching saves mobile bandwidth.",
          bangla: "অফলাইন ক্যাশিং মোবাইল ডেটা খরচ কমায়।"
        }
      ],
      wordForms: ["bandwidths (plural)"],
      relatedWords: ["Network", "Connectivity"],
      commonPhrases: ["high bandwidth"],
      grammarInfo: "Usually uncountable noun.",
      sourceType: "OFFLINE_DICTIONARY",
      difficulty: "INTERMEDIATE",
      packId: PACK_TECH
    }
  ]
};
