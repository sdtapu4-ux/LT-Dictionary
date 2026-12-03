const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_lt_123";
const BOB_UID = "bob_lt_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(unauthDb.collection("dictionaryCache").where("sharedPublic", "==", true).get());
});

test("User profile: owner create/update succeeds; cross-user & shadow fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "LT Tapu",
      email: "tapu@example.com",
      preferredLanguage: "EN_TO_BN",
      theme: "DARK_GLASS",
      learningGoal: 20,
      reducedMotion: false,
      streakDays: 3,
      wordsLearnedToday: 5,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      theme: "AMOLED_BLACK",
      learningGoal: 30,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & update rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ learningGoal: 100, updatedAt: now }));

  // Shadow field / immutable createdAt rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: now,
    })
  );
});

test("Bookmarks & Search History: owner CRUD succeeds; cross-user & invalid IDs fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("word_epic").set({
      userId: ALICE_UID,
      word: "Epic",
      banglaMeaning: "মহাকাব্য",
      partOfSpeech: "Noun / Adjective",
      phonetic: "/ˈɛpɪk/",
      sourceType: "OFFLINE_DICTIONARY",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());

  // Invalid @DocumentId 'id' inside payload rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("word_test").set({
      id: "word_test",
      userId: ALICE_UID,
      word: "Test",
      banglaMeaning: "পরীক্ষা",
      partOfSpeech: "Noun",
      sourceType: "OFFLINE_DICTIONARY",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("searchHistory").doc("hist_1").set({
      userId: ALICE_UID,
      query: "epic",
      direction: "EN_TO_BN",
      banglaPreview: "মহাকাব্য",
      sourceType: "OFFLINE_DICTIONARY",
      createdAt: now,
    })
  );
});

test("Vocabulary spaced repetition & Quiz results: strict schema and ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vocabulary").doc("vocab_serene").set({
      userId: ALICE_UID,
      word: "Serene",
      banglaMeaning: "শান্ত, প্রশান্ত",
      collectionName: "Daily Essentials",
      difficulty: "INTERMEDIATE",
      repetitions: 1,
      intervalDays: 1,
      easeFactor: 2.5,
      nextReviewEpochMs: Date.now() + 86400000,
      lastQuality: "GOOD",
      createdAt: now,
      updatedAt: now,
    })
  );

  // SRS update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vocabulary").doc("vocab_serene").update({
      repetitions: 2,
      intervalDays: 6,
      easeFactor: 2.6,
      lastQuality: "EASY",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Out-of-bounds easeFactor fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("vocabulary").doc("vocab_serene").update({
      easeFactor: 99.0,
      updatedAt: now,
    })
  );

  // Quiz result create succeeds; update forbidden
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizResults").doc("quiz_1").set({
      userId: ALICE_UID,
      quizType: "EN_TO_BN",
      difficulty: "BEGINNER",
      totalQuestions: 10,
      correctCount: 9,
      scorePercent: 90,
      durationSeconds: 45,
      createdAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizResults").doc("quiz_1").update({
      scorePercent: 100,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("quizResults").get());
});

test("Shared dictionaryCache: filtered query succeeds; unfiltered list fails; cross-user overwrite fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("dictionaryCache").doc("word_epic").set({
      word: "Epic",
      wordLower: "epic",
      banglaMeaning: "মহাকাব্য, মহাকাব্যিক",
      pronunciationBn: "এপিক",
      ipa: "/ˈɛpɪk/",
      partOfSpeech: "Noun / Adjective",
      definition: "A long narrative poem about heroic events.",
      banglaExplanation: "বীরত্বপূর্ণ ঘটনা নিয়ে রচিত দীর্ঘ কাব্য।",
      synonyms: ["Legendary", "Heroic"],
      antonyms: ["Ordinary"],
      examples: ["The story was epic."],
      sourceType: "ONLINE_API",
      sharedPublic: true,
      createdBy: ALICE_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered query succeeds for Bob
  await assertSucceeds(
    bobDb.collection("dictionaryCache").where("sharedPublic", "==", true).where("wordLower", "==", "epic").get()
  );

  // Unfiltered list rejected
  await assertFails(bobDb.collection("dictionaryCache").get());

  // Bob cannot modify Alice's cache entry
  await assertFails(
    bobDb.collection("dictionaryCache").doc("word_epic").update({
      banglaMeaning: "Tampered",
      updatedAt: now,
    })
  );
});
