#!/usr/bin/env node
/**
 * Essay-grading variance measurement (local use only).
 *
 *   node scripts/essay-variance/run.mjs --base-url http://localhost:8081 \
 *     --answers scripts/essay-variance/answers.json --repeat 3 --rpm 12 --out <path>.json
 *
 * Sends each synthetic answer `--repeat` times to POST {base}/api/questions/{id}/essay
 * with mode AI, spaced at least 60000/rpm ms apart, then prints a summary table.
 * Every call can consume the free Gemini quota, so use --dry-run first to see the call count.
 * Answer text and API keys are never printed or written to --out.
 */
import { readFileSync, writeFileSync } from 'node:fs';
import { summarize } from './summarize.mjs';

const MAX_TEXT_LENGTH = 2000;

function parseArgs(argv) {
  const opts = { repeat: 3, rpm: 12 };
  for (let i = 0; i < argv.length; i++) {
    const arg = argv[i];
    if (arg === '--dry-run') { opts.dryRun = true; continue; }
    const value = argv[++i];
    if (value === undefined) throw new Error(`missing value for ${arg}`);
    if (arg === '--base-url') opts.baseUrl = value.replace(/\/+$/, '');
    else if (arg === '--answers') opts.answers = value;
    else if (arg === '--repeat') opts.repeat = Number(value);
    else if (arg === '--rpm') opts.rpm = Number(value);
    else if (arg === '--out') opts.out = value;
    else throw new Error(`unknown option ${arg}`);
  }
  if (!opts.answers) throw new Error('--answers is required');
  if (!opts.dryRun && !opts.baseUrl) throw new Error('--base-url is required (or use --dry-run)');
  if (!Number.isInteger(opts.repeat) || opts.repeat < 1) throw new Error('--repeat must be a positive integer');
  if (!(opts.rpm > 0)) throw new Error('--rpm must be greater than 0');
  return opts;
}

function loadAnswers(path) {
  const answers = JSON.parse(readFileSync(path, 'utf8'));
  if (!Array.isArray(answers) || answers.length === 0) throw new Error('answers file must be a non-empty array');
  answers.forEach((a, i) => {
    if (typeof a.questionId !== 'string' || !a.questionId) throw new Error(`answers[${i}]: questionId required`);
    if (a.label !== 'good' && a.label !== 'weak') throw new Error(`answers[${i}]: label must be good or weak`);
    if (typeof a.text !== 'string' || !a.text.trim()) throw new Error(`answers[${i}]: text required`);
    if (a.text.length > MAX_TEXT_LENGTH) throw new Error(`answers[${i}]: text over ${MAX_TEXT_LENGTH} chars`);
  });
  return answers;
}

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

async function gradeOnce(baseUrl, answer) {
  const base = { questionId: answer.questionId, label: answer.label };
  try {
    const res = await fetch(`${baseUrl}/api/questions/${encodeURIComponent(answer.questionId)}/essay`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ text: answer.text, mode: 'AI' }),
      signal: AbortSignal.timeout(60_000),
    });
    if (!res.ok) return { ...base, mode: 'SELF', fallbackReason: `http-${res.status}` };
    const body = await res.json();
    return { ...base, mode: body.mode, fallbackReason: body.fallbackReason, score: body.score };
  } catch {
    return { ...base, mode: 'SELF', fallbackReason: 'network' };
  }
}

function printTable(summary) {
  const rows = summary.map((s) => [s.questionId, s.label, s.aiCount, s.range, s.flipped ? 'yes' : 'no', s.status]);
  const header = ['questionId', 'label', 'aiCount', 'range', 'flipped', 'status'];
  const widths = header.map((h, i) => Math.max(h.length, ...rows.map((r) => String(r[i]).length)));
  const line = (cells) => cells.map((c, i) => String(c).padEnd(widths[i])).join('  ');
  console.log(line(header));
  console.log(widths.map((w) => '-'.repeat(w)).join('  '));
  rows.forEach((r) => console.log(line(r)));
}

async function main() {
  const opts = parseArgs(process.argv.slice(2));
  const answers = loadAnswers(opts.answers);
  const totalCalls = answers.length * opts.repeat;
  const minutes = ((totalCalls - 1) * 60) / opts.rpm / 60;
  console.log(`${answers.length} answers x ${opts.repeat} repeats = ${totalCalls} calls at ${opts.rpm} rpm (~${minutes.toFixed(1)} min)`);
  if (opts.dryRun) { console.log('dry run: no requests sent'); return; }

  const intervalMs = 60_000 / opts.rpm;
  const samples = [];
  let lastStart = 0;
  for (let round = 0; round < opts.repeat; round++) {
    for (const answer of answers) {
      const wait = lastStart + intervalMs - Date.now();
      if (wait > 0) await sleep(wait);
      lastStart = Date.now();
      const sample = await gradeOnce(opts.baseUrl, answer);
      samples.push(sample);
      console.log(`[${samples.length}/${totalCalls}] ${sample.questionId}/${sample.label} mode=${sample.mode}` +
        (sample.mode === 'AI' ? ` score=${sample.score}` : ` fallback=${sample.fallbackReason}`));
    }
  }

  const summary = summarize(samples);
  console.log('');
  printTable(summary);
  const fallbacks = samples.filter((s) => s.mode !== 'AI').length;
  console.log(`\nfallback samples excluded: ${fallbacks}/${samples.length}`);
  if (opts.out) {
    writeFileSync(opts.out, JSON.stringify({ samples, summary }, null, 2));
    console.log(`wrote ${opts.out}`);
  }
}

main().catch((err) => { console.error(`error: ${err.message}`); process.exit(1); });
