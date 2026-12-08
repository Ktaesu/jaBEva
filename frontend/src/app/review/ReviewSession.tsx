"use client";

import { useState } from "react";
import { LoadError, Loading } from "@/components/LoadStatus";
import PersistenceBanner from "@/components/PersistenceBanner";
import SessionPlayer, { type Session } from "@/components/SessionPlayer";
import { getQuestionsBatch, type Question } from "@/lib/api";
import { createRecordStore } from "@/lib/records";
import { activeWrongNotes } from "@/lib/records/wrong-note";
import { buildSession } from "@/lib/session";
import { useAsync } from "@/lib/use-async";

const BATCH_LIMIT = 100;

interface Review {
  session: Session;
  /** Wrong notes still visible in the notebook (active and not deactivated server-side). */
  shown: Question[];
}

async function fetchActive(ids: string[]): Promise<Question[]> {
  const chunks: string[][] = [];
  for (let i = 0; i < ids.length; i += BATCH_LIMIT) chunks.push(ids.slice(i, i + BATCH_LIMIT));
  return (await Promise.all(chunks.map(getQuestionsBatch))).flat();
}

async function loadReview(): Promise<Review> {
  const store = await createRecordStore();
  const { wrongNotes } = await store.load();
  const pending = activeWrongNotes(wrongNotes);
  // An empty ids list is a 400 on the backend, so skip the call entirely.
  const found = pending.length === 0 ? [] : await fetchActive(pending.map((n) => n.questionId));
  const visible = activeWrongNotes(wrongNotes, new Set(found.map((q) => q.id)));
  const visibleIds = new Set(visible.map((n) => n.questionId));
  const shown = found.filter((q) => visibleIds.has(q.id));
  return {
    shown,
    session: {
      // ESSAY cannot be answered in M1: it stays in the notebook but is not playable.
      questions: buildSession(shown.filter((q) => q.type !== "ESSAY")),
      store,
      notes: new Map(wrongNotes.map((n) => [n.questionId, n])),
    },
  };
}

export default function ReviewSession() {
  const [round, setRound] = useState(0);
  const [playing, setPlaying] = useState(false);
  const { data, loading, failed, reload } = useAsync(loadReview, `review/${round}`);
  if (failed) return <LoadError onRetry={reload} />;
  if (loading || !data) return <Loading />;

  const { session, shown } = data;
  const banner = <PersistenceBanner persistent={session.store.persistent} />;

  if (playing && session.questions.length > 0) {
    return (
      <>
        {banner}
        <SessionPlayer
          key={round}
          mode="review"
          session={session}
          backHref="/"
          backLabel="학습으로 돌아가기"
          onRetry={() => setRound((n) => n + 1)}
        />
      </>
    );
  }

  return (
    <>
      {banner}
      {shown.length === 0 ? (
        <p className="muted">오답노트가 비었습니다</p>
      ) : (
        <>
          <p>틀린 문제 {shown.length}개</p>
          <ul className="summary-list">
            {shown.map((q) => (
              <li key={q.id}>{q.body}</li>
            ))}
          </ul>
          {session.questions.length > 0 ? (
            <button type="button" className="primary" onClick={() => setPlaying(true)}>
              풀기
            </button>
          ) : (
            <p className="muted">지금 풀 수 있는 문제가 없습니다</p>
          )}
        </>
      )}
    </>
  );
}
