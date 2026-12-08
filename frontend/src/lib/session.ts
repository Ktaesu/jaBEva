import type { Question } from "./api";
import type { AttemptRecord } from "./records";

function shuffled<T>(items: readonly T[], rng: () => number): T[] {
  const a = items.slice();
  for (let i = a.length - 1; i > 0; i--) {
    const j = Math.floor(rng() * (i + 1));
    [a[i], a[j]] = [a[j], a[i]];
  }
  return a;
}

/** New questions in random order, with CHOICE options shuffled too (ids kept). Input is untouched. */
export function buildSession(questions: Question[], rng: () => number = Math.random): Question[] {
  return shuffled(questions, rng).map((q) => ({
    ...q,
    choices: q.choices ? shuffled(q.choices, rng).map((c) => ({ ...c })) : q.choices,
  }));
}

/** A level counts as done when at least one of its questions has a recorded attempt. */
export function hasAttemptFor(questionIds: string[], attempts: AttemptRecord[]): boolean {
  const ids = new Set(questionIds);
  return attempts.some((a) => ids.has(a.questionId));
}
