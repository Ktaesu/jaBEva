"use client";

import { LoadError, Loading } from "@/components/LoadStatus";
import PersistenceBanner from "@/components/PersistenceBanner";
import { getCategories, getQuestions } from "@/lib/api";
import { createRecordStore } from "@/lib/records";
import type { AttemptRecord } from "@/lib/records";
import { computeAccuracyByKeyword, computeStreakDays, type KeywordAccuracy } from "@/lib/stats";
import { useAsync } from "@/lib/use-async";

const SOLVABLE_LEVELS = ["BASIC", "INTERMEDIATE"] as const;

interface Breakdown {
  rows: KeywordAccuracy[];
  nameOf: Map<string, string>;
}

interface RecordsData {
  persistent: boolean;
  attempts: AttemptRecord[];
  /** null when the question -> keyword mapping could not be loaded. */
  breakdown: Breakdown | null;
}

/** Attempts only hold question ids, so the keyword of each question comes from the server. */
async function loadBreakdown(attempts: AttemptRecord[]): Promise<Breakdown> {
  const categories = await getCategories();
  const keywords = categories.flatMap((c) => c.keywords);
  const lists = await Promise.all(
    keywords.flatMap((k) =>
      SOLVABLE_LEVELS.map(async (level) => ({ keywordId: k.id, questions: await getQuestions(k.id, level) })),
    ),
  );
  const keywordByQuestion = new Map<string, string>();
  for (const { keywordId, questions } of lists) {
    for (const q of questions) keywordByQuestion.set(q.id, keywordId);
  }
  return {
    rows: computeAccuracyByKeyword(attempts, (id) => keywordByQuestion.get(id)),
    nameOf: new Map(keywords.map((k) => [k.id, k.name])),
  };
}

async function loadRecords(): Promise<RecordsData> {
  const store = await createRecordStore();
  const { attempts } = await store.load();
  let breakdown: Breakdown | null = null;
  if (attempts.length > 0) {
    try {
      breakdown = await loadBreakdown(attempts);
    } catch {
      // totals are still useful without the per-keyword breakdown
    }
  }
  return { persistent: store.persistent, attempts, breakdown };
}

export default function RecordsView() {
  const { data, loading, failed, reload } = useAsync(loadRecords, "records");
  if (failed) return <LoadError onRetry={reload} />;
  if (loading || !data) return <Loading />;

  const { attempts, breakdown } = data;
  const correct = attempts.filter((a) => a.correct).length;
  const streak = computeStreakDays(attempts, new Date().toISOString());

  return (
    <>
      <PersistenceBanner persistent={data.persistent} />
      {attempts.length === 0 ? (
        <p className="muted">아직 풀이 기록이 없습니다</p>
      ) : (
        <>
          <dl className="stats">
            <div>
              <dt>푼 문제</dt>
              <dd>{attempts.length}개</dd>
            </div>
            <div>
              <dt>정답</dt>
              <dd>{correct}개</dd>
            </div>
            <div>
              <dt>연속 학습</dt>
              <dd>{streak}일</dd>
            </div>
          </dl>
          <h2>키워드별 정답률</h2>
          {breakdown === null ? (
            <p className="muted">키워드별 정답률을 지금은 불러올 수 없습니다</p>
          ) : breakdown.rows.length === 0 ? (
            <p className="muted">표시할 키워드 기록이 없습니다</p>
          ) : (
            <ul className="summary-list">
              {breakdown.rows.map((r) => (
                <li key={r.keywordId}>
                  {breakdown.nameOf.get(r.keywordId) ?? r.keywordId}: {Math.round((r.correct / r.attempts) * 100)}% (
                  {r.correct}/{r.attempts})
                </li>
              ))}
            </ul>
          )}
        </>
      )}
    </>
  );
}
