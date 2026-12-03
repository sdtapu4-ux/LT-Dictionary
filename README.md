# LT Dictionary

**Words. Meaning. Knowledge.**  
**Developer:** LT Tapu Sutradhar

LT Dictionary is an AI-powered, bilingual **English ↔ Bangla** dictionary and learning platform built across **Native Android (Jetpack Compose)** and a **Responsive React PWA**, unified by a shared **Firebase Firestore**, **Google Sign-In**, and **Gemini AI** backend.

---

## Core Features

### Native Android Application (`/app`)
- **Liquid Glass Design System:** 4 themes (`Dark Liquid Glass`, `Light Liquid Glass`, `AMOLED Black`, `System Default`) plus Reduced Motion accessibility mode and bundled fonts (`Outfit`, `Plus Jakarta Sans`, `JetBrains Mono`, `Noto Sans Bengali`).
- **Bidirectional Search Engine:** Offline-first Room SQLite packs + live autocomplete + verified online Free Dictionary API & MyMemory bilingual translation + shared Firestore `dictionaryCache` + clearly badged **Gemini AI Explanations** (`Firebase.ai`).
- **Voice Pronunciation & Input:** US English, UK English, and Bangla (`bn-BD`) Text-to-Speech, speed multipliers (`0.75x`, `1.0x`, `1.25x`), online phonetic audio playback, and Android speech-to-text search.
- **OCR Word Scanner:** CameraX live scanner + zero-permission Android Photo Picker (`PickVisualMedia`) with ML Kit Latin text recognition and Gemini Vision bilingual extraction.
- **Vocabulary & Spaced Repetition (SM-2):** Collections, flashcards, `Again / Hard / Good / Easy` intervals, synced in real time across devices.
- **8 Quiz Modes:** English → Bangla, Bangla → English, Multiple Choice, Synonyms, Antonyms, Fill in the Blanks, Correct Word Selection, and Vocabulary Revision.
- **Offline Dataset Pack Manager:** Core pack built-in plus downloadable Academic/IELTS, Daily Conversation, and Technology packs.

### Responsive Website (`/website`)
- **12 Full Pages:** Home, Dictionary, Word Details, AI Translator, Vocabulary (SM-2), Saved Words, Search History, English Learning (with IndexedDB Offline Pack Manager), Daily Quiz, User Profile, Settings, and About LT Dictionary.
- **Responsive Navigation:** Desktop sidebar + mobile bottom navigation bar + keyboard `/` shortcut to focus search.
- **PWA Offline Support:** IndexedDB dictionary & bookmark storage plus Service Worker app-shell caching (`website/public/sw.js`).

### Cloud Backend (`/functions` & Firestore)
- **Zero-Trust Firestore Rules (`firestore.rules`):** Per-user document isolation for `users`, `bookmarks`, `searchHistory`, `vocabulary`, `quizResults`, and `learningProgress`, plus shared `dictionaryCache`.
- **Authenticated Gemini Cloud Functions (`functions/src/index.ts`):** `explainWordWithAi` and `translateWithAi` validate Firebase Auth ID tokens, enforce per-user rate limits, and isolate `GEMINI_API_KEY` strictly on the server.

---

## Project Structure

```text
├── app/                     # Native Android Kotlin + Jetpack Compose application
├── website/                 # React + TypeScript + Vite + Tailwind CSS PWA
├── functions/               # Firebase Cloud Functions v2 (server-side Gemini AI)
├── shared/schemas/          # Shared JSON schemas across Android, Web, and Functions
├── .github/workflows/       # CI workflows (Android APK, Website build, Tests)
├── firebase-blueprint.json  # Firestore schema & index blueprint
├── firestore.rules          # Zero-trust Firestore security rules
├── firestore.indexes.json   # Composite Firestore indexes
└── firestore.test.js        # Firestore Rules emulator verification suite
```

---

## Local Development & Verification

### 1. Android App
Ensure `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml` are present (already provisioned for `gen-lang-client-0741231968` and named Firestore database `ai-studio-android-ltdictio-19f5cedf-0a58-447b-9843-bd786f34d017`).

```bash
# Run JVM & Robolectric tests
gradle :app:testDebugUnitTest

# Build Debug APK
gradle :app:assembleDebug
```

### 2. Website (`/website`)
1. Copy `website/.env.example` to `website/.env` and fill in your Firebase Web App credentials (`VITE_FIREBASE_API_KEY`, `VITE_FIREBASE_APP_ID`) from the Firebase Console.
2. Run development, build, and tests:

```bash
cd website
npm install
npm run build
npm test
```

### 3. Firebase Cloud Functions (`/functions`)
Set the server-side Gemini secret in Firebase:
```bash
firebase functions:secrets:set GEMINI_API_KEY
cd functions
npm install
npm run build
npm test
firebase deploy --only functions,firestore:rules,firestore:indexes
```

---

## GitHub Actions & APK Downloads
- `.github/workflows/android-build.yml` runs `:app:testDebugUnitTest`, compiles `:app:assembleDebug`, and publishes `lt-dictionary-debug-apk` as a downloadable build artifact on every push/PR.
- `.github/workflows/website-build.yml` builds the Vite production bundle and runs Vitest tests.
- `.github/workflows/tests.yml` runs Android, Website, and Functions test suites together.
