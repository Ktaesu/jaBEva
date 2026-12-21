/**
 * Summarize essay-grading variance per (questionId, label) group.
 *
 * Only samples graded by the AI (mode === 'AI') count: self-grading fallbacks
 * (quota, timeout, error, ...) say nothing about the model's consistency, so
 * they are excluded from aiCount, range and flipped.
 *
 * status:
 *   insufficient - fewer than 3 AI samples (cannot judge variance)
 *   over         - range > 10 points, or the pass/fail verdict flips at passScore
 *   ok           - otherwise
 */
export const MIN_AI_SAMPLES = 3;
export const MAX_RANGE = 10;

/**
 * @param {{questionId: string, label: 'good'|'weak', mode: 'AI'|'SELF', fallbackReason?: string, score?: number}[]} samples
 * @param {number} passScore scores at or above this count as a pass
 * @returns {{questionId: string, label: string, aiCount: number, range: number, flipped: boolean, status: 'ok'|'over'|'insufficient'}[]}
 */
export function summarize(samples, passScore = 70) {
  const groups = new Map();
  for (const s of samples) {
    const key = `${s.questionId}\u0000${s.label}`;
    if (!groups.has(key)) groups.set(key, { questionId: s.questionId, label: s.label, scores: [] });
    if (s.mode === 'AI' && Number.isFinite(s.score)) groups.get(key).scores.push(s.score);
  }

  return [...groups.values()].map(({ questionId, label, scores }) => {
    const aiCount = scores.length;
    const range = aiCount === 0 ? 0 : Math.max(...scores) - Math.min(...scores);
    const passes = scores.filter((v) => v >= passScore).length;
    const flipped = passes > 0 && passes < aiCount;
    let status = 'ok';
    if (aiCount < MIN_AI_SAMPLES) status = 'insufficient';
    else if (range > MAX_RANGE || flipped) status = 'over';
    return { questionId, label, aiCount, range, flipped, status };
  });
}
