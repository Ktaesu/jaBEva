"use client";

import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { useState } from "react";
import { LoadError, Loading } from "@/components/LoadStatus";
import SessionPlayer, { type Session } from "@/components/SessionPlayer";
import { getQuestions } from "@/lib/api";
import { createRecordStore } from "@/lib/records";
import { buildSession } from "@/lib/session";
import { useAsync } from "@/lib/use-async";

type Playable = "BASIC" | "INTERMEDIATE";

async function startSession(keywordId: string, level: Playable): Promise<Session> {
  const [raw, store] = await Promise.all([getQuestions(keywordId, level), createRecordStore()]);
  const { wrongNotes } = await store.load();
  return {
    // ESSAY cannot be answered in M1 (backend answers 400), so never offer it.
    questions: buildSession(raw.filter((q) => q.type !== "ESSAY")),
    store,
    notes: new Map(wrongNotes.map((n) => [n.questionId, n])),
  };
}

export default function QuizSession() {
  const search = useSearchParams();
  const keywordId = search.get("keyword");
  const level = search.get("level");
  if (!keywordId || (level !== "BASIC" && level !== "INTERMEDIATE")) {
    return (
      <>
        <p className="error">잘못된 접근입니다.</p>
        <Link href="/">목록으로</Link>
      </>
    );
  }
  return <Runner keywordId={keywordId} level={level} />;
}

function Runner({ keywordId, level }: { keywordId: string; level: Playable }) {
  const [round, setRound] = useState(0);
  const { data, loading, failed, reload } = useAsync(
    () => startSession(keywordId, level),
    `${keywordId}/${level}/${round}`,
  );
  if (failed) return <LoadError onRetry={reload} />;
  if (loading || !data) return <Loading />;
  if (data.questions.length === 0) {
    return (
      <>
        <p className="muted">풀 수 있는 문제가 없습니다</p>
        <Link href={`/keyword/${encodeURIComponent(keywordId)}`}>키워드로 돌아가기</Link>
      </>
    );
  }
  return (
    <SessionPlayer
      key={round}
      mode="learn"
      session={data}
      backHref={`/keyword/${encodeURIComponent(keywordId)}`}
      backLabel="키워드로 돌아가기"
      onRetry={() => setRound((n) => n + 1)}
    />
  );
}
