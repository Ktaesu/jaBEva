"use client";

import { useRef, useState } from "react";
import QuestionCard from "@/components/QuestionCard";
import ResultSummary, { type SummaryItem } from "@/components/ResultSummary";
import { submitAnswer, type AnswerInput, type AnswerResult, type Question } from "@/lib/api";
import type { RecordStore, WrongNote } from "@/lib/records";
import { applyAnswer } from "@/lib/records/wrong-note";

export interface Session {
  questions: Question[];
  store: RecordStore;
  notes: Map<string, WrongNote>;
}

interface Props {
  mode: "learn" | "review";
  session: Session;
  backHref: string;
  backLabel: string;
  onRetry: () => void;
}

/** Plays a prepared question list one by one, persisting attempts and wrong notes per `mode`. */
export default function SessionPlayer({ mode, session, backHref, backLabel, onRetry }: Props) {
  const { questions, store, notes } = session;
  const [index, setIndex] = useState(0);
  const [items, setItems] = useState<SummaryItem[]>([]);
  const lastResult = useRef<AnswerResult | null>(null);

  if (index >= questions.length) {
    return (
      <ResultSummary
        items={items}
        backHref={backHref}
        backLabel={backLabel}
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
    } catch {
      // persistence problems must not block the learning flow
    }
    try {
      const note = applyAnswer(notes.get(question.id), result.correct, mode, now, question.id);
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
