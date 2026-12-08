"use client";

import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { useRef, useState } from "react";
import QuestionCard from "@/components/QuestionCard";
import { LoadError, Loading } from "@/components/LoadStatus";
import ResultSummary, { type SummaryItem } from "@/components/ResultSummary";
import {
  getQuestions,
  submitAnswer,
  type AnswerInput,
  type AnswerResult,
  type Question,
} from "@/lib/api";
import { createRecordStore, type RecordStore, type WrongNote } from "@/lib/records";
import { applyAnswer } from "@/lib/records/wrong-note";
import { buildSession } from "@/lib/session";
import { useAsync } from "@/lib/use-async";

type Playable = "BASIC" | "INTERMEDIATE";

interface Session {
  questions: Question[];
  store: RecordStore;
  notes: Map<string, WrongNote>;
}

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
    <Play
      key={round}
      keywordId={keywordId}
      session={data}
      onRetry={() => setRound((n) => n + 1)}
    />
  );
}

function Play({
  keywordId,
  session,
  onRetry,
}: {
  keywordId: string;
  session: Session;
  onRetry: () => void;
}) {
  const { questions, store, notes } = session;
  const [index, setIndex] = useState(0);
  const [items, setItems] = useState<SummaryItem[]>([]);
  const lastResult = useRef<AnswerResult | null>(null);

  if (index >= questions.length) {
    return (
      <ResultSummary
        items={items}
        keywordId={keywordId}
        persistent={store.persistent}
        onRetry={onRetry}
      />
    );
  }

  const question = questions[index];

  async function handleSubmit(answer: AnswerInput) {
    const result = await submitAnswer(question.id, answer);
    lastResult.current = result;
    return result;
  }

  async function handleNext() {
    const result = lastResult.current;
    if (!result) return;
    // Clear synchronously so a second click during the awaits below is a no-op.
    lastResult.current = null;
    const now = new Date().toISOString();
    try {
      await store.addAttempt({
        questionId: question.id,
        score: result.correct ? 100 : 0,
        correct: result.correct,
        selfGraded: false,
        answeredAt: now,
      });
      const note = applyAnswer(notes.get(question.id), result.correct, "learn", now, question.id);
      if (note) {
        await store.saveWrongNote(note);
        notes.set(question.id, note);
      }
    } catch {
      // persistence problems must not block the learning flow
    }
    setItems((prev) => [
      ...prev,
      { questionId: question.id, body: question.body, correct: result.correct },
    ]);
    setIndex((i) => i + 1);
  }

  return (
    <>
      <p className="muted" aria-live="polite">
        {index + 1} / {questions.length}
      </p>
      <QuestionCard
        key={question.id}
        question={question}
        onSubmit={handleSubmit}
        onNext={() => void handleNext()}
        isLast={index === questions.length - 1}
      />
    </>
  );
}
