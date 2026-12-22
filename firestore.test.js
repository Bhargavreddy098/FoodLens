const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_123";
const BOB_UID = "bob_user_456";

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

test("Unauthenticated users cannot read or write user records or reports", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("scanHistory").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("favorites").doc("012345678905").set({
      userId: ALICE_UID,
      barcode: "012345678905",
      productName: "Oat Drink",
      addedAt: past,
    })
  );
  await assertFails(unauthDb.collection("productReports").get());
});

test("Owner can create and update user profile; shadow fields and cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      preferredLanguage: "en",
      theme: "system",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice M",
      theme: "dark",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).delete());
});

test("Scan history preserves leading zeros and isolates users", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const scannedAt = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("scanHistory")
      .doc("012345678905")
      .set({
        userId: ALICE_UID,
        barcode: "012345678905",
        productName: "Wholegrain Oats",
        brand: "Nordic Mill",
        nutritionGrade: "A",
        categories: ["en:breakfast-cereals"],
        dataSource: "open_food_facts",
        scannedAt,
      })
  );

  // Empty/valid list query by owner succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("scanHistory")
      .orderBy("scannedAt", "desc")
      .get()
  );

  // Reject future timestamp tampering
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("scanHistory")
      .doc("8901234567890")
      .set({
        userId: ALICE_UID,
        barcode: "8901234567890",
        productName: "Future Item",
        dataSource: "open_food_facts",
        scannedAt: new Date(Date.now() + 60000),
      })
  );

  // Bob cannot list or delete Alice's history
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("scanHistory").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("scanHistory")
      .doc("012345678905")
      .delete()
  );
});

test("Favorites and dietary preferences enforce owner and schema checks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("favorites")
      .doc("0049000028911")
      .set({
        userId: ALICE_UID,
        barcode: "0049000028911",
        productName: "Sparkling Water",
        nutritionGrade: "A",
        addedAt: now,
      })
  );

  // Reject mismatched barcode doc ID
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("favorites")
      .doc("9999999999999")
      .set({
        userId: ALICE_UID,
        barcode: "0049000028911",
        productName: "Mismatched",
        addedAt: now,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("preferences")
      .doc("dietary")
      .set({
        userId: ALICE_UID,
        dietaryPreferences: ["vegetarian"],
        allergens: ["peanuts"],
        nutritionGoals: ["reduce_sugar"],
        updatedAt: now,
      })
  );

  // Reject wrong pref doc ID
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("preferences")
      .doc("other")
      .set({
        userId: ALICE_UID,
        dietaryPreferences: [],
        allergens: [],
        nutritionGoals: [],
        updatedAt: now,
      })
  );
});

test("Custom OCR products validate numeric bounds and keep records private", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customProducts")
      .doc("custom_89012345")
      .set({
        userId: ALICE_UID,
        barcode: "8901234567890",
        productName: "Roasted Almonds",
        energyKcal100g: 579,
        sugars100g: 4.4,
        protein100g: 21.2,
        sodiumMg100g: 1,
        source: "USER_OCR",
        userConfirmed: true,
        createdAt: now,
        updatedAt: now,
      })
  );

  // Reject impossible nutrient value (> 100g sugar per 100g)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customProducts")
      .doc("custom_bad")
      .set({
        userId: ALICE_UID,
        barcode: "8901234567890",
        productName: "Bad Entry",
        sugars100g: 150,
        source: "USER_OCR",
        userConfirmed: true,
        createdAt: now,
        updatedAt: now,
      })
  );

  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customProducts")
      .doc("custom_89012345")
      .get()
  );
});

test("Product reports allow owner create and filtered list, deny unfiltered list & client updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("productReports").doc("rep_1").set({
      userId: ALICE_UID,
      barcode: "012345678905",
      reason: "Sugar value appears outdated on package label.",
      status: "OPEN",
      submittedAt: now,
    })
  );

  // Filtered owner query succeeds
  await assertSucceeds(
    aliceDb
      .collection("productReports")
      .where("userId", "==", ALICE_UID)
      .get()
  );

  // Unfiltered list query denied
  await assertFails(aliceDb.collection("productReports").get());

  // Cross-user read & client update/delete denied
  await assertFails(bobDb.collection("productReports").doc("rep_1").get());
  await assertFails(
    aliceDb.collection("productReports").doc("rep_1").update({ status: "CLOSED" })
  );
  await assertFails(aliceDb.collection("productReports").doc("rep_1").delete());
});
