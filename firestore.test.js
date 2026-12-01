const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      coinBalance: 100,
      totalWallpapersApplied: 0,
      totalEditsSaved: 0,
      dailyStreakCount: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create and update UserProfile; coin inflation & ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      photoUrl: "https://example.com/a.png",
      coinBalance: 100,
      totalWallpapersApplied: 0,
      totalEditsSaved: 0,
      dailyStreakCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid rewarded ad / check-in coin update (+50)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coinBalance: 150,
      dailyStreakCount: 1,
      lastCheckInDate: "2026-11-30",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject excessive coin minting (+5000 in one jump)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coinBalance: 5150,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice 2",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation blocks Bob from Alice profile and subcollections", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const past = new Date(Date.now() - 10000);
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      coinBalance: 100,
      totalWallpapersApplied: 0,
      totalEditsSaved: 0,
      dailyStreakCount: 0,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("users").doc(ALICE_UID).collection("favorites").doc("aurora_peaks").set({
      wallpaperId: "aurora_peaks",
      createdAt: past,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      coinBalance: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Unlocks, Favorites, Transactions, and Studio Edits match Kotlin payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Unlocks
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("unlocks").doc("dual_obsidian").set({
      itemId: "dual_obsidian",
      itemType: "dual",
      title: "Obsidian Eclipse Pair",
      costPaid: 40,
      unlockedAt: past,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("unlocks").get());

  // Favorites
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("aurora_peaks").set({
      wallpaperId: "aurora_peaks",
      createdAt: past,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("favorites").get());

  // Transactions (append-only; update/delete must fail)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      type: "rewarded_ad",
      amount: 50,
      description: "Watched rewarded ad",
      createdAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").update({
      amount: 9999,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").delete()
  );

  // Studio Edits create & partial update (preserving createdAt)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("edits").doc("edit_1").set({
      title: "Nordic Cyan Grade",
      baseWallpaperId: "aurora_peaks",
      filterName: "Cyber Glow",
      exposure: 0.15,
      contrast: 1.2,
      saturation: 1.1,
      blurRadius: 0.0,
      aspectRatio: "9:16",
      rotationDeg: 0,
      overlayText: "Stay Luminous",
      borderStyle: "cyan_glow",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("edits").doc("edit_1").update({
      filterName: "Obsidian Noir",
      blurRadius: 4.5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject @DocumentId 'id' inside payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("edits").doc("edit_2").set({
      id: "edit_2",
      title: "Bad Edit",
      baseWallpaperId: "aurora_peaks",
      filterName: "Original",
      exposure: 0.0,
      contrast: 1.0,
      saturation: 1.0,
      blurRadius: 0.0,
      aspectRatio: "9:16",
      rotationDeg: 0,
      borderStyle: "none",
      createdAt: past,
      updatedAt: past,
    })
  );
});
