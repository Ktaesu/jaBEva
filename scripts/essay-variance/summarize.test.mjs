import { test } from 'node:test';
import assert from 'node:assert/strict';
import { summarize } from './summarize.mjs';

const ai = (questionId, label, score) => ({ questionId, label, mode: 'AI', score });
const self = (questionId, label, fallbackReason = 'quota') => ({ questionId, label, mode: 'SELF', fallbackReason });

test('ignores fallback samples', () => {
  const [s] = summarize([
    ai('q1', 'good', 80), ai('q1', 'good', 82), ai('q1', 'good', 85),
    self('q1', 'good'), self('q1', 'good', 'timeout'),
  ]);
  assert.equal(s.aiCount, 3);
  assert.equal(s.range, 5);
  assert.equal(s.status, 'ok');
});

test('marks insufficient when fewer than three AI samples', () => {
  const [s] = summarize([ai('q1', 'good', 80), ai('q1', 'good', 82), self('q1', 'good')]);
  assert.equal(s.aiCount, 2);
  assert.equal(s.status, 'insufficient');
});

test('flags range over ten', () => {
  const [s] = summarize([ai('q1', 'weak', 60), ai('q1', 'weak', 75), ai('q1', 'weak', 90)]);
  assert.equal(s.range, 30);
  assert.equal(s.status, 'over');
});

test('flags pass/fail flip even within ten points', () => {
  const [s] = summarize([ai('q1', 'good', 68), ai('q1', 'good', 72), ai('q1', 'good', 70)]);
  assert.equal(s.range, 4);
  assert.equal(s.flipped, true);
  assert.equal(s.status, 'over');
});

test('groups by question and label', () => {
  const result = summarize([
    ai('q1', 'good', 90), ai('q1', 'good', 91), ai('q1', 'good', 92),
    ai('q1', 'weak', 20), ai('q1', 'weak', 22), ai('q1', 'weak', 25),
    ai('q2', 'good', 85), ai('q2', 'good', 86), ai('q2', 'good', 87),
  ]);
  assert.equal(result.length, 3);
  const keys = result.map((r) => `${r.questionId}/${r.label}`).sort();
  assert.deepEqual(keys, ['q1/good', 'q1/weak', 'q2/good']);
  assert.ok(result.every((r) => r.status === 'ok' && r.flipped === false));
});

// Review Focus 5: a group whose AI samples are all missing must not look like a pass.
test('group with only fallback samples is insufficient with zero range', () => {
  const [s] = summarize([self('q1', 'good'), self('q1', 'good'), self('q1', 'good')]);
  assert.equal(s.aiCount, 0);
  assert.equal(s.range, 0);
  assert.equal(s.flipped, false);
  assert.equal(s.status, 'insufficient');
});

test('respects a custom pass score', () => {
  const [s] = summarize([ai('q1', 'good', 78), ai('q1', 'good', 80), ai('q1', 'good', 82)], 80);
  assert.equal(s.flipped, true);
  assert.equal(s.status, 'over');
});
