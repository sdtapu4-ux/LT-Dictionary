export type SearchDirection = "EN_TO_BN" | "BN_TO_EN";

export interface ExplainRequest {
  query: string;
  direction: SearchDirection;
}

export interface TranslateRequest {
  text: string;
  direction: SearchDirection;
  tone: string;
}

export const ALLOWED_TONES = new Set([
  "Natural",
  "Formal",
  "Academic",
  "Simple Bangla"
]);

export function validateExplainInput(body: unknown): {
  ok: true;
  data: ExplainRequest;
} | {
  ok: false;
  error: string;
} {
  if (!body || typeof body !== "object") {
    return { ok: false, error: "Request body must be a JSON object." };
  }
  const raw = body as Record<string, unknown>;
  const query = typeof raw.query === "string" ? raw.query.trim() : "";
  if (!query || query.length > 120) {
    return {
      ok: false,
      error: "Query must be between 1 and 120 characters."
    };
  }
  const direction: SearchDirection =
    raw.direction === "BN_TO_EN" ? "BN_TO_EN" : "EN_TO_BN";
  return { ok: true, data: { query, direction } };
}

export function validateTranslateInput(body: unknown): {
  ok: true;
  data: TranslateRequest;
} | {
  ok: false;
  error: string;
} {
  if (!body || typeof body !== "object") {
    return { ok: false, error: "Request body must be a JSON object." };
  }
  const raw = body as Record<string, unknown>;
  const text = typeof raw.text === "string" ? raw.text.trim() : "";
  if (!text || text.length > 2500) {
    return {
      ok: false,
      error: "Text must be between 1 and 2500 characters."
    };
  }
  const direction: SearchDirection =
    raw.direction === "BN_TO_EN" ? "BN_TO_EN" : "EN_TO_BN";
  const toneRaw = typeof raw.tone === "string" ? raw.tone.trim() : "Natural";
  const tone = ALLOWED_TONES.has(toneRaw) ? toneRaw : "Natural";
  return { ok: true, data: { text, direction, tone } };
}

export function evaluateRateLimit(
  currentWindowStartMs: number | undefined,
  currentCount: number | undefined,
  nowMs: number,
  windowMs = 60_000,
  maxRequests = 12
): { allowed: boolean; nextWindowStartMs: number; nextCount: number } {
  if (!currentWindowStartMs || nowMs - currentWindowStartMs >= windowMs) {
    return { allowed: true, nextWindowStartMs: nowMs, nextCount: 1 };
  }
  const count = currentCount ?? 0;
  if (count >= maxRequests) {
    return {
      allowed: false,
      nextWindowStartMs: currentWindowStartMs,
      nextCount: count
    };
  }
  return {
    allowed: true,
    nextWindowStartMs: currentWindowStartMs,
    nextCount: count + 1
  };
}
