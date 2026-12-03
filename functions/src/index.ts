import { GoogleGenAI, Type } from "@google/genai";
import * as admin from "firebase-admin";
import { getFirestore } from "firebase-admin/firestore";
import { defineSecret } from "firebase-functions/params";
import { onRequest } from "firebase-functions/v2/https";
import {
  evaluateRateLimit,
  validateExplainInput,
  validateTranslateInput
} from "./validation";

if (!admin.apps.length) {
  admin.initializeApp();
}

const DATABASE_ID =
  process.env.FIREBASE_DATABASE_ID ||
  "ai-studio-android-ltdictio-19f5cedf-0a58-447b-9843-bd786f34d017";

const db = getFirestore(admin.app(), DATABASE_ID);
const geminiApiKey = defineSecret("GEMINI_API_KEY");

async function authenticateAndLimit(req: {
  headers: Record<string, string | string[] | undefined>;
}): Promise<{ uid: string } | { status: number; error: string }> {
  const authHeader = req.headers.authorization;
  const headerStr = Array.isArray(authHeader) ? authHeader[0] : authHeader;
  if (!headerStr || !headerStr.startsWith("Bearer ")) {
    return { status: 401, error: "Missing Firebase Auth Bearer token." };
  }
  const token = headerStr.slice("Bearer ".length).trim();
  let uid: string;
  try {
    const decoded = await admin.auth().verifyIdToken(token);
    uid = decoded.uid;
  } catch {
    return { status: 401, error: "Invalid or expired Firebase Auth token." };
  }

  const ref = db.collection("aiRateLimits").doc(uid);
  const now = Date.now();
  let allowed = true;
  await db.runTransaction(async (tx) => {
    const snap = await tx.get(ref);
    const data = snap.data() as
      | { windowStartMs?: number; count?: number }
      | undefined;
    const result = evaluateRateLimit(
      data?.windowStartMs,
      data?.count,
      now,
      60_000,
      15
    );
    allowed = result.allowed;
    if (allowed) {
      tx.set(
        ref,
        {
          uid,
          windowStartMs: result.nextWindowStartMs,
          count: result.nextCount,
          updatedAt: admin.firestore.FieldValue.serverTimestamp()
        },
        { merge: true }
      );
    }
  });

  if (!allowed) {
    return {
      status: 429,
      error: "Rate limit exceeded. Please wait a minute before another AI request."
    };
  }
  return { uid };
}

export const explainWordWithAi = onRequest(
  {
    cors: true,
    secrets: [geminiApiKey],
    timeoutSeconds: 45,
    memory: "256MiB"
  },
  async (req, res) => {
    if (req.method !== "POST") {
      res.status(405).json({ error: "Method not allowed. Use POST." });
      return;
    }

    const authResult = await authenticateAndLimit(req);
    if ("error" in authResult) {
      res.status(authResult.status).json({ error: authResult.error });
      return;
    }

    const parsed = validateExplainInput(req.body);
    if (!parsed.ok) {
      res.status(400).json({ error: parsed.error });
      return;
    }

    try {
      const ai = new GoogleGenAI({ apiKey: geminiApiKey.value() });
      const { query, direction } = parsed.data;
      const response = await ai.models.generateContent({
        model: "gemini-2.5-flash",
        contents: `Analyze "${query}" for an English-Bangla learner (direction: ${direction}). Provide accurate Bangla meaning, pronunciation in Bengali script, part of speech, simple definition, detailed definition, Bangla explanation, synonyms, antonyms, bilingual example sentences, common phrases, and word forms.`,
        config: {
          responseMimeType: "application/json",
          responseSchema: {
            type: Type.OBJECT,
            properties: {
              englishWord: { type: Type.STRING },
              banglaMeaning: { type: Type.STRING },
              pronunciation: { type: Type.STRING },
              partOfSpeech: { type: Type.STRING },
              simpleDefinition: { type: Type.STRING },
              detailedDefinition: { type: Type.STRING },
              banglaExplanation: { type: Type.STRING },
              synonyms: { type: Type.ARRAY, items: { type: Type.STRING } },
              antonyms: { type: Type.ARRAY, items: { type: Type.STRING } },
              exampleSentences: {
                type: Type.ARRAY,
                items: {
                  type: Type.OBJECT,
                  properties: {
                    english: { type: Type.STRING },
                    bangla: { type: Type.STRING }
                  },
                  required: ["english", "bangla"]
                }
              },
              commonUsage: { type: Type.ARRAY, items: { type: Type.STRING } },
              wordForms: { type: Type.ARRAY, items: { type: Type.STRING } }
            },
            required: [
              "englishWord",
              "banglaMeaning",
              "pronunciation",
              "partOfSpeech",
              "simpleDefinition",
              "detailedDefinition",
              "banglaExplanation",
              "synonyms",
              "antonyms",
              "exampleSentences"
            ]
          }
        }
      });

      const jsonText = response.text || "{}";
      res.status(200).json(JSON.parse(jsonText));
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : "AI generation failed.";
      res.status(500).json({ error: msg });
    }
  }
);

export const translateWithAi = onRequest(
  {
    cors: true,
    secrets: [geminiApiKey],
    timeoutSeconds: 45,
    memory: "256MiB"
  },
  async (req, res) => {
    if (req.method !== "POST") {
      res.status(405).json({ error: "Method not allowed. Use POST." });
      return;
    }

    const authResult = await authenticateAndLimit(req);
    if ("error" in authResult) {
      res.status(authResult.status).json({ error: authResult.error });
      return;
    }

    const parsed = validateTranslateInput(req.body);
    if (!parsed.ok) {
      res.status(400).json({ error: parsed.error });
      return;
    }

    try {
      const ai = new GoogleGenAI({ apiKey: geminiApiKey.value() });
      const { text, direction, tone } = parsed.data;
      const response = await ai.models.generateContent({
        model: "gemini-2.5-flash",
        contents: `Translate between English and Bengali (preferred direction: ${direction}, requested tone: ${tone}). Input:\n${text}`,
        config: {
          responseMimeType: "application/json",
          responseSchema: {
            type: Type.OBJECT,
            properties: {
              translatedText: { type: Type.STRING },
              detectedDirection: { type: Type.STRING },
              correctedSentence: { type: Type.STRING },
              grammarBreakdown: { type: Type.STRING },
              simpleBanglaNote: { type: Type.STRING },
              keyVocabulary: { type: Type.ARRAY, items: { type: Type.STRING } }
            },
            required: [
              "translatedText",
              "detectedDirection",
              "correctedSentence",
              "grammarBreakdown",
              "simpleBanglaNote",
              "keyVocabulary"
            ]
          }
        }
      });

      const jsonText = response.text || "{}";
      res.status(200).json(JSON.parse(jsonText));
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : "AI translation failed.";
      res.status(500).json({ error: msg });
    }
  }
);
