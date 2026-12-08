import type { AttemptRecord } from "./records";

export interface KeywordAccuracy {
  keywordId: string;
  attempts: number;
  correct: number;
}

/** Per-keyword totals, sorted by keyword id. Attempts whose question has no keyword are left out. */
export function computeAccuracyByKeyword(
  attempts: AttemptRecord[],
  keywordOf: (questionId: string) => string | undefined,
): KeywordAccuracy[] {
  const byKeyword = new Map<string, KeywordAccuracy>();
  for (const a of attempts) {
    const keywordId = keywordOf(a.questionId);
    if (keywordId === undefined) continue;
    const entry = byKeyword.get(keywordId) ?? { keywordId, attempts: 0, correct: 0 };
    entry.attempts += 1;
    if (a.correct) entry.correct += 1;
    byKeyword.set(keywordId, entry);
  }
  return [...byKeyword.values()].sort((x, y) => (x.keywordId < y.keywordId ? -1 : x.keywordId > y.keywordId ? 1 : 0));
}

const DATE_ONLY = /^(\d{4})-(\d{2})-(\d{2})$/;

/**
 * Local calendar day as a day number (days since 1970-01-01 of the local Y/M/D, DST-safe via UTC math).
 * A date-only string is read as that local day; any other value goes through `new Date(x)` and uses
 * its local year/month/day.
 */
function dayNumber(value: string): number {
  const m = DATE_ONLY.exec(value);
  const d = m ? new Date(Number(m[1]), Number(m[2]) - 1, Number(m[3])) : new Date(value);
  return Math.floor(Date.UTC(d.getFullYear(), d.getMonth(), d.getDate()) / 86_400_000);
}

/**
 * Consecutive local calendar days with at least one attempt. Counted back from today; when today has
 * no attempt the streak still counts if it reaches yesterday. Attempts after today are ignored.
 */
export function computeStreakDays(attempts: AttemptRecord[], today: string): number {
  const todayNo = dayNumber(today);
  const days = new Set<number>();
  for (const a of attempts) {
    const n = dayNumber(a.answeredAt);
    if (!Number.isNaN(n) && n <= todayNo) days.add(n);
  }
  let cursor = days.has(todayNo) ? todayNo : todayNo - 1;
  let streak = 0;
  while (days.has(cursor)) {
    streak += 1;
    cursor -= 1;
  }
  return streak;
}
