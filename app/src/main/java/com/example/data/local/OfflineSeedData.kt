package com.example.data.local

import com.example.domain.model.DataSourceType
import com.example.domain.model.DictionaryEntry
import com.example.domain.model.DictionaryExample
import com.example.domain.model.VocabularyDifficulty
import org.json.JSONArray
import org.json.JSONObject

object OfflineSeedData {

    const val PACK_CORE = "pack_core"
    const val PACK_ACADEMIC = "pack_academic"
    const val PACK_DAILY = "pack_daily"
    const val PACK_TECH = "pack_tech"

    val defaultPacks: List<OfflinePackEntity> = listOf(
        OfflinePackEntity(
            id = PACK_CORE,
            title = "Core English–Bangla Essentials",
            description = "Verified foundational English & Bangla words with IPA, pronunciation, examples, and grammar notes.",
            entryCount = 20,
            sizeLabel = "Installed (Built-in)",
            installed = true
        ),
        OfflinePackEntity(
            id = PACK_ACADEMIC,
            title = "Academic & IELTS Mastery Pack",
            description = "High-frequency academic verbs, adjectives, and formal Bangla equivalents for exams.",
            entryCount = 10,
            sizeLabel = "145 KB",
            installed = false
        ),
        OfflinePackEntity(
            id = PACK_DAILY,
            title = "Daily Conversation & Expressions",
            description = "Everyday bilingual phrases, polite expressions, and real-life conversational vocabulary.",
            entryCount = 10,
            sizeLabel = "128 KB",
            installed = false
        ),
        OfflinePackEntity(
            id = PACK_TECH,
            title = "Technology & Career Lexicon",
            description = "Modern software, science, communication, and workplace English–Bangla terms.",
            entryCount = 10,
            sizeLabel = "132 KB",
            installed = false
        )
    )

    fun entriesForPack(packId: String): List<OfflineWordEntity> = when (packId) {
        PACK_CORE -> coreWords
        PACK_ACADEMIC -> academicWords
        PACK_DAILY -> dailyWords
        PACK_TECH -> techWords
        else -> emptyList()
    }

    fun toDomain(entity: OfflineWordEntity, sourceOverride: DataSourceType = DataSourceType.OFFLINE_DICTIONARY): DictionaryEntry {
        return DictionaryEntry(
            word = entity.word,
            banglaMeaning = entity.banglaMeaning,
            banglaPronunciation = entity.banglaPronunciation,
            ipa = entity.ipa,
            audioUrl = entity.audioUrl,
            partOfSpeech = entity.partOfSpeech,
            definition = entity.definition,
            banglaExplanation = entity.banglaExplanation,
            synonyms = parseStringArray(entity.synonymsJson),
            antonyms = parseStringArray(entity.antonymsJson),
            examples = parseExamples(entity.examplesJson),
            wordForms = parseStringArray(entity.wordFormsJson),
            relatedWords = parseStringArray(entity.relatedWordsJson),
            commonPhrases = parseStringArray(entity.commonPhrasesJson),
            grammarInfo = entity.grammarInfo,
            sourceType = sourceOverride,
            difficulty = VocabularyDifficulty.fromRaw(entity.difficulty)
        )
    }

    fun fromDomain(entry: DictionaryEntry, packId: String = "cache", isPopular: Boolean = false): OfflineWordEntity {
        val examplesArray = JSONArray().apply {
            entry.examples.forEach { ex ->
                put(JSONObject().apply {
                    put("en", ex.english)
                    put("bn", ex.bangla)
                })
            }
        }
        return OfflineWordEntity(
            wordLower = entry.word.trim().lowercase(),
            word = entry.word.trim(),
            banglaMeaning = entry.banglaMeaning,
            banglaPronunciation = entry.banglaPronunciation,
            ipa = entry.ipa,
            audioUrl = entry.audioUrl,
            partOfSpeech = entry.partOfSpeech,
            definition = entry.definition,
            banglaExplanation = entry.banglaExplanation,
            synonymsJson = JSONArray(entry.synonyms).toString(),
            antonymsJson = JSONArray(entry.antonyms).toString(),
            examplesJson = examplesArray.toString(),
            wordFormsJson = JSONArray(entry.wordForms).toString(),
            relatedWordsJson = JSONArray(entry.relatedWords).toString(),
            commonPhrasesJson = JSONArray(entry.commonPhrases).toString(),
            grammarInfo = entry.grammarInfo,
            difficulty = entry.difficulty.name,
            packId = packId,
            isPopular = isPopular
        )
    }

    private fun parseStringArray(json: String): List<String> {
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).mapNotNull { arr.optString(it).takeIf(String::isNotBlank) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseExamples(json: String): List<DictionaryExample> {
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                DictionaryExample(
                    english = obj.optString("en"),
                    bangla = obj.optString("bn")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun entry(
        word: String,
        banglaMeaning: String,
        banglaPron: String,
        ipa: String,
        pos: String,
        definition: String,
        banglaExplanation: String,
        synonyms: List<String>,
        antonyms: List<String>,
        examples: List<Pair<String, String>>,
        wordForms: List<String>,
        relatedWords: List<String>,
        commonPhrases: List<String>,
        grammar: String,
        difficulty: VocabularyDifficulty,
        packId: String,
        popular: Boolean = false
    ): OfflineWordEntity {
        val exJson = JSONArray().apply {
            examples.forEach { (en, bn) ->
                put(JSONObject().apply {
                    put("en", en)
                    put("bn", bn)
                })
            }
        }.toString()
        return OfflineWordEntity(
            wordLower = word.lowercase(),
            word = word,
            banglaMeaning = banglaMeaning,
            banglaPronunciation = banglaPron,
            ipa = ipa,
            audioUrl = "",
            partOfSpeech = pos,
            definition = definition,
            banglaExplanation = banglaExplanation,
            synonymsJson = JSONArray(synonyms).toString(),
            antonymsJson = JSONArray(antonyms).toString(),
            examplesJson = exJson,
            wordFormsJson = JSONArray(wordForms).toString(),
            relatedWordsJson = JSONArray(relatedWords).toString(),
            commonPhrasesJson = JSONArray(commonPhrases).toString(),
            grammarInfo = grammar,
            difficulty = difficulty.name,
            packId = packId,
            isPopular = popular
        )
    }

    private val coreWords = listOf(
        entry(
            word = "Epic",
            banglaMeaning = "মহাকাব্য, মহাকাব্যিক, অসাধারণ",
            banglaPron = "এপিক",
            ipa = "/ˈɛpɪk/",
            pos = "Noun / Adjective",
            definition = "A long narrative poem about heroic events or legendary figures; remarkably grand or impressive.",
            banglaExplanation = "বীরত্বপূর্ণ ঘটনা অথবা কিংবদন্তির চরিত্র নিয়ে রচিত দীর্ঘ কাব্য বা বিশাল ও অসাধারণ কোনো ঘটনা।",
            synonyms = listOf("Legendary", "Heroic", "Grand", "Monumental"),
            antonyms = listOf("Ordinary", "Common", "Trivial"),
            examples = listOf(
                "The story was epic." to "গল্পটি ছিল অসাধারণ।",
                "Homer composed an epic about ancient heroes." to "হোমার প্রাচীন বীরদের নিয়ে একটি মহাকাব্য রচনা করেছিলেন।"
            ),
            wordForms = listOf("epics (plural)", "epically (adverb)"),
            relatedWords = listOf("Saga", "Odyssey", "Legend"),
            commonPhrases = listOf("epic journey", "epic proportions", "modern epic"),
            grammar = "Countable noun (an epic) or gradable adjective before nouns.",
            difficulty = VocabularyDifficulty.INTERMEDIATE,
            packId = PACK_CORE,
            popular = true
        ),
        entry(
            word = "Serene",
            banglaMeaning = "শান্ত, প্রশান্ত, নির্মল",
            banglaPron = "সেরিন",
            ipa = "/səˈriːn/",
            pos = "Adjective",
            definition = "Calm, peaceful, and untroubled; tranquil in appearance or mood.",
            banglaExplanation = "গভীরভাবে শান্ত, অচঞ্চল ও নির্মল পরিবেশ বা মানসিক অবস্থা।",
            synonyms = listOf("Calm", "Tranquil", "Peaceful", "Placid"),
            antonyms = listOf("Agitated", "Turbulent", "Chaotic"),
            examples = listOf(
                "The lake looked serene at dawn." to "ভোরবেলা হ্রদটি অত্যন্ত শান্ত দেখাচ্ছিল।",
                "She kept a serene smile during the storm." to "ঝড়ের মধ্যেও সে প্রশান্ত হাসি ধরে রেখেছিল।"
            ),
            wordForms = listOf("serenely (adverb)", "serenity (noun)"),
            relatedWords = listOf("Tranquility", "Composure", "Stillness"),
            commonPhrases = listOf("serene atmosphere", "serene expression"),
            grammar = "Gradable adjective (more serene, most serene).",
            difficulty = VocabularyDifficulty.INTERMEDIATE,
            packId = PACK_CORE,
            popular = true
        ),
        entry(
            word = "Resilient",
            banglaMeaning = "স্থিতিস্থাপক, দৃঢ়চেতা, সহনশীল",
            banglaPron = "রেজিলিয়েন্ট",
            ipa = "/rɪˈzɪljənt/",
            pos = "Adjective",
            definition = "Able to withstand or recover quickly from difficult conditions or setbacks.",
            banglaExplanation = "কঠিন পরিস্থিতি বা আঘাত সামলে দ্রুত ঘুরে দাঁড়াতে সক্ষম।",
            synonyms = listOf("Tough", "Adaptable", "Flexible", "Hardy"),
            antonyms = listOf("Fragile", "Brittle", "Vulnerable"),
            examples = listOf(
                "Communities are remarkably resilient after hardship." to "কষ্টের পর মানুষ অসাধারণভাবে ঘুরে দাঁড়াতে পারে।"
            ),
            wordForms = listOf("resilience (noun)", "resiliently (adverb)"),
            relatedWords = listOf("Perseverance", "Endurance"),
            commonPhrases = listOf("resilient mindset", "economically resilient"),
            grammar = "Adjective commonly paired with 'against' or 'in the face of'.",
            difficulty = VocabularyDifficulty.INTERMEDIATE,
            packId = PACK_CORE,
            popular = true
        ),
        entry(
            word = "Knowledge",
            banglaMeaning = "জ্ঞান, বিদ্যা, অবগতি",
            banglaPron = "নলেজ",
            ipa = "/ˈnɒlɪdʒ/",
            pos = "Noun",
            definition = "Facts, information, and skills acquired through experience or education.",
            banglaExplanation = "অভিজ্ঞতা বা শিক্ষার মাধ্যমে অর্জিত তথ্য, সত্য ও দক্ষতা।",
            synonyms = listOf("Wisdom", "Understanding", "Awareness", "Learning"),
            antonyms = listOf("Ignorance", "Unawareness"),
            examples = listOf(
                "Knowledge empowers every learner." to "জ্ঞান প্রতিটি শিক্ষার্থীকে শক্তিশালী করে।"
            ),
            wordForms = listOf("knowledgeable (adjective)", "know (verb)"),
            relatedWords = listOf("Insight", "Scholarship", "Erudition"),
            commonPhrases = listOf("common knowledge", "pursuit of knowledge", "to the best of my knowledge"),
            grammar = "Uncountable noun (never 'knowledges').",
            difficulty = VocabularyDifficulty.BEGINNER,
            packId = PACK_CORE,
            popular = true
        ),
        entry(
            word = "Wisdom",
            banglaMeaning = "প্রজ্ঞা, বুদ্ধিমত্তা, দূরদর্শিতা",
            banglaPron = "উইজডম",
            ipa = "/ˈwɪzdəm/",
            pos = "Noun",
            definition = "The quality of having experience, knowledge, and good judgment.",
            banglaExplanation = "অভিজ্ঞতা ও গভীর জ্ঞানের আলোকে সঠিক সিদ্ধান্ত নেওয়ার ক্ষমতা বা প্রজ্ঞা।",
            synonyms = listOf("Insight", "Prudence", "Sagacity", "Judgment"),
            antonyms = listOf("Folly", "Foolishness", "Recklessness"),
            examples = listOf(
                "Her advice was full of practical wisdom." to "তাঁর পরামর্শ বাস্তবসম্মত প্রজ্ঞায় পূর্ণ ছিল।"
            ),
            wordForms = listOf("wise (adjective)", "wisely (adverb)"),
            relatedWords = listOf("Philosophy", "Discernment"),
            commonPhrases = listOf("words of wisdom", "conventional wisdom"),
            grammar = "Uncountable abstract noun.",
            difficulty = VocabularyDifficulty.BEGINNER,
            packId = PACK_CORE,
            popular = true
        ),
        entry(
            word = "Eloquent",
            banglaMeaning = "বাগ্মী, প্রাঞ্জল, সুবক্তা",
            banglaPron = "এলোকোয়েন্ট",
            ipa = "/ˈɛləkwənt/",
            pos = "Adjective",
            definition = "Fluent, persuasive, and expressive in speaking or writing.",
            banglaExplanation = "কথা বা লেখায় অত্যন্ত স্পষ্ট, আকর্ষণীয় ও প্রভাবশালীভাবে মনের ভাব প্রকাশে সক্ষম।",
            synonyms = listOf("Articulate", "Fluent", "Expressive", "Persuasive"),
            antonyms = listOf("Inarticulate", "Hesitant", "Halting"),
            examples = listOf(
                "He gave an eloquent speech about education." to "তিনি শিক্ষা বিষয়ে একটি প্রাঞ্জল বক্তৃতা দিলেন।"
            ),
            wordForms = listOf("eloquence (noun)", "eloquently (adverb)"),
            relatedWords = listOf("Rhetoric", "Oratory"),
            commonPhrases = listOf("eloquent speaker", "eloquent silence"),
            grammar = "Gradable adjective.",
            difficulty = VocabularyDifficulty.ADVANCED,
            packId = PACK_CORE,
            popular = true
        ),
        entry(
            word = "Gratitude",
            banglaMeaning = "কৃতজ্ঞতা, ধন্যবাদজ্ঞাপন",
            banglaPron = "গ্র্যাটিচিউড",
            ipa = "/ˈɡrætɪtjuːd/",
            pos = "Noun",
            definition = "The quality of being thankful; readiness to show appreciation and return kindness.",
            banglaExplanation = "কারো উপকার বা অনুগ্রহের প্রতি আন্তরিক কৃতজ্ঞতা ও প্রশংসা প্রকাশ।",
            synonyms = listOf("Thankfulness", "Appreciation", "Recognition"),
            antonyms = listOf("Ingratitude", "Thanklessness"),
            examples = listOf(
                "We expressed our deep gratitude to our teachers." to "আমরা আমাদের শিক্ষকদের প্রতি গভীর কৃতজ্ঞতা প্রকাশ করেছি।"
            ),
            wordForms = listOf("grateful (adjective)", "gratefully (adverb)"),
            relatedWords = listOf("Kindness", "Generosity"),
            commonPhrases = listOf("express gratitude", "debt of gratitude"),
            grammar = "Uncountable noun; often followed by 'for' or 'to'.",
            difficulty = VocabularyDifficulty.BEGINNER,
            packId = PACK_CORE,
            popular = true
        ),
        entry(
            word = "Courage",
            banglaMeaning = "সাহস, বীরত্ব, মনোবল",
            banglaPron = "কারেজ",
            ipa = "/ˈkʌrɪdʒ/",
            pos = "Noun",
            definition = "The ability to do something that frightens one; strength in the face of pain or adversity.",
            banglaExplanation = "ভয়, বিপদ বা বাধা সত্ত্বেও দৃঢ়ভাবে এগিয়ে যাওয়ার মানসিক শক্তি।",
            synonyms = listOf("Bravery", "Valor", "Boldness", "Fortitude"),
            antonyms = listOf("Cowardice", "Fear", "Timidity"),
            examples = listOf(
                "It takes courage to speak the truth." to "সত্য কথা বলতে সাহসের প্রয়োজন হয়।"
            ),
            wordForms = listOf("courageous (adjective)", "courageously (adverb)", "encourage (verb)"),
            relatedWords = listOf("Determination", "Resolve"),
            commonPhrases = listOf("take courage", "pluck up courage", "moral courage"),
            grammar = "Uncountable noun.",
            difficulty = VocabularyDifficulty.BEGINNER,
            packId = PACK_CORE
        ),
        entry(
            word = "Ephemeral",
            banglaMeaning = "ক্ষণস্থায়ী, স্বল্পস্থায়ী",
            banglaPron = "ইফেমেরাল",
            ipa = "/ɪˈfɛmərəl/",
            pos = "Adjective",
            definition = "Lasting for a very short time; transitory.",
            banglaExplanation = "খুব অল্প সময়ের জন্য স্থায়ী হয় এমন; ক্ষণভঙ্গুর।",
            synonyms = listOf("Transitory", "Fleeting", "Brief", "Momentary"),
            antonyms = listOf("Permanent", "Enduring", "Eternal"),
            examples = listOf(
                "Morning dew is an ephemeral beauty." to "ভোরের শিশির একটি ক্ষণস্থায়ী সৌন্দর্য।"
            ),
            wordForms = listOf("ephemerally (adverb)", "ephemerality (noun)"),
            relatedWords = listOf("Transient", "Evanescent"),
            commonPhrases = listOf("ephemeral joy", "ephemeral nature"),
            grammar = "Formal adjective used attributively or predicatively.",
            difficulty = VocabularyDifficulty.ADVANCED,
            packId = PACK_CORE
        ),
        entry(
            word = "Lucid",
            banglaMeaning = "স্বচ্ছ, সুস্পষ্ট, বোধগম্য",
            banglaPron = "লুসিড",
            ipa = "/ˈluːsɪd/",
            pos = "Adjective",
            definition = "Expressed clearly; easy to understand; bright or luminous.",
            banglaExplanation = "অত্যন্ত স্পষ্ট ও সহজে বোঝা যায় এমন।",
            synonyms = listOf("Clear", "Coherent", "Intelligible", "Transparent"),
            antonyms = listOf("Confusing", "Obscure", "Ambiguous"),
            examples = listOf(
                "The author wrote a lucid explanation of the theory." to "লেখক তত্ত্বটির একটি সুস্পষ্ট ব্যাখ্যা লিখেছেন।"
            ),
            wordForms = listOf("lucidity (noun)", "lucidly (adverb)"),
            relatedWords = listOf("Clarity", "Articulate"),
            commonPhrases = listOf("lucid style", "lucid dream", "lucid interval"),
            grammar = "Gradable adjective.",
            difficulty = VocabularyDifficulty.ADVANCED,
            packId = PACK_CORE
        ),
        entry(
            word = "Horizon",
            banglaMeaning = "দিগন্ত, দৃষ্টিসীমা",
            banglaPron = "হোরাইজন",
            ipa = "/həˈraɪzən/",
            pos = "Noun",
            definition = "The line at which the earth's surface and the sky appear to meet; the limit of a person's knowledge or experience.",
            banglaExplanation = "যে রেখায় আকাশ ও পৃথিবী মিলিত হয়েছে বলে মনে হয়; অথবা জ্ঞানের ও অভিজ্ঞতার পরিসীমা।",
            synonyms = listOf("Skyline", "Scope", "Outlook", "Vista"),
            antonyms = listOf("Confinement", "Limitation"),
            examples = listOf(
                "Reading widens your mental horizon." to "পড়াশোনা আপনার মানসিক দিগন্তকে প্রসারিত করে।"
            ),
            wordForms = listOf("horizons (plural)", "horizontal (adjective)"),
            relatedWords = listOf("Perspective", "Future"),
            commonPhrases = listOf("on the horizon", "broaden one's horizons"),
            grammar = "Countable noun.",
            difficulty = VocabularyDifficulty.BEGINNER,
            packId = PACK_CORE
        ),
        entry(
            word = "Harmony",
            banglaMeaning = "সম্প্রীতি, ঐকতান, সামঞ্জস্য",
            banglaPron = "হারমনি",
            ipa = "/ˈhɑːməni/",
            pos = "Noun",
            definition = "Agreement, concord, or a pleasing combination of different elements or musical notes.",
            banglaExplanation = "বিভিন্ন উপাদান বা মানুষের মধ্যে সুন্দর মিল, ঐক্য ও শান্তিপূর্ণ সহাবস্থান।",
            synonyms = listOf("Concord", "Unity", "Balance", "Agreement"),
            antonyms = listOf("Discord", "Conflict", "Disharmony"),
            examples = listOf(
                "People of all backgrounds lived in harmony." to "সকল শ্রেণির মানুষ সম্প্রীতির সাথে বসবাস করত।"
            ),
            wordForms = listOf("harmonious (adjective)", "harmonize (verb)"),
            relatedWords = listOf("Peace", "Symmetry"),
            commonPhrases = listOf("in harmony with", "social harmony"),
            grammar = "Usually uncountable; plural 'harmonies' in music.",
            difficulty = VocabularyDifficulty.BEGINNER,
            packId = PACK_CORE
        ),
        entry(
            word = "Perseverance",
            banglaMeaning = "অধ্যবসায়, দৃঢ় সংকল্প",
            banglaPron = "পারসিভিয়ারেন্স",
            ipa = "/ˌpɜːsɪˈvɪərəns/",
            pos = "Noun",
            definition = "Persistence in doing something despite difficulty or delay in achieving success.",
            banglaExplanation = "বাধা-বিপত্তি সত্ত্বেও লক্ষ্য অর্জনে অবিরাম লেগে থাকার গুণ।",
            synonyms = listOf("Persistence", "Tenacity", "Determination", "Dedication"),
            antonyms = listOf("Laziness", "Apathy", "Quitting"),
            examples = listOf(
                "Success comes through steady perseverance." to "নিরবচ্ছিন্ন অধ্যবসায়ের মাধ্যমেই সাফল্য আসে।"
            ),
            wordForms = listOf("persevere (verb)", "persevering (adjective)"),
            relatedWords = listOf("Grit", "Diligence"),
            commonPhrases = listOf("sheer perseverance", "reward of perseverance"),
            grammar = "Uncountable noun.",
            difficulty = VocabularyDifficulty.INTERMEDIATE,
            packId = PACK_CORE
        ),
        entry(
            word = "Compassion",
            banglaMeaning = "সমবেদনা, করুণা, সহানুভূতি",
            banglaPron = "কম্প্যাশন",
            ipa = "/kəmˈpæʃən/",
            pos = "Noun",
            definition = "Sympathetic pity and concern for the sufferings or misfortunes of others.",
            banglaExplanation = "অন্যের দুঃখ-কষ্ট অনুভব করে সাহায্যের আন্তরিক ইচ্ছা বা সমবেদনা।",
            synonyms = listOf("Empathy", "Sympathy", "Kindness", "Mercy"),
            antonyms = listOf("Cruelty", "Indifference", "Harshness"),
            examples = listOf(
                "Treat every person with kindness and compassion." to "প্রতিটি মানুষের সাথে দয়া ও সমবেদনার আচরণ করুন।"
            ),
            wordForms = listOf("compassionate (adjective)", "compassionately (adverb)"),
            relatedWords = listOf("Altruism", "Humanity"),
            commonPhrases = listOf("act of compassion", "deep compassion"),
            grammar = "Uncountable noun.",
            difficulty = VocabularyDifficulty.INTERMEDIATE,
            packId = PACK_CORE
        ),
        entry(
            word = "Authentic",
            banglaMeaning = "খাঁটি, প্রকৃত, প্রামাণিক",
            banglaPron = "অথেনটিক",
            ipa = "/ɔːˈθɛntɪk/",
            pos = "Adjective",
            definition = "Of undisputed origin and not a copy; genuine and reliable.",
            banglaExplanation = "নকল নয় এমন, আসল ও নির্ভরযোগ্য।",
            synonyms = listOf("Genuine", "Real", "Original", "Verified"),
            antonyms = listOf("Fake", "Counterfeit", "Artificial"),
            examples = listOf(
                "Always verify with authentic dictionary sources." to "সর্বদা নির্ভরযোগ্য ও প্রামাণিক অভিধান উৎস থেকে যাচাই করুন।"
            ),
            wordForms = listOf("authenticity (noun)", "authenticate (verb)", "authentically (adverb)"),
            relatedWords = listOf("Credible", "Legitimate"),
            commonPhrases = listOf("authentic source", "authentic flavor"),
            grammar = "Gradable adjective.",
            difficulty = VocabularyDifficulty.INTERMEDIATE,
            packId = PACK_CORE
        ),
        entry(
            word = "Clarity",
            banglaMeaning = "স্বচ্ছতা, স্পষ্টতা",
            banglaPron = "ক্ল্যারিটি",
            ipa = "/ˈklærɪti/",
            pos = "Noun",
            definition = "The quality of being coherent, intelligible, and free from ambiguity.",
            banglaExplanation = "চিন্তা, ভাষা বা দৃশ্যের সম্পূর্ণ স্পষ্টতা ও স্বচ্ছতা।",
            synonyms = listOf("Clearness", "Lucidity", "Precision", "Transparency"),
            antonyms = listOf("Vagueness", "Confusion", "Ambiguity"),
            examples = listOf(
                "Clarity of thought improves your writing." to "চিন্তার স্পষ্টতা আপনার লেখাকে উন্নত করে।"
            ),
            wordForms = listOf("clear (adjective)", "clarify (verb)"),
            relatedWords = listOf("Coherence", "Simplicity"),
            commonPhrases = listOf("for the sake of clarity", "crystal clarity"),
            grammar = "Uncountable noun.",
            difficulty = VocabularyDifficulty.BEGINNER,
            packId = PACK_CORE
        ),
        entry(
            word = "Integrity",
            banglaMeaning = "সততা, নীতিপরায়ণতা, অখণ্ডতা",
            banglaPron = "ইনটেগ্রিটি",
            ipa = "/ɪnˈtɛɡrɪti/",
            pos = "Noun",
            definition = "The quality of being honest and having strong moral principles; the state of being whole.",
            banglaExplanation = "দৃঢ় নৈতিক আদর্শ ও সততা বজায় রাখার গুণ বা অখণ্ডতা।",
            synonyms = listOf("Honesty", "Probity", "Uprightness", "Unity"),
            antonyms = listOf("Dishonesty", "Corruption", "Deceit"),
            examples = listOf(
                "A leader must act with integrity." to "একজন নেতার সততা ও নীতিপরায়ণতার সাথে কাজ করা উচিত।"
            ),
            wordForms = listOf("integral (adjective)", "integrate (verb)"),
            relatedWords = listOf("Ethics", "Character"),
            commonPhrases = listOf("personal integrity", "data integrity"),
            grammar = "Uncountable noun.",
            difficulty = VocabularyDifficulty.INTERMEDIATE,
            packId = PACK_CORE
        ),
        entry(
            word = "Curiosity",
            banglaMeaning = "কৌতূহল, জানার আগ্রহ",
            banglaPron = "কিউরিয়সিটি",
            ipa = "/ˌkjʊəriˈɒsɪti/",
            pos = "Noun",
            definition = "A strong desire to know or learn something.",
            banglaExplanation = "নতুন কিছু জানার বা শেখার প্রবল আগ্রহ।",
            synonyms = listOf("Inquisitiveness", "Interest", "Wonder"),
            antonyms = listOf("Indifference", "Apathy"),
            examples = listOf(
                "Curiosity drives scientific discovery." to "কৌতূহল বৈজ্ঞানিক আবিষ্কারকে এগিয়ে নিয়ে যায়।"
            ),
            wordForms = listOf("curious (adjective)", "curiously (adverb)"),
            relatedWords = listOf("Exploration", "Inquiry"),
            commonPhrases = listOf("out of curiosity", "spark curiosity"),
            grammar = "Usually uncountable; countable when referring to an unusual object.",
            difficulty = VocabularyDifficulty.BEGINNER,
            packId = PACK_CORE
        ),
        entry(
            word = "Empathy",
            banglaMeaning = "সহমর্মিতা, সমানুভূতি",
            banglaPron = "এম্প্যাথি",
            ipa = "/ˈɛmpəθi/",
            pos = "Noun",
            definition = "The ability to understand and share the feelings of another person.",
            banglaExplanation = "অন্যের অবস্থানে নিজেকে কল্পনা করে তার অনুভূতি বোঝার ক্ষমতা।",
            synonyms = listOf("Compassion", "Understanding", "Sensitivity"),
            antonyms = listOf("Callousness", "Apathy"),
            examples = listOf(
                "Empathy builds trust in every relationship." to "সহমর্মিতা প্রতিটি সম্পর্কে বিশ্বাস গড়ে তোলে।"
            ),
            wordForms = listOf("empathetic (adjective)", "empathize (verb)"),
            relatedWords = listOf("Sympathy", "Rapport"),
            commonPhrases = listOf("show empathy", "lack of empathy"),
            grammar = "Uncountable noun.",
            difficulty = VocabularyDifficulty.INTERMEDIATE,
            packId = PACK_CORE
        ),
        entry(
            word = "Diligent",
            banglaMeaning = "পরিশ্রমী, অধ্যবসায়ী, মনোযোগী",
            banglaPron = "ডিলিজেন্ট",
            ipa = "/ˈdɪlɪdʒənt/",
            pos = "Adjective",
            definition = "Having or showing care and conscientiousness in one's work or duties.",
            banglaExplanation = "নিষ্ঠা ও মনোযোগের সাথে নিয়মিত পরিশ্রম করে এমন।",
            synonyms = listOf("Industrious", "Hardworking", "Assiduous", "Thorough"),
            antonyms = listOf("Lazy", "Negligent", "Careless"),
            examples = listOf(
                "Diligent students master new vocabulary quickly." to "পরিশ্রমী শিক্ষার্থীরা দ্রুত নতুন শব্দভাণ্ডার আয়ত্ত করে।"
            ),
            wordForms = listOf("diligence (noun)", "diligently (adverb)"),
            relatedWords = listOf("Dedicated", "Meticulous"),
            commonPhrases = listOf("diligent effort", "due diligence"),
            grammar = "Gradable adjective.",
            difficulty = VocabularyDifficulty.INTERMEDIATE,
            packId = PACK_CORE
        )
    )

    private val academicWords = listOf(
        entry("Pragmatic", "বাস্তববাদী, ব্যবহারিক", "প্র্যাগম্যাটিক", "/præɡˈmætɪk/", "Adjective",
            "Dealing with things sensibly and realistically in a practical way.",
            "তাত্ত্বিক ধারণার বদলে বাস্তব ও কার্যকর সমাধানের ওপর গুরুত্ব দেওয়া।",
            listOf("Practical", "Realistic", "Sensible"), listOf("Idealistic", "Impractical"),
            listOf("We need a pragmatic plan to finish on time." to "সময়মতো শেষ করতে আমাদের একটি বাস্তবসম্মত পরিকল্পনা প্রয়োজন।"),
            listOf("pragmatism (noun)", "pragmatically (adverb)"), listOf("Rational", "Empirical"),
            listOf("pragmatic approach"), "Gradable adjective.", VocabularyDifficulty.ADVANCED, PACK_ACADEMIC),
        entry("Ubiquitous", "সর্বব্যাপী, সর্বত্র বিরাজমান", "ইউবিকুইটাস", "/juːˈbɪkwɪtəs/", "Adjective",
            "Present, appearing, or found everywhere.", "একই সময়ে সর্বত্র বিদ্যমান বা সহজেই দেখা যায় এমন।",
            listOf("Omnipresent", "Pervasive", "Universal"), listOf("Rare", "Scarce"),
            listOf("Smartphones have become ubiquitous in modern life." to "আধুনিক জীবনে স্মার্টফোন সর্বব্যাপী হয়ে উঠেছে।"),
            listOf("ubiquity (noun)"), listOf("Widespread", "Global"),
            listOf("ubiquitous technology"), "Formal adjective.", VocabularyDifficulty.ADVANCED, PACK_ACADEMIC),
        entry("Ambiguous", "দ্ব্যর্থবোধক, অস্পষ্ট", "অ্যাম্বিগুয়াস", "/æmˈbɪɡjuəs/", "Adjective",
            "Open to more than one interpretation; not having one obvious meaning.",
            "একাধিক অর্থ বোঝায় এমন বা স্পষ্ট নয় এমন বক্তব্য।",
            listOf("Vague", "Unclear", "Equivocal"), listOf("Clear", "Explicit", "Unambiguous"),
            listOf("The rule was phrased in an ambiguous way." to "নিয়মটি অস্পষ্টভাবে লেখা হয়েছিল।"),
            listOf("ambiguity (noun)", "ambiguously (adverb)"), listOf("Obscure", "Cryptic"),
            listOf("ambiguous answer"), "Gradable adjective.", VocabularyDifficulty.ADVANCED, PACK_ACADEMIC),
        entry("Alleviate", "উপশম করা, কমানো, লাঘব করা", "অ্যালিভিয়েট", "/əˈliːvieɪt/", "Verb",
            "To make suffering, deficiency, or a problem less severe.",
            "যন্ত্রণা, কষ্ট বা সমস্যার তীব্রতা কমিয়ে আনা।",
            listOf("Ease", "Relieve", "Mitigate", "Soothe"), listOf("Aggravate", "Worsen"),
            listOf("Good healthcare helps alleviate pain." to "ভালো স্বাস্থ্যসেবা কষ্ট লাঘব করতে সাহায্য করে।"),
            listOf("alleviation (noun)", "alleviated (past)"), listOf("Assuage", "Lessen"),
            listOf("alleviate poverty"), "Transitive verb.", VocabularyDifficulty.ADVANCED, PACK_ACADEMIC),
        entry("Coherent", "সুসঙ্গত, যুক্তিপূর্ণ, ধারাবাহিক", "কোহিয়ারেন্ট", "/kəʊˈhɪərənt/", "Adjective",
            "Logical, consistent, and easy to understand as a unified whole.",
            "যুক্তি ও ধারাবাহিকতায় সুসংবদ্ধ ও পরিষ্কার।",
            listOf("Logical", "Consistent", "Lucid"), listOf("Incoherent", "Disjointed"),
            listOf("She presented a coherent argument." to "তিনি একটি সুসঙ্গত যুক্তি উপস্থাপন করেছেন।"),
            listOf("coherence (noun)", "coherently (adverb)"), listOf("Structured", "Unified"),
            listOf("coherent essay"), "Gradable adjective.", VocabularyDifficulty.INTERMEDIATE, PACK_ACADEMIC),
        entry("Articulate", "স্পষ্টভাবে প্রকাশ করা, সুস্পষ্টভাষী", "আর্টিকুলেট", "/ɑːˈtɪkjʊlət/", "Adjective / Verb",
            "Having or showing the ability to speak fluently and coherently; express an idea clearly.",
            "চিন্তা ও বক্তব্য স্পষ্ট, গুছানো ও সাবলীলভাবে প্রকাশ করতে পারা।",
            listOf("Eloquent", "Fluent", "Expressive"), listOf("Inarticulate", "Mumbled"),
            listOf("She is very articulate during debates." to "বিতর্কের সময় তিনি খুব স্পষ্টভাবে কথা বলেন।"),
            listOf("articulation (noun)", "articulately (adverb)"), listOf("Communicate", "Clarity"),
            listOf("articulate speaker"), "Verb when pronounced /-leɪt/, adjective when /-lət/.", VocabularyDifficulty.INTERMEDIATE, PACK_ACADEMIC),
        entry("Resonance", "প্রতিধ্বনি, গভীর প্রভাব বা অনুকম্পন", "রেজোন্যান্স", "/ˈrɛzənəns/", "Noun",
            "The quality in a sound of being deep and reverberating; the power to evoke enduring images or feelings.",
            "শব্দের প্রতিধ্বনি অথবা কোনো ভাবনা বা অভিজ্ঞতার গভীর ও দীর্ঘস্থায়ী প্রভাব।",
            listOf("Reverberation", "Echo", "Significance"), listOf("Dullness", "Silence"),
            listOf("Her poetry carries deep cultural resonance." to "তাঁর কবিতায় গভীর সাংস্কৃতিক অনুরণন রয়েছে।"),
            listOf("resonate (verb)", "resonant (adjective)"), listOf("Acoustics", "Harmony"),
            listOf("emotional resonance"), "Usually uncountable noun.", VocabularyDifficulty.ADVANCED, PACK_ACADEMIC),
        entry("Discrepancy", "অসঙ্গতি, পার্থক্য, গরমিল", "ডিস্ক্রিপ্যান্সি", "/dɪˈskrɛpənsi/", "Noun",
            "An illogical or surprising lack of compatibility or similarity between two or more facts.",
            "দুটি তথ্য, হিসাব বা বিবরণের মধ্যে অনাকাঙ্ক্ষিত পার্থক্য বা গরমিল।",
            listOf("Inconsistency", "Difference", "Mismatch"), listOf("Agreement", "Consistency"),
            listOf("The auditor found a discrepancy in the report." to "নিরীক্ষক প্রতিবেদনে একটি গরমিল খুঁজে পেয়েছেন।"),
            listOf("discrepancies (plural)"), listOf("Variance", "Contrast"),
            listOf("minor discrepancy"), "Countable noun.", VocabularyDifficulty.ADVANCED, PACK_ACADEMIC),
        entry("Empirical", "অভিজ্ঞতালব্ধ, পর্যবেক্ষণভিত্তিক", "এম্পিরিক্যাল", "/ɪmˈpɪrɪkəl/", "Adjective",
            "Based on, concerned with, or verifiable by observation or experience rather than theory alone.",
            "শুধু তত্ত্বের ওপর নয়, বাস্তব পর্যবেক্ষণ ও পরীক্ষার ওপর ভিত্তি করে প্রতিষ্ঠিত।",
            listOf("Observed", "Experimental", "Practical"), listOf("Theoretical", "Hypothetical"),
            listOf("Science relies on empirical evidence." to "বিজ্ঞান পর্যবেক্ষণভিত্তিক প্রমাণের ওপর নির্ভর করে।"),
            listOf("empirically (adverb)", "empiricism (noun)"), listOf("Research", "Evidence"),
            listOf("empirical study"), "Formal adjective.", VocabularyDifficulty.ADVANCED, PACK_ACADEMIC),
        entry("Substantial", "উল্লেখযোগ্য, যথেষ্ট, টেকসই", "সাবস্ট্যানশিয়াল", "/səbˈstænʃəl/", "Adjective",
            "Of considerable importance, size, or worth; strongly built.",
            "পরিমাণ, গুরুত্ব বা স্থায়িত্বের দিক থেকে উল্লেখযোগ্য ও বড়।",
            listOf("Significant", "Considerable", "Sizable"), listOf("Negligible", "Minor"),
            listOf("They made substantial progress this term." to "এই সেমিস্টারে তারা উল্লেখযোগ্য অগ্রগতি করেছে।"),
            listOf("substantially (adverb)", "substance (noun)"), listOf("Major", "Solid"),
            listOf("substantial growth"), "Gradable adjective.", VocabularyDifficulty.INTERMEDIATE, PACK_ACADEMIC)
    )

    private val dailyWords = listOf(
        entry("Hospitality", "আতিথেয়তা, মেহমানদারি", "হসপিটালিটি", "/ˌhɒspɪˈtælɪti/", "Noun",
            "The friendly and generous reception and entertainment of guests or strangers.",
            "অতিথিদের আন্তরিক ও উদারভাবে আপ্যায়ন করার গুণ।",
            listOf("Warmth", "Welcome", "Generosity"), listOf("Hostility", "Coldness"),
            listOf("Bangladeshi hospitality is famous worldwide." to "বাংলাদেশের আতিথেয়তা বিশ্বজুড়ে পরিচিত।"),
            listOf("hospitable (adjective)"), listOf("Kindness", "Courtesy"),
            listOf("warm hospitality"), "Uncountable noun.", VocabularyDifficulty.BEGINNER, PACK_DAILY),
        entry("Commute", "যাতায়াত করা (কর্মস্থলে)", "কমিউট", "/kəˈmjuːt/", "Verb / Noun",
            "Travel some distance between one's home and place of work on a regular basis.",
            "নিয়মিত বাড়ি থেকে কর্মস্থল বা শিক্ষাপ্রতিষ্ঠানে যাতায়াত করা।",
            listOf("Travel", "Journey", "Shuttle"), listOf("Stay", "Remain"),
            listOf("Many people commute by metro rail." to "অনেক মানুষ মেট্রোরেলে যাতায়াত করে।"),
            listOf("commuter (noun)", "commuting (gerund)"), listOf("Transit", "Transport"),
            listOf("daily commute"), "Intransitive verb or countable noun.", VocabularyDifficulty.BEGINNER, PACK_DAILY),
        entry("Appreciate", "প্রশংসা করা, মূল্যায়ন করা, কৃতজ্ঞ হওয়া", "অ্যাপ্রিশিয়েট", "/əˈpriːʃieɪt/", "Verb",
            "Recognize the full worth of; be grateful for something.",
            "কারো কাজের বা সাহায্যের যথাযথ মূল্যায়ন ও প্রশংসা করা।",
            listOf("Value", "Respect", "Acknowledge"), listOf("Undervalue", "Depreciate"),
            listOf("I truly appreciate your help." to "আমি আপনার সাহায্যের জন্য সত্যিই কৃতজ্ঞ।"),
            listOf("appreciation (noun)", "appreciative (adjective)"), listOf("Gratitude", "Esteem"),
            listOf("appreciate effort"), "Transitive verb.", VocabularyDifficulty.BEGINNER, PACK_DAILY),
        entry("Reliable", "নির্ভরযোগ্য, বিশ্বাসযোগ্য", "রিলায়েবল", "/rɪˈlaɪəbl/", "Adjective",
            "Consistently good in quality or performance; able to be trusted.",
            "যার ওপর নিশ্চিন্তে ভরসা বা নির্ভর করা যায়।",
            listOf("Trustworthy", "Dependable", "Consistent"), listOf("Unreliable", "Erratic"),
            listOf("Offline dictionaries are reliable during travel." to "ভ্রমণের সময় অফলাইন অভিধান অত্যন্ত নির্ভরযোগ্য।"),
            listOf("reliability (noun)", "rely (verb)"), listOf("Authentic", "Steady"),
            listOf("reliable source"), "Gradable adjective.", VocabularyDifficulty.BEGINNER, PACK_DAILY),
        entry("Milestone", "মাইলফলক, গুরুত্বপূর্ণ পর্যায়", "মাইলস্টোন", "/ˈmaɪlstəʊn/", "Noun",
            "A significant stage or event in the development of something.",
            "কোনো কাজের বা জীবনের উল্লেখযোগ্য ও গুরুত্বপূর্ণ অর্জন বা পর্যায়।",
            listOf("Landmark", "Breakthrough", "Achievement"), listOf("Setback", "Stagnation"),
            listOf("Learning 500 words is a great milestone." to "৫০০টি শব্দ শেখা একটি চমৎকার মাইলফলক।"),
            listOf("milestones (plural)"), listOf("Progress", "Goal"),
            listOf("major milestone"), "Countable noun.", VocabularyDifficulty.INTERMEDIATE, PACK_DAILY),
        entry("Courteous", "ভদ্র, বিনয়ী, সৌজন্যশীল", "কার্টিয়াস", "/ˈkɜːtiəs/", "Adjective",
            "Polite, respectful, and considerate in manner toward others.",
            "কথাবার্তা ও আচরণে অত্যন্ত ভদ্র, বিনয়ী ও শ্রদ্ধাশীল।",
            listOf("Polite", "Respectful", "Gracious"), listOf("Rude", "Impolite"),
            listOf("The staff were courteous and helpful." to "কর্মীরা ছিলেন অত্যন্ত ভদ্র ও সহায়ক।"),
            listOf("courtesy (noun)", "courteously (adverb)"), listOf("Etiquette", "Kindness"),
            listOf("courteous reply"), "Gradable adjective.", VocabularyDifficulty.BEGINNER, PACK_DAILY),
        entry("Errand", "ছোটখাটো কাজ বা ফরমায়েশ", "এর‍্যান্ড", "/ˈɛrənd/", "Noun",
            "A short journey undertaken in order to deliver or collect something, especially on someone else's behalf.",
            "দৈনন্দিন প্রয়োজনে বাইরে গিয়ে ছোট কোনো কাজ বা ফরমায়েশ সম্পন্ন করা।",
            listOf("Task", "Chore", "Assignment"), listOf("Idleness", "Rest"),
            listOf("I have to run a quick errand before lunch." to "দুপুরের খাবারের আগে আমাকে একটি ছোট কাজ সেরে আসতে হবে।"),
            listOf("errands (plural)"), listOf("Routine", "Task"),
            listOf("run an errand"), "Countable noun.", VocabularyDifficulty.INTERMEDIATE, PACK_DAILY),
        entry("Itinerary", "ভ্রমণসূচি, যাত্রাপথের বিবরণ", "আইটিনারারি", "/aɪˈtɪnərəri/", "Noun",
            "A planned route or journey, including times, places, and activities.",
            "ভ্রমণের স্থান, সময় ও কর্মসূচির বিস্তারিত তালিকা বা পরিকল্পনা।",
            listOf("Schedule", "Route", "Program"), listOf("Improvisation", "Aimlessness"),
            listOf("Check our travel itinerary before boarding." to "বিমানে ওঠার আগে আমাদের ভ্রমণসূচি দেখে নিন।"),
            listOf("itineraries (plural)"), listOf("Journey", "Agenda"),
            listOf("detailed itinerary"), "Countable noun.", VocabularyDifficulty.INTERMEDIATE, PACK_DAILY),
        entry("Nourish", "পুষ্টি জোগানো, লালন-পালন করা", "নারিশ", "/ˈnʌrɪʃ/", "Verb",
            "Provide with the food or other substances necessary for growth, health, and good condition.",
            "স্বাস্থ্য ও বৃদ্ধির জন্য প্রয়োজনীয় পুষ্টি দেওয়া বা সযত্নে লালন করা।",
            listOf("Feed", "Nurture", "Sustain"), listOf("Starve", "Neglect"),
            listOf("Fresh fruits nourish the body naturally." to "তাজা ফলমূল প্রাকৃতিকভাবে শরীরকে পুষ্টি জোগায়।"),
            listOf("nourishment (noun)", "nourishing (adjective)"), listOf("Health", "Care"),
            listOf("nourish mind and body"), "Transitive verb.", VocabularyDifficulty.INTERMEDIATE, PACK_DAILY),
        entry("Punctual", "সময়নিষ্ঠ, সময়ানুবর্তী", "পাংচুয়াল", "/ˈpʌŋktʃuəl/", "Adjective",
            "Happening or doing something at the agreed or proper time.",
            "সঠিক সময়ে উপস্থিত হওয়া বা নির্ধারিত সময়ে কাজ সম্পন্ন করার অভ্যাস।",
            listOf("Prompt", "On time", "Timely"), listOf("Late", "Tardy"),
            listOf("Being punctual shows respect for others." to "সময়নিষ্ঠ হওয়া অন্যদের প্রতি সম্মান প্রদর্শন করে।"),
            listOf("punctuality (noun)", "punctually (adverb)"), listOf("Discipline", "Schedule"),
            listOf("always punctual"), "Gradable adjective.", VocabularyDifficulty.BEGINNER, PACK_DAILY)
    )

    private val techWords = listOf(
        entry("Algorithm", "অ্যালগরিদম, ধাপে ধাপে সমাধান পদ্ধতি", "অ্যালগরিদম", "/ˈælɡərɪðəm/", "Noun",
            "A process or set of rules to be followed in calculations or problem-solving operations.",
            "কোনো সমস্যা সমাধানের জন্য সুনির্দিষ্ট ও ক্রমিক নির্দেশনার সেট।",
            listOf("Procedure", "Formula", "Method"), listOf("Randomness", "Guesswork"),
            listOf("Spaced repetition uses a memory algorithm." to "স্পেসড রিপিটিশন একটি স্মৃতি অ্যালগরিদম ব্যবহার করে।"),
            listOf("algorithms (plural)", "algorithmic (adjective)"), listOf("Computation", "Logic"),
            listOf("search algorithm"), "Countable noun.", VocabularyDifficulty.INTERMEDIATE, PACK_TECH),
        entry("Synchronize", "সমন্বয় করা, একসাথে হালনাগাদ রাখা", "সিনক্রোনাইজ", "/ˈsɪŋkrənaɪz/", "Verb",
            "Cause to occur or operate at the exact same time or rate; coordinate timelines or records.",
            "একই সময়ে পরিচালনা করা বা তথ্য ও সময়কে সামঞ্জস্যপূর্ণ রাখা।",
            listOf("Coordinate", "Align", "Harmonize"), listOf("Desynchronize", "Separate"),
            listOf("Offline backups help synchronize your study notes." to "অফলাইন ব্যাকআপ আপনার পড়ার নোটগুলো সমন্বিত রাখতে সাহায্য করে।"),
            listOf("synchronization (noun)", "synchronized (past)"), listOf("Schedule", "Update"),
            listOf("synchronize clocks"), "Transitive or intransitive verb.", VocabularyDifficulty.INTERMEDIATE, PACK_TECH),
        entry("Latency", "বিলম্বকাল, প্রতিক্রিয়া সময়", "লেটেন্সি", "/ˈleɪtənsi/", "Noun",
            "The delay before a transfer of data begins following an instruction.",
            "নির্দেশ দেওয়ার পর সাড়া পেতে যে সময় লাগে বা বিলম্ব ঘটে।",
            listOf("Delay", "Lag", "Response time"), listOf("Immediacy", "Instantaneousness"),
            listOf("Low latency makes search feel instant." to "কম বিলম্বকাল অনুসন্ধানকে তাৎক্ষণিক অনুভূত করায়।"),
            listOf("latent (adjective)"), listOf("Bandwidth", "Throughput"),
            listOf("low latency"), "Usually uncountable noun.", VocabularyDifficulty.ADVANCED, PACK_TECH),
        entry("Encryption", "এনক্রিপশন, তথ্য-গুপ্তকরণ", "এনক্রিপশন", "/ɪnˈkrɪpʃən/", "Noun",
            "The process of converting information or data into a code to prevent unauthorized access.",
            "অননুমোদিত প্রবেশ ঠেকাতে তথ্যকে গোপন সংকেতে রূপান্তর করার প্রক্রিয়া।",
            listOf("Ciphering", "Encoding", "Securing"), listOf("Decryption", "Exposure"),
            listOf("Encryption protects user privacy." to "এনক্রিপশন ব্যবহারকারীর গোপনীয়তা রক্ষা করে।"),
            listOf("encrypt (verb)", "encrypted (adjective)"), listOf("Security", "Privacy"),
            listOf("end-to-end encryption"), "Uncountable noun.", VocabularyDifficulty.ADVANCED, PACK_TECH),
        entry("Bandwidth", "ব্যান্ডউইথ, তথ্য পরিবহন ক্ষমতা", "ব্যান্ডউইথ", "/ˈbændwɪdθ/", "Noun",
            "The capacity for data transfer of an electronic communications system.",
            "নির্দিষ্ট সময়ে কোনো নেটওয়ার্ক দিয়ে কতটুকু তথ্য আদান-প্রদান করা যায় তার ক্ষমতা।",
            listOf("Capacity", "Throughput"), listOf("Bottleneck"),
            listOf("Offline caching saves mobile bandwidth." to "অফলাইন ক্যাশিং মোবাইল ডেটা খরচ কমায়।"),
            listOf("bandwidths (plural)"), listOf("Network", "Connectivity"),
            listOf("high bandwidth"), "Usually uncountable noun.", VocabularyDifficulty.INTERMEDIATE, PACK_TECH),
        entry("Database", "ডেটাবেস, তথ্যভাণ্ডার", "ডেটাবেস", "/ˈdeɪtəbeɪs/", "Noun",
            "A structured set of data held in a device or server, especially one accessible in various ways.",
            "সহজে সংরক্ষণ, অনুসন্ধান ও হালনাগাদের জন্য সুবিন্যস্ত তথ্যভাণ্ডার।",
            listOf("Repository", "Archive", "Datastore"), listOf("Disarray"),
            listOf("The local database opens words instantaneously." to "স্থানীয় ডেটাবেস তাৎক্ষণিকভাবে শব্দ প্রদর্শন করে।"),
            listOf("databases (plural)"), listOf("Storage", "Query"),
            listOf("relational database"), "Countable noun.", VocabularyDifficulty.BEGINNER, PACK_TECH),
        entry("Interface", "ইন্টারফেস, সংযোগ মাধ্যম", "ইন্টারফেস", "/ˈɪntəfeɪs/", "Noun / Verb",
            "A point where two systems or subjects meet and interact; the visual layout an app presents to users.",
            "ব্যবহারকারী ও যন্ত্র বা দুটি ব্যবস্থার মধ্যে যোগাযোগের মাধ্যম বা দৃশ্যমান রূপ।",
            listOf("Surface", "Bridge", "Console"), listOf("Barrier", "Separation"),
            listOf("A clean interface makes studying effortless." to "পরিচ্ছন্ন ইন্টারফেস পড়াশোনাকে সহজ করে তোলে।"),
            listOf("interfaces (plural)", "interfacing (gerund)"), listOf("Design", "Usability"),
            listOf("user interface"), "Countable noun or verb.", VocabularyDifficulty.INTERMEDIATE, PACK_TECH),
        entry("Compile", "কম্পাইল করা, একত্রিত করে রূপান্তর করা", "কম্পাইল", "/kəmˈpaɪl/", "Verb",
            "Produce a list, book, or executable program by assembling information or source code.",
            "বিভিন্ন তথ্য বা কোড একত্রিত করে ব্যবহারযোগ্য রূপ বা গ্রন্থ তৈরি করা।",
            listOf("Assemble", "Build", "Collect"), listOf("Scatter", "Disperse"),
            listOf("Lexicographers compile verified entries over years." to "অভিধানপ্রণেতারা বছরের পর বছর ধরে প্রামাণিক শব্দ সংকলন করেন।"),
            listOf("compiler (noun)", "compilation (noun)"), listOf("Code", "Anthology"),
            listOf("compile a dictionary"), "Transitive verb.", VocabularyDifficulty.INTERMEDIATE, PACK_TECH),
        entry("Prototype", "প্রোটোটাইপ, প্রাথমিক নমুনা", "প্রোটোটাইপ", "/ˈprəʊtətaɪp/", "Noun",
            "A first, typical, or preliminary model of something from which other forms are developed.",
            "চূড়ান্ত পণ্য তৈরির আগে পরীক্ষামূলকভাবে নির্মিত প্রথম নমুনা বা মডেল।",
            listOf("Model", "Mockup", "Template"), listOf("Final product"),
            listOf("Engineers tested the prototype before release." to "প্রকৌশলীরা প্রকাশের আগে প্রাথমিক নমুনা পরীক্ষা করেছেন।"),
            listOf("prototypes (plural)", "prototyping (gerund)"), listOf("Design", "Iteration"),
            listOf("working prototype"), "Countable noun.", VocabularyDifficulty.INTERMEDIATE, PACK_TECH),
        entry("Resilience", "স্থিতিস্থাপকতা, ত্রুটি সহনশীলতা", "রেজিলিয়েন্স", "/rɪˈzɪliəns/", "Noun",
            "The capacity to withstand or recover quickly from failures, stress, or network outages.",
            "নেটওয়ার্ক বিচ্ছিন্নতা বা চাপের পর দ্রুত স্বাভাবিক অবস্থায় ফিরে আসার সক্ষমতা।",
            listOf("Robustness", "Durability", "Strength"), listOf("Fragility", "Weakness"),
            listOf("Offline-first apps provide high resilience." to "অফলাইন-প্রথম অ্যাপগুলো চমৎকার স্থিতিস্থাপকতা প্রদান করে।"),
            listOf("resilient (adjective)"), listOf("Reliability", "Uptime"),
            listOf("system resilience"), "Uncountable noun.", VocabularyDifficulty.ADVANCED, PACK_TECH)
    )
}
