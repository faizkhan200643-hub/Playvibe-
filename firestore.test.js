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
const CHARLIE_UID = "charlie_789";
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Aarav",
    bio: "Obsidian Purple Pro",
    avatarStyle: 0,
    frameStyle: 2,
    level: 1,
    xp: 0,
    coins: 1200,
    gems: 50,
    wins: 0,
    gamesPlayed: 0,
    vipPoints: 0,
    familyId: "",
    familyName: "",
    badges: ["FIRST_JOIN"],
    dailyStreak: 0,
    lastClaimDay: "",
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users are denied across all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("families").where("visibility", "==", "PUBLIC").get());
  await assertFails(db.collection("dm_threads").where("memberUids", "array-contains", ALICE_UID).get());
  await assertFails(db.collection("party_rooms").where("visibility", "==", "PUBLIC").get());
});

test("Wallet transactions and friends are strictly owner isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet_txns").doc("tx_1").set({
      txnType: "BONUS",
      title: "Welcome M Coins",
      amount: 1200,
      balanceAfter: 1200,
      createdAt: ts,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("wallet_txns").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("friends").doc(BOB_UID).set({
      friendUid: BOB_UID,
      displayName: "Bob",
      avatarStyle: 2,
      vipLevel: 1,
      createdAt: ts,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("friends").get());
});

test("Families enforce public list filter, join, and glory-only increments", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("families").doc("fam_1").set({
      leaderId: ALICE_UID,
      leaderName: "Aarav",
      name: "Night Kings",
      motto: "Rule the purple stage",
      emblemStyle: 2,
      gloryPoints: 100,
      memberCount: 1,
      memberUids: [ALICE_UID],
      visibility: "PUBLIC",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(bobDb.collection("families").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("families").get());

  // Bob joins family
  await assertSucceeds(
    bobDb.collection("families").doc("fam_1").update({
      memberUids: [ALICE_UID, BOB_UID],
      memberCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob donates glory; reducing glory fails
  await assertSucceeds(
    bobDb.collection("families").doc("fam_1").update({
      gloryPoints: 300,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("families").doc("fam_1").update({
      gloryPoints: 50,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("DM threads and messages are isolated strictly to the two members", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = new Date(Date.now() - 3000);
  const threadId = `${ALICE_UID}_${BOB_UID}`;

  await assertSucceeds(
    aliceDb.collection("dm_threads").doc(threadId).set({
      memberUids: [ALICE_UID, BOB_UID],
      memberNames: { [ALICE_UID]: "Aarav", [BOB_UID]: "Bob" },
      memberAvatars: { [ALICE_UID]: 0, [BOB_UID]: 2 },
      lastMessage: "Hey squad!",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    bobDb.collection("dm_threads").where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertFails(charlieDb.collection("dm_threads").doc(threadId).get());

  await assertSucceeds(
    bobDb.collection("dm_threads").doc(threadId).collection("messages").doc("m_1").set({
      senderId: BOB_UID,
      senderName: "Bob",
      text: "Yo ready for Spy?",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: ts,
    })
  );
  await assertFails(
    charlieDb.collection("dm_threads").doc(threadId).collection("messages")
      .where("memberUids", "array-contains", CHARLIE_UID).get()
  );
});
