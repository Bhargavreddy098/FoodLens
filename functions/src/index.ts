import * as admin from "firebase-admin";
import { onCall, HttpsError } from "firebase-functions/v2/https";
import { getFirestore } from "firebase-admin/firestore";

admin.initializeApp();

const DATABASE_ID =
  process.env.FIRESTORE_DATABASE_ID ||
  "ai-studio-android-foodlens-73a04ea9-ac64-414d-a834-3cc8e54c58e6";

/**
 * Deletes all Firestore records owned by the authenticated caller and removes
 * their Firebase Auth account. Requires a verified session and App Check when
 * enforced in production.
 */
export const deleteAccountData = onCall(
  { enforceAppCheck: true, maxInstances: 10 },
  async (request) => {
    const uid = request.auth?.uid;
    if (!uid) {
      throw new HttpsError("unauthenticated", "Sign in required.");
    }

    const db = getFirestore(DATABASE_ID);
    const userRef = db.collection("users").doc(uid);

    const subcollections = [
      "preferences",
      "scanHistory",
      "favorites",
      "customProducts",
    ];

    for (const name of subcollections) {
      await deleteCollectionBatched(db, userRef.collection(name));
    }

    // Remove user's submitted product reports
    const reportsQuery = db
      .collection("productReports")
      .where("userId", "==", uid)
      .limit(250);
    const reportSnap = await reportsQuery.get();
    if (!reportSnap.empty) {
      const batch = db.batch();
      reportSnap.docs.forEach((doc) => batch.delete(doc.ref));
      await batch.commit();
    }

    await userRef.delete();
    await admin.auth().deleteUser(uid);
    return { deleted: true };
  }
);

async function deleteCollectionBatched(
  db: admin.firestore.Firestore,
  collectionRef: admin.firestore.CollectionReference
): Promise<void> {
  const batchSize = 200;
  let hasMore = true;
  while (hasMore) {
    const snapshot = await collectionRef.limit(batchSize).get();
    if (snapshot.empty) {
      hasMore = false;
      break;
    }
    const batch = db.batch();
    snapshot.docs.forEach((doc) => batch.delete(doc.ref));
    await batch.commit();
    hasMore = snapshot.size === batchSize;
  }
}
