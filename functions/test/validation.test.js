const test = require("node:test");
const assert = require("node:assert/strict");
const {
  validateExplainInput,
  validateTranslateInput,
  evaluateRateLimit
} = require("../lib/validation");

test("validateExplainInput accepts valid EN/BN queries and rejects oversized input", () => {
  const valid = validateExplainInput({ query: "Epic", direction: "EN_TO_BN" });
  assert.equal(valid.ok, true);
  assert.equal(valid.data.query, "Epic");

  const empty = validateExplainInput({ query: "   " });
  assert.equal(empty.ok, false);

  const tooLong = validateExplainInput({ query: "a".repeat(121) });
  assert.equal(tooLong.ok, false);
});

test("validateTranslateInput enforces tone allowlist and max length", () => {
  const res = validateTranslateInput({
    text: "Knowledge is power.",
    direction: "EN_TO_BN",
    tone: "InvalidTone"
  });
  assert.equal(res.ok, true);
  assert.equal(res.data.tone, "Natural");

  const oversized = validateTranslateInput({ text: "x".repeat(2501) });
  assert.equal(oversized.ok, false);
});

test("evaluateRateLimit enforces sliding window cap and resets after window", () => {
  const now = 1_700_000_000_000;
  const first = evaluateRateLimit(undefined, undefined, now, 60_000, 2);
  assert.equal(first.allowed, true);
  assert.equal(first.nextCount, 1);

  const second = evaluateRateLimit(first.nextWindowStartMs, first.nextCount, now + 1000, 60_000, 2);
  assert.equal(second.allowed, true);
  assert.equal(second.nextCount, 2);

  const blocked = evaluateRateLimit(second.nextWindowStartMs, second.nextCount, now + 2000, 60_000, 2);
  assert.equal(blocked.allowed, false);

  const reset = evaluateRateLimit(second.nextWindowStartMs, second.nextCount, now + 61_000, 60_000, 2);
  assert.equal(reset.allowed, true);
  assert.equal(reset.nextCount, 1);
});
