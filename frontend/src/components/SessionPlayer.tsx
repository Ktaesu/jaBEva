"use client";

import { useRef, useState } from "react";
import EssayCard, { type EssayOutcome } from "@/components/EssayCard";
import QuestionCard from "@/components/QuestionCard";
import ResultSummary, { type SummaryItem } from "@/components/ResultSummary";
import {
  submitAnswer,
  submitEssay,
  type AnswerInput,
  type AnswerResult,
  type EssayMode,
  type Question,
} from "@/lib/api";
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

  function handleSubmitEssay(text: string, gradeMode: EssayMode) {
    return submitEssay(question.id, text, gradeMode);
  }

  function handleNext() {
    const result = lastResult.current;
    if (!result) return;
    // Clear synchronously so a second click during the awaits in complete() is a no-op.
    lastResult.current = null;
    void complete({ score: result.correct ? 100 : 0, correct: result.correct, selfGraded: false });
  }

  async function complete(outcome: EssayOutcome) {
    const now = new Date().toISOString();
    try {
      await store.addAttempt({
        questionId: question.id,
        score: outcome.score,
        correct: outcome.correct,
        selfGraded: outcome.selfGraded,
        answeredAt: now,
      });
    } catch {
      // persistence problems must not block the learning flow
    }
    try {
      const note = applyAnswer(notes.get(question.id), outcome.correct, mode, now, question.id);
      if (note) {
        await store.saveWrongNote(note);
        notes.set(question.id, note);
      }
    } catch {
      // persistence problems must not block the learning flow
    }
    setItems((prev) => [
      ...prev,
      { questionId: question.id, body: question.body, correct: outcome.correct },
    ]);
    setIndex((i) => i + 1);
  }

  return (
    <>
      <p className="muted" aria-live="polite">
        {index + 1} / {questions.length}
      </p>
      {question.type === "ESSAY" ? (
        <EssayCard
          key={question.id}
          question={question}
          mode={mode}
          onSubmit={handleSubmitEssay}
          onComplete={(outcome) => void complete(outcome)}
          isLast={index === questions.length - 1}
        />
      ) : (
        <QuestionCard
          key={question.id}
          question={question}
          onSubmit={handleSubmit}
          onNext={handleNext}
          isLast={index === questions.length - 1}
        />
      )}
    </>
  );
}
