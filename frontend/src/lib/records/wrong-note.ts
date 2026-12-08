import type { WrongNote } from './types';

const RESOLVE_STREAK = 2;

export function applyAnswer(
  note: WrongNote | undefined,
  correct: boolean,
  mode: 'learn' | 'review',
  now: string,
  questionId: string,
): WrongNote | undefined {
  if (mode === 'learn') {
    if (correct) return note ? { ...note } : undefined;
    if (note && note.resolvedAt === undefined) {
      return { questionId: note.questionId, correctStreak: 0, addedAt: note.addedAt };
    }
    return { questionId: note?.questionId ?? questionId, correctStreak: 0, addedAt: now };
  }

  if (!note) return undefined;
  if (!correct) {
    return { questionId: note.questionId, correctStreak: 0, addedAt: note.addedAt };
  }
  const streak = note.correctStreak + 1;
  const next: WrongNote = { ...note, correctStreak: streak };
  if (streak >= RESOLVE_STREAK && next.resolvedAt === undefined) next.resolvedAt = now;
  return next;
}

export function activeWrongNotes(notes: WrongNote[], activeIds?: Set<string>): WrongNote[] {
  return notes.filter(
    (n) => n.resolvedAt === undefined && (!activeIds || activeIds.has(n.questionId)),
  );
}
