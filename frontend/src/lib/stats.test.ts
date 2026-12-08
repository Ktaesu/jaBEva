import { describe, expect, it } from "vitest";
import type { AttemptRecord } from "./records";
import { computeAccuracyByKeyword, computeStreakDays } from "./stats";

function attempt(questionId: string, correct: boolean, answeredAt = "2026-01-01T00:00:00.000Z"): AttemptRecord {
  return { questionId, score: correct ? 100 : 0, correct, selfGraded: false, answeredAt };
}

/** Local-time datetime ISO string (with offset) built from local components, so tests do not depend on the TZ. */
function local(y: number, m: number, d: number, h = 12, min = 0): string {
  return new Date(y, m - 1, d, h, min).toISOString();
}
const at = (d: number, h = 12, min = 0) => attempt("q", true, local(2026, 12, d, h, min));

describe("computeAccuracyByKeyword", () => {
  const keywordOf = (id: string) => ({ q1: "jwt", q2: "jwt", q3: "oauth" })[id];

  it("aggregates attempts and correct counts per keyword, sorted by keyword id", () => {
    const result = computeAccuracyByKeyword(
      [attempt("q3", true), attempt("q1", true), attempt("q2", false), attempt("q1", false)],
      keywordOf,
    );
    expect(result).toEqual([
      { keywordId: "jwt", attempts: 3, correct: 1 },
      { keywordId: "oauth", attempts: 1, correct: 1 },
    ]);
  });

  it("excludes attempts whose question is unknown", () => {
    expect(computeAccuracyByKeyword([attempt("gone", true)], keywordOf)).toEqual([]);
  });

  it("returns an empty list for no attempts", () => {
    expect(computeAccuracyByKeyword([], keywordOf)).toEqual([]);
  });
});

describe("computeStreakDays", () => {
  const today = local(2026, 12, 9, 15);

  it("counts today and the two previous days as 3", () => {
    expect(computeStreakDays([at(9), at(8), at(7)], today)).toBe(3);
  });

  it("still counts a streak that ended yesterday", () => {
    expect(computeStreakDays([at(8), at(7), at(6)], today)).toBe(3);
  });

  it("resets after a skipped day and counts only the run ending today", () => {
    expect(computeStreakDays([at(9), at(8), at(6), at(5)], today)).toBe(2);
  });

  it("is 0 when the last attempt was before yesterday", () => {
    expect(computeStreakDays([at(7), at(6)], today)).toBe(0);
  });

  it("is 0 without attempts", () => {
    expect(computeStreakDays([], today)).toBe(0);
  });

  it("counts several attempts on one day once", () => {
    expect(computeStreakDays([at(9, 8), at(9, 12), at(9, 20), at(8)], today)).toBe(2);
  });

  it("splits days at local midnight", () => {
    const lateNight = at(8, 23, 59);
    const justAfter = at(9, 0, 0);
    expect(computeStreakDays([lateNight, justAfter], local(2026, 12, 9, 0, 1))).toBe(2);
    expect(computeStreakDays([lateNight], local(2026, 12, 9, 0, 0))).toBe(1);
    expect(computeStreakDays([lateNight], local(2026, 12, 8, 23, 59))).toBe(1);
    expect(computeStreakDays([lateNight], local(2026, 12, 10, 0, 0))).toBe(0);
  });

  it("accepts a date-only today as a local calendar day", () => {
    expect(computeStreakDays([at(9), at(8)], "2026-12-09")).toBe(2);
  });

  it("ignores attempts after today", () => {
    expect(computeStreakDays([at(10), at(9)], today)).toBe(1);
  });

  it("walks back correctly across a month boundary", () => {
    const a = (m: number, d: number) => attempt("q", true, local(2026, m, d));
    expect(computeStreakDays([a(12, 1), a(11, 30), a(11, 29)], local(2026, 12, 1))).toBe(3);
  });
});
