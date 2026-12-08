const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_salaf_123";
const BOB_UID = "bob_student_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

const pastDate = (offsetMs = 5000) => new Date(Date.now() - offsetMs);
const futureDate = () => new Date(Date.now() + 120000);

// --- GLOBAL DENY & UNAUTHENTICATED BOUNDS ---

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = pastDate();

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("reflections").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("surahProgress")
      .doc("surah_1")
      .set({
        surahNumber: 1,
        status: "READING",
        lastAyahRead: 7,
        memorizedAyahs: 7,
        tafsirSource: "Ibn Kathir",
        createdAt: now,
        updatedAt: now,
      })
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("favoriteHadiths")
      .doc("bukhari_1")
      .get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("preferences")
      .doc("main")
      .get()
  );
  // Root user doc itself is denied
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
});

// --- SURAH PROGRESS ---

test("SurahProgress: owner create, partial update, list, delete succeed; invalid payloads denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);
  const col = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("surahProgress");

  // Empty list query matches repository observeSurahProgress()
  await assertSucceeds(col.get());

  // Valid create (mirrors Kotlin map without @DocumentId 'id')
  await assertSucceeds(
    col.doc("surah_1").set({
      surahNumber: 1,
      status: "COMPLETED",
      lastAyahRead: 7,
      memorizedAyahs: 7,
      tafsirSource: "Tafsir Ibn Kathir",
      studyNote: "Reviewed with Shaykh as-Sa'di",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update preserving surahNumber & createdAt
  await assertSucceeds(
    col.doc("surah_1").update({
      status: "TAFSIR",
      lastAyahRead: 7,
      memorizedAyahs: 7,
      tafsirSource: "Tafsir as-Sa'di",
      updatedAt: pastDate(1000),
    })
  );

  // Reject mutating immutable surahNumber
  await assertFails(
    col.doc("surah_1").update({
      surahNumber: 2,
      updatedAt: pastDate(500),
    })
  );

  // Reject mutating immutable createdAt
  await assertFails(
    col.doc("surah_1").update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Reject ghost field / @DocumentId 'id'
  await assertFails(
    col.doc("surah_2").set({
      id: "surah_2",
      surahNumber: 2,
      status: "READING",
      lastAyahRead: 5,
      memorizedAyahs: 0,
      tafsirSource: "Tafsir Ibn Kathir",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid enum & out-of-range surahNumber
  await assertFails(
    col.doc("surah_115").set({
      surahNumber: 115,
      status: "READING",
      lastAyahRead: 1,
      memorizedAyahs: 0,
      tafsirSource: "Tafsir Ibn Kathir",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    col.doc("surah_3").set({
      surahNumber: 3,
      status: "READING",
      lastAyahRead: 1,
      memorizedAyahs: 0,
      tafsirSource: "Tafsir Ibn Kathir",
      createdAt: futureDate(),
      updatedAt: futureDate(),
    })
  );

  await assertSucceeds(col.doc("surah_1").delete());
});

// --- TADABBUR REFLECTIONS ---

test("TadabburReflection: owner CRUD & query alignment succeed; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);
  const aliceCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("reflections");

  // Matches repository observeReflections()
  await assertSucceeds(aliceCol.orderBy("dateKey", "desc").get());

  await assertSucceeds(
    aliceCol.doc("ref_1").set({
      dateKey: "2026-12-07",
      surahNumber: 1,
      surahName: "Al-Fatihah",
      ayahRange: "1-7",
      tafsirReference: "Tafsir as-Sa'di",
      promptMeaning: "Praise belongs exclusively to Allah, Lord of all worlds.",
      promptAqidah: "Affirms Tawhid ar-Rububiyyah, al-Uluhiyyah, and al-Asma wa as-Sifat.",
      promptGuidance: "Supplicate persistently for the Straight Path.",
      promptAction: "Pause between each ayah during Salah today.",
      personalNotes: "Heart felt serene contemplating Iyyaka na'budu.",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceCol.doc("ref_1").update({
      promptAction: "Memorize Ibn Kathir's points on Sirat al-Mustaqim.",
      updatedAt: pastDate(1000),
    })
  );

  // Invalid dateKey format rejected
  await assertFails(
    aliceCol.doc("ref_bad").set({
      dateKey: "12/07/2026",
      surahNumber: 1,
      surahName: "Al-Fatihah",
      ayahRange: "1-7",
      tafsirReference: "Tafsir as-Sa'di",
      promptMeaning: "Meaning",
      promptAqidah: "Aqidah",
      promptGuidance: "Guidance",
      promptAction: "Action",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user read/write/delete denied
  const bobViewOfAlice = bobDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("reflections");
  await assertFails(bobViewOfAlice.get());
  await assertFails(bobViewOfAlice.doc("ref_1").get());
  await assertFails(
    bobViewOfAlice.doc("ref_1").update({
      promptAction: "Tampered",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(bobViewOfAlice.doc("ref_1").delete());
});

// --- STUDY SESSIONS ---

test("StudySession: owner create/list/delete succeed; updates blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(5000);
  const col = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("studySessions");

  await assertSucceeds(
    col.doc("sess_1").set({
      dateKey: "2026-12-07",
      sessionType: "TILAWAH",
      surahName: "Al-Baqarah",
      pagesRead: 4,
      minutesSpent: 25,
      createdAt: created,
    })
  );

  await assertSucceeds(col.orderBy("createdAt", "desc").get());

  // Updates are immutable (blocked)
  await assertFails(col.doc("sess_1").update({ pagesRead: 10 }));

  // Zero minutesSpent rejected
  await assertFails(
    col.doc("sess_bad").set({
      dateKey: "2026-12-07",
      sessionType: "HIFZ",
      surahName: "Al-Mulk",
      pagesRead: 1,
      minutesSpent: 0,
      createdAt: created,
    })
  );

  await assertSucceeds(col.doc("sess_1").delete());
});

// --- FAVORITE HADITHS ---

test("FavoriteHadith: owner bookmark create/list/delete succeed; mismatched key & cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const col = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("favoriteHadiths");

  await assertSucceeds(
    col.doc("bukhari_1").set({
      hadithKey: "bukhari_1",
      source: "Sahih al-Bukhari 1",
      createdAt: pastDate(2000),
    })
  );

  await assertSucceeds(col.get());

  // Mismatched hadithKey vs doc ID rejected
  await assertFails(
    col.doc("muslim_55").set({
      hadithKey: "bukhari_1",
      source: "Sahih Muslim 55",
      createdAt: pastDate(2000),
    })
  );

  // Cross-user rejected
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("favoriteHadiths")
      .doc("bukhari_1")
      .delete()
  );

  await assertSucceeds(col.doc("bukhari_1").delete());
});

// --- USER PREFERENCES ---

test("UserPreferences: only doc 'main' allowed for owner; list denied; invalid hour rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(8000);
  const col = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("preferences");

  await assertSucceeds(
    col.doc("main").set({
      reminderEnabled: true,
      reminderHour: 6,
      reminderMinute: 30,
      dailyPageGoal: 4,
      preferredTafsir: "Tafsir as-Sa'di",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(col.doc("main").get());

  // Partial update succeeds
  await assertSucceeds(
    col.doc("main").update({
      reminderHour: 7,
      reminderMinute: 0,
      updatedAt: pastDate(1000),
    })
  );

  // List denied on single-doc settings collection
  await assertFails(col.get());

  // Non-'main' doc ID denied
  await assertFails(
    col.doc("other").set({
      reminderEnabled: false,
      reminderHour: 8,
      reminderMinute: 0,
      dailyPageGoal: 2,
      preferredTafsir: "Tafsir Ibn Kathir",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Out-of-bounds hour denied
  await assertFails(
    col.doc("main").update({
      reminderHour: 24,
      updatedAt: pastDate(500),
    })
  );
});
