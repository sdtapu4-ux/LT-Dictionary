import { FirebaseApp, getApps, initializeApp } from "firebase/app";
import {
  Auth,
  GoogleAuthProvider,
  User,
  getAuth,
  onAuthStateChanged,
  signInWithPopup,
  signOut
} from "firebase/auth";
import { Firestore, getFirestore } from "firebase/firestore";

const DATABASE_ID =
  import.meta.env.VITE_FIREBASE_DATABASE_ID ||
  "ai-studio-android-ltdictio-19f5cedf-0a58-447b-9843-bd786f34d017";

const firebaseConfig = {
  apiKey: import.meta.env.VITE_FIREBASE_API_KEY || "",
  authDomain:
    import.meta.env.VITE_FIREBASE_AUTH_DOMAIN ||
    "gen-lang-client-0741231968.firebaseapp.com",
  projectId:
    import.meta.env.VITE_FIREBASE_PROJECT_ID || "gen-lang-client-0741231968",
  storageBucket:
    import.meta.env.VITE_FIREBASE_STORAGE_BUCKET ||
    "gen-lang-client-0741231968.firebasestorage.app",
  messagingSenderId:
    import.meta.env.VITE_FIREBASE_MESSAGING_SENDER_ID || "754236600698",
  appId: import.meta.env.VITE_FIREBASE_APP_ID || ""
};

export const isFirebaseWebConfigured = Boolean(
  firebaseConfig.apiKey &&
    firebaseConfig.appId &&
    !firebaseConfig.apiKey.includes("your_") &&
    !firebaseConfig.appId.includes("your_")
);

let cachedApp: FirebaseApp | null = null;
let cachedAuth: Auth | null = null;
let cachedDb: Firestore | null = null;

export function getFirebaseClient(): {
  app: FirebaseApp | null;
  auth: Auth | null;
  db: Firestore | null;
} {
  if (!isFirebaseWebConfigured) {
    return { app: null, auth: null, db: null };
  }
  if (!cachedApp) {
    cachedApp = getApps().length > 0 ? getApps()[0] : initializeApp(firebaseConfig);
    cachedAuth = getAuth(cachedApp);
    cachedDb = getFirestore(cachedApp, DATABASE_ID);
  }
  return { app: cachedApp, auth: cachedAuth, db: cachedDb };
}

export async function signInWithGoogleWeb(): Promise<User> {
  const { auth } = getFirebaseClient();
  if (!auth) {
    throw new Error(
      "Firebase Web config is not set in website/.env yet. Add VITE_FIREBASE_API_KEY and VITE_FIREBASE_APP_ID from Firebase Console to enable Google Sign-In sync."
    );
  }
  const provider = new GoogleAuthProvider();
  provider.setCustomParameters({ prompt: "select_account" });
  const cred = await signInWithPopup(auth, provider);
  return cred.user;
}

export async function signOutWeb(): Promise<void> {
  const { auth } = getFirebaseClient();
  if (auth) await signOut(auth);
}

export function subscribeAuthUser(cb: (user: User | null) => void): () => void {
  const { auth } = getFirebaseClient();
  if (!auth) {
    cb(null);
    return () => undefined;
  }
  return onAuthStateChanged(auth, cb);
}

export function safeFirestoreDocId(prefix: string, raw: string): string {
  const cleaned = raw
    .trim()
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "_")
    .replace(/^_+|_+$/g, "");
  let hash = 0;
  for (let i = 0; i < raw.length; i++) {
    hash = (hash * 31 + raw.charCodeAt(i)) >>> 0;
  }
  const base = cleaned
    ? `${prefix}_${cleaned.slice(0, 40)}_${hash.toString(16)}`
    : `${prefix}_${hash.toString(16)}`;
  return base.slice(0, 120);
}
