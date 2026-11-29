const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const GIOVANNA_UID = "giovanna_uid_123";
const OTHER_UID = "other_uid_456";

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

test("Unauthenticated user cannot read or write any user profile, workout log, or mood entry", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(GIOVANNA_UID).get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(GIOVANNA_UID)
      .collection("workoutLogs")
      .get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(GIOVANNA_UID)
      .collection("moodEntries")
      .doc("2026-11-29")
      .set({
        userId: GIOVANNA_UID,
        dateKey: "2026-11-29",
        monthKey: "2026-11",
        moodScore: 5,
        moodLabel: "Radiante",
        energyLevel: 4,
        sleepQuality: 5,
        trainedToday: true,
        createdAt: past,
        updatedAt: past,
      })
  );
});

test("Owner can create and partially update profile (including editable name), and rejects ghost fields or invalid values", async () => {
  const giovannaDb = testEnv.authenticatedContext(GIOVANNA_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    giovannaDb.collection("users").doc(GIOVANNA_UID).set({
      userId: GIOVANNA_UID,
      displayName: "Giovanna",
      weeklyWorkoutGoal: 4,
      preferredEnvironment: "gym",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Rename profile and update goal
  await assertSucceeds(
    giovannaDb.collection("users").doc(GIOVANNA_UID).update({
      displayName: "Gi",
      weeklyWorkoutGoal: 5,
      preferredEnvironment: "home",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt overwrite
  await assertFails(
    giovannaDb.collection("users").doc(GIOVANNA_UID).update({
      displayName: "Giovanna",
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / role escalation
  await assertFails(
    giovannaDb.collection("users").doc(GIOVANNA_UID).update({
      displayName: "Giovanna",
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    giovannaDb.collection("users").doc(GIOVANNA_UID).update({
      displayName: "Giovanna",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner can log workouts and list workoutLogs; cross-user access and @DocumentId 'id' payload fail", async () => {
  const giovannaDb = testEnv.authenticatedContext(GIOVANNA_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    giovannaDb
      .collection("users")
      .doc(GIOVANNA_UID)
      .collection("workoutLogs")
      .doc("log_001")
      .set({
        userId: GIOVANNA_UID,
        workoutId: "gym_gluteos",
        workoutTitle: "Gluteos & Posteriores",
        environment: "gym",
        durationMinutes: 45,
        completedExercisesCount: 5,
        totalSetsCompleted: 16,
        dateKey: "2026-11-29",
        monthKey: "2026-11",
        postWorkoutFeeling: 5,
        createdAt: created,
        updatedAt: created,
      })
  );

  // List succeeds for owner
  await assertSucceeds(
    giovannaDb
      .collection("users")
      .doc(GIOVANNA_UID)
      .collection("workoutLogs")
      .get()
  );

  // Update postWorkoutFeeling succeeds
  await assertSucceeds(
    giovannaDb
      .collection("users")
      .doc(GIOVANNA_UID)
      .collection("workoutLogs")
      .doc("log_001")
      .update({
        postWorkoutFeeling: 4,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject @DocumentId `id` field inside body
  await assertFails(
    giovannaDb
      .collection("users")
      .doc(GIOVANNA_UID)
      .collection("workoutLogs")
      .doc("log_002")
      .set({
        id: "log_002",
        userId: GIOVANNA_UID,
        workoutId: "home_fullbody",
        workoutTitle: "Full Body em Casa",
        environment: "home",
        durationMinutes: 30,
        completedExercisesCount: 4,
        totalSetsCompleted: 12,
        dateKey: "2026-11-29",
        monthKey: "2026-11",
        postWorkoutFeeling: 5,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Cross-user read and write fail
  await assertFails(
    otherDb
      .collection("users")
      .doc(GIOVANNA_UID)
      .collection("workoutLogs")
      .get()
  );
  await assertFails(
    otherDb
      .collection("users")
      .doc(GIOVANNA_UID)
      .collection("workoutLogs")
      .doc("log_001")
      .delete()
  );
});

test("Owner can create, update, and list moodEntries; cross-user and invalid dateKey fail", async () => {
  const giovannaDb = testEnv.authenticatedContext(GIOVANNA_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Create without optional note
  await assertSucceeds(
    giovannaDb
      .collection("users")
      .doc(GIOVANNA_UID)
      .collection("moodEntries")
      .doc("2026-11-28")
      .set({
        userId: GIOVANNA_UID,
        dateKey: "2026-11-28",
        monthKey: "2026-11",
        moodScore: 4,
        moodLabel: "Tranquila",
        energyLevel: 4,
        sleepQuality: 4,
        trainedToday: false,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Update with note and trainedToday
  await assertSucceeds(
    giovannaDb
      .collection("users")
      .doc(GIOVANNA_UID)
      .collection("moodEntries")
      .doc("2026-11-28")
      .update({
        moodScore: 5,
        moodLabel: "Radiante",
        energyLevel: 5,
        sleepQuality: 5,
        note: "Treino leve e respiracao guiada ajudaram muito na ansiedade.",
        trainedToday: true,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // List query succeeds
  await assertSucceeds(
    giovannaDb
      .collection("users")
      .doc(GIOVANNA_UID)
      .collection("moodEntries")
      .get()
  );

  // Mismatched dateKey vs document path fails
  await assertFails(
    giovannaDb
      .collection("users")
      .doc(GIOVANNA_UID)
      .collection("moodEntries")
      .doc("2026-11-29")
      .set({
        userId: GIOVANNA_UID,
        dateKey: "2026-11-28",
        monthKey: "2026-11",
        moodScore: 3,
        moodLabel: "Neutra",
        energyLevel: 3,
        sleepQuality: 3,
        trainedToday: false,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Cross-user access fails
  await assertFails(
    otherDb
      .collection("users")
      .doc(GIOVANNA_UID)
      .collection("moodEntries")
      .doc("2026-11-28")
      .get()
  );
});
