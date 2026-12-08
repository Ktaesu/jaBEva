import { describe, expect, it } from "vitest";
import type { Question } from "./api";
import { buildSession } from "./session";

function seeded(seed: number) {
  let s = seed;
  return () => {
    s = (s * 1664525 + 1013904223) % 4294967296;
    return s / 4294967296;
  };
}

const input = (): Question[] =>
  Array.from({ length: 8 }, (_, i) => ({
    id: `q${i}`,
    level: "BASIC" as const,
    type: i % 2 === 0 ? ("CHOICE" as const) : ("SHORT" as const),
    body: `문제 ${i}`,
    choices:
      i % 2 === 0
        ? ["a", "b", "c", "d"].map((c) => ({ id: `q${i}-${c}`, text: c }))
        : null,
  }));

describe("buildSession", () => {
  it("does not mutate the input and returns new objects", () => {
    const qs = input();
    const snapshot = JSON.parse(JSON.stringify(qs));
    const out = buildSession(qs, seeded(1));
    expect(qs).toEqual(snapshot);
    expect(out).not.toBe(qs);
    out.forEach((q) => expect(qs).not.toContain(q));
    const choiceQ = out.find((q) => q.choices)!;
    expect(qs.some((q) => q.choices === choiceQ.choices)).toBe(false);
  });

  it("is deterministic for the same rng seed", () => {
    expect(buildSession(input(), seeded(42))).toEqual(buildSession(input(), seeded(42)));
  });

  it("actually reorders for some seed", () => {
    const ids = (qs: Question[]) => qs.map((q) => q.id).join();
    const orders = new Set([1, 2, 3, 4, 5].map((s) => ids(buildSession(input(), seeded(s)))));
    expect(orders.size).toBeGreaterThan(1);
  });

  it("preserves question ids and each question's choice id set", () => {
    const qs = input();
    const out = buildSession(qs, seeded(7));
    expect(out.map((q) => q.id).sort()).toEqual(qs.map((q) => q.id).sort());
    for (const q of out) {
      const orig = qs.find((o) => o.id === q.id)!;
      expect(q.body).toBe(orig.body);
      expect((q.choices ?? []).map((c) => c.id).sort()).toEqual(
        (orig.choices ?? []).map((c) => c.id).sort(),
      );
      expect(q.choices == null).toBe(orig.choices == null);
    }
  });
});

describe("hasAttemptFor", () => {
  const attempt = (questionId: string) => ({
    questionId,
    score: 100,
    correct: true,
    selfGraded: false,
    answeredAt: "2026-01-01T00:00:00Z",
  });
  it("is true only when some attempt belongs to the given questions", async () => {
    const { hasAttemptFor } = await import("./session");
    expect(hasAttemptFor(["a", "b"], [attempt("x"), attempt("b")])).toBe(true);
    expect(hasAttemptFor(["a", "b"], [attempt("x")])).toBe(false);
    expect(hasAttemptFor([], [attempt("x")])).toBe(false);
  });
});
