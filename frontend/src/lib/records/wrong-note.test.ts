import { describe, expect, it } from 'vitest';
import type { WrongNote } from './types';
import { activeWrongNotes, applyAnswer } from './wrong-note';

const T0 = '2026-12-01T00:00:00.000Z';
const T1 = '2026-12-02T00:00:00.000Z';
const T2 = '2026-12-03T00:00:00.000Z';

function deepFreeze<T>(o: T): T {
  if (o && typeof o === 'object') {
    Object.values(o).forEach(deepFreeze);
    Object.freeze(o);
  }
  return o;
}

const open = (streak = 0): WrongNote =>
  deepFreeze({ questionId: 'q1', correctStreak: streak, addedAt: T0 });

describe('applyAnswer', () => {
  it('learn wrong, no note: registers new note', () => {
    expect(applyAnswer(undefined, false, 'learn', T1, 'q1')).toEqual({
      questionId: 'q1',
      correctStreak: 0,
      addedAt: T1,
    });
  });

  it('learn correct, no note: undefined', () => {
    expect(applyAnswer(undefined, true, 'learn', T1, 'q1')).toBeUndefined();
  });

  it('learn correct, existing note: unchanged', () => {
    const n = open(1);
    expect(applyAnswer(n, true, 'learn', T1, 'q1')).toEqual(n);
  });

  it('learn wrong, open note: streak 0, keeps addedAt', () => {
    expect(applyAnswer(open(1), false, 'learn', T1, 'q1')).toEqual({
      questionId: 'q1',
      correctStreak: 0,
      addedAt: T0,
    });
  });

  it('learn wrong, resolved note: re-opens', () => {
    const resolved = deepFreeze({
      questionId: 'q1',
      correctStreak: 2,
      addedAt: T0,
      resolvedAt: T1,
    });
    const r = applyAnswer(resolved, false, 'learn', T2, 'q1')!;
    expect(r).toEqual({ questionId: 'q1', correctStreak: 0, addedAt: T2 });
    expect('resolvedAt' in r).toBe(false);
  });

  it('review correct once: streak 1, unresolved', () => {
    const r = applyAnswer(open(), true, 'review', T1, 'q1')!;
    expect(r.correctStreak).toBe(1);
    expect(r.resolvedAt).toBeUndefined();
  });

  it('review correct twice in a row: resolved', () => {
    const first = applyAnswer(open(), true, 'review', T1, 'q1')!;
    const second = applyAnswer(first, true, 'review', T2, 'q1')!;
    expect(second.correctStreak).toBe(2);
    expect(second.resolvedAt).toBe(T2);
  });

  it('review wrong: streak back to 0, open', () => {
    const r = applyAnswer(open(1), false, 'review', T1, 'q1')!;
    expect(r.correctStreak).toBe(0);
    expect('resolvedAt' in r).toBe(false);
  });

  it('review with no note: undefined', () => {
    expect(applyAnswer(undefined, true, 'review', T1, 'q1')).toBeUndefined();
    expect(applyAnswer(undefined, false, 'review', T1, 'q1')).toBeUndefined();
  });
});

describe('activeWrongNotes', () => {
  const a: WrongNote = { questionId: 'a', correctStreak: 0, addedAt: T0 };
  const b: WrongNote = { questionId: 'b', correctStreak: 2, addedAt: T0, resolvedAt: T1 };
  const c: WrongNote = { questionId: 'c', correctStreak: 1, addedAt: T0 };
  const notes = deepFreeze([a, b, c]);

  it('excludes resolved notes, keeps order', () => {
    expect(activeWrongNotes(notes)).toEqual([a, c]);
  });

  it('excludes ids not in activeIds', () => {
    expect(activeWrongNotes(notes, new Set(['b', 'c']))).toEqual([c]);
  });
});
