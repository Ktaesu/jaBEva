import { test } from 'node:test';
import assert from 'node:assert/strict';
import { mkdtempSync, writeFileSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { parseArgs, loadAnswers } from './run.mjs';

const base = ['--answers', 'a.json', '--dry-run'];

test('accepts valid options', () => {
  const o = parseArgs(['--base-url', 'http://localhost:8081/', '--answers', 'a.json', '--repeat', '3', '--rpm', '12', '--out', 'o.json']);
  assert.equal(o.baseUrl, 'http://localhost:8081');
  assert.equal(o.repeat, 3);
  assert.equal(o.rpm, 12);
  assert.equal(o.out, 'o.json');
});

// A value-taking option must never swallow --dry-run, or a dry run would send real (quota-consuming) requests.
test('rejects an option whose value is another known option', () => {
  assert.throws(() => parseArgs(['--base-url', 'http://localhost:8081', '--answers', 'a.json', '--out', '--dry-run']), /missing value for --out/);
  assert.throws(() => parseArgs(['--answers', '--dry-run']), /missing value for --answers/);
});

test('rejects an option with no value at the end', () => {
  assert.throws(() => parseArgs([...base, '--rpm']), /missing value for --rpm/);
});

test('rejects non-finite or too-small --rpm', () => {
  for (const rpm of ['0', '-5', 'abc', 'Infinity', '1e309', '0.000001']) {
    assert.throws(() => parseArgs([...base, '--rpm', rpm]), /--rpm must be/, `rpm=${rpm}`);
  }
});

test('requires --base-url unless dry run', () => {
  assert.throws(() => parseArgs(['--answers', 'a.json']), /--base-url is required/);
});

test('malformed answers JSON error never echoes answer text', () => {
  const dir = mkdtempSync(join(tmpdir(), 'essay-variance-'));
  try {
    const file = join(dir, 'answers.json');
    writeFileSync(file, '[{"questionId":"q","label":"good","text":SYNTHETIC_PRIVATE_ANSWER}]');
    assert.throws(() => loadAnswers(file), (err) => {
      assert.equal(err.message, 'answers file is not valid JSON');
      assert.ok(!err.message.includes('SYNTHETIC'));
      return true;
    });
  } finally {
    rmSync(dir, { recursive: true, force: true });
  }
});

test('rejects answers over 2000 chars and bad labels', () => {
  const dir = mkdtempSync(join(tmpdir(), 'essay-variance-'));
  try {
    const long = join(dir, 'long.json');
    writeFileSync(long, JSON.stringify([{ questionId: 'q', label: 'good', text: 'x'.repeat(2001) }]));
    assert.throws(() => loadAnswers(long), /over 2000 chars/);
    const bad = join(dir, 'bad.json');
    writeFileSync(bad, JSON.stringify([{ questionId: 'q', label: 'great', text: 'ok' }]));
    assert.throws(() => loadAnswers(bad), /label must be good or weak/);
  } finally {
    rmSync(dir, { recursive: true, force: true });
  }
});
