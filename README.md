# LT Dictionary

**Words. Meaning. Knowledge.**  
**Developer:** LT Tapu Sutradhar  
**Package ID:** `com.lt.dictionary`

LT Dictionary is a standalone, local-first native Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, and an **Ultra Premium Liquid Glass UI** for bidirectional **English ↔ Bangla** dictionary lookup and language learning.

---

## Key Features

- **Zero Login, Direct Launch:** Opens straight from the animated splash screen to the Home Screen — no login, registration, user account, or guest prompt required.
- **100% Local-First Persistence:** Room SQLite + DataStore Preferences keep all offline dictionary packs, search history, bookmarks, spaced-repetition flashcards (SM-2), quiz scores, and learning streaks stored privately on the device.
- **Offline Bilingual Dictionary:** Full English → Bangla and Bangla → English lookup with IPA, Bangla pronunciation, definitions, synonyms, antonyms, example sentences, word forms, and bundled installable packs (50 verified offline entries across Core, Academic/IELTS, Daily Conversation, and Technology).
- **Optional Online Lookup & Gemini AI:** When internet is available, optional live dictionary lookups (Free Dictionary API + bilingual translation cached into Room) and optional Gemini AI explanations/translations via **Firebase AI Logic (`Firebase.ai`) + App Check** work with zero login and zero API keys hardcoded in the APK.
- **Voice Pronunciation & OCR Scanner:** US/UK English and Bangla (`bn-BD`) Text-to-Speech, speed controls (`0.75x`, `1.0x`, `1.25x`), speech-to-text search, CameraX live OCR, and Android Photo Picker (`PickVisualMedia`) text extraction.
- **8 Quiz Modes & SM-2 Flashcards:** Bilingual vocabulary training with full offline support.
- **Liquid Glass Design System:** 4 themes (`Dark Liquid Glass`, `Light Liquid Glass`, `AMOLED Black`, `System Default`) plus Reduced Motion accessibility mode.

---

## Local Build & Tests

```bash
# Run JVM, Room DB, Quiz, SRS, and Robolectric UI tests
gradle :app:testDebugUnitTest

# Build Debug APK (output: app/build/outputs/apk/debug/app-debug.apk)
gradle :app:assembleDebug
```

---

## GitHub Actions APK Builds

- `.github/workflows/android-build.yml` runs `:app:testDebugUnitTest`, compiles `:app:assembleDebug`, and publishes `lt-dictionary-debug-apk` on every push or pull request.
- `.github/workflows/tests.yml` runs the Android test suite on every push or pull request.
