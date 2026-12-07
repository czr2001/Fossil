const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_paleo_123";
const BOB_UID = "bob_paleo_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    displayName: "Dr. Alice",
    registered: true,
    level: 1,
    xp: 0,
    gold: 200,
    diamonds: 25,
    stamina: 30,
    lastStaminaSyncMs: Date.now() - 1000,
    equippedDigToolId: "rusty_pick",
    equippedPrepToolId: "none",
    ownedToolIds: ["rusty_pick"],
    toolWearMap: { rusty_pick: 0 },
    prepLabUnlocked: false,
    passXp: 0,
    passPremium: false,
    claimedPassTiers: [],
    claimedMissionIds: [],
    totalExcavations: 0,
    totalPrepared: 0,
    totalSold: 0,
    totalAuctionsSold: 0,
    ammoniteFoundCount: 0,
    rareOrAboveFoundCount: 0,
    createdAt: now,
    updatedAt: now,
  };
}

function validFossilPayload(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    speciesId: "altudoceras",
    siteId: "backyard_quarry",
    rarity: "RARE",
    completeness: 78,
    sizeCm: 14.6,
    prepared: false,
    prepBonusPct: 0,
    sellValue: 185,
    createdAt: now,
    updatedAt: now,
  };
}

function validSpeciesPayload(uid, speciesId = "altudoceras", now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    speciesId,
    firstSiteId: "backyard_quarry",
    maxSizeCm: 14.6,
    bestCompleteness: 78,
    discoveredCount: 1,
    createdAt: now,
    updatedAt: now,
  };
}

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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("fossils").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bio_tree").get());
});

test("Owner can create and update PlayerProfile including stamina, toolWearMap, and totalAuctionsSold; rejects bounds/ghost fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Valid stamina, toolWearMap, and auction stat update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      stamina: 29,
      lastStaminaSyncMs: Date.now(),
      toolWearMap: { rusty_pick: 24 },
      gold: 450,
      totalAuctionsSold: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject stamina > 30
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      stamina: 35,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject unknown tool key in toolWearMap
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      toolWearMap: { hacked_tool: 0 },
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

  // Reject cross-user read or write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ gold: 0, updatedAt: new Date(Date.now() - 500) }));
});

test("Owner can create, list, prepare-once, and sell (delete) fossils; rejects @DocumentId `id` field & re-prep", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("fossils").doc("fos_1").set(
      validFossilPayload(ALICE_UID, created)
    )
  );

  // Museum auction lots can already be prepared upon purchase
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("fossils").doc("fos_lot_1").set({
      ...validFossilPayload(ALICE_UID, created),
      prepared: true,
      prepBonusPct: 25,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("fossils").doc("fos_bad").set({
      ...validFossilPayload(ALICE_UID, created),
      id: "fos_bad",
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("fossils").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("fossils").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("fossils").doc("fos_1").update({
      completeness: 90,
      prepared: true,
      prepBonusPct: 30,
      sellValue: 245,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("fossils").doc("fos_1").update({
      completeness: 95,
      prepared: true,
      prepBonusPct: 40,
      sellValue: 300,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("fossils").doc("fos_1").delete());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("fossils").doc("fos_1").delete());
});

test("Owner can create, list, and monotonically update Bio-Tree discovered species", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bio_tree").doc("altudoceras").set(
      validSpeciesPayload(ALICE_UID, "altudoceras", created)
    )
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bio_tree").doc("altudoceras").update({
      maxSizeCm: 19.2,
      bestCompleteness: 92,
      discoveredCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bio_tree").doc("altudoceras").update({
      maxSizeCm: 10.0,
      bestCompleteness: 92,
      discoveredCount: 3,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bio_tree").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bio_tree").get());
});
