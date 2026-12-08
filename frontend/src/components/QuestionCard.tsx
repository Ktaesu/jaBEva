"use client";

import { useRef, useState, type ReactNode } from "react";
import Markdown from "react-markdown";
import type { AnswerInput, AnswerResult, Question } from "@/lib/api";

/** Choice text is shown inside a <button>, so paragraphs become inline spans. */
const inlineComponents = { p: ({ children }: { children?: ReactNode }) => <span>{children}</span> };

interface Props {
  question: Question;
  onSubmit: (answer: AnswerInput) => Promise<AnswerResult>;
  onNext: () => void;
  isLast?: boolean;
}

export default function QuestionCard({ question, onSubmit, onNext, isLast = false }: Props) {
  const [choiceId, setChoiceId] = useState<string | null>(null);
  const [text, setText] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(false);
  const [result, setResult] = useState<AnswerResult | null>(null);
  const lock = useRef(false);

  const isChoice = question.type === "CHOICE";
  const trimmed = text.trim();
  const ready = isChoice ? choiceId !== null : trimmed.length > 0;
  const answered = result !== null;

  async function submit() {
    if (lock.current || !ready || answered) return;
    lock.current = true;
    setSubmitting(true);
    setError(false);
    try {
      const answer: AnswerInput = isChoice ? { choiceId: choiceId! } : { text: trimmed };
      setResult(await onSubmit(answer));
    } catch {
      setError(true);
    } finally {
      lock.current = false;
      setSubmitting(false);
    }
  }

  function choiceState(id: string): "correct" | "wrong" | "selected" | undefined {
    if (result) {
      if (id === result.correctChoiceId) return "correct";
      if (id === choiceId) return "wrong";
      return undefined;
    }
    return id === choiceId ? "selected" : undefined;
  }

  return (
    <section className="card" aria-label="문제">
      <div className="question-body">
        <Markdown>{question.body}</Markdown>
      </div>

      {isChoice ? (
        <div role="radiogroup" aria-label="선택지" className="choices">
          {(question.choices ?? []).map((c) => (
            <button
              key={c.id}
              type="button"
              role="radio"
              aria-checked={choiceId === c.id}
              className="choice"
              data-state={choiceState(c.id)}
              disabled={submitting || answered}
              onClick={() => setChoiceId(c.id)}
            >
              <Markdown components={inlineComponents}>{c.text}</Markdown>
            </button>
          ))}
        </div>
      ) : (
        <input
          className="short-input"
          aria-label="정답 입력"
          type="text"
          maxLength={200}
          value={text}
          disabled={submitting || answered}
          onChange={(e) => setText(e.target.value)}
          onKeyDown={(e) => {
            if (e.key === "Enter") void submit();
          }}
        />
      )}

      {!answered && (
        <button
          type="button"
          className="primary"
          disabled={!ready || submitting}
          onClick={() => void submit()}
        >
          {submitting ? "제출 중…" : "제출"}
        </button>
      )}

      {error && (
        <p role="alert" className="error">
          제출하지 못했습니다. 네트워크를 확인하고 다시 시도해 주세요.
        </p>
      )}

      {result && (
        <div className="result" data-correct={result.correct} aria-live="polite">
          <strong>{result.correct ? "정답입니다" : "오답입니다"}</strong>
          {!isChoice && result.acceptedAnswers && result.acceptedAnswers.length > 0 && (
            <p className="accepted">정답: {result.acceptedAnswers.join(", ")}</p>
          )}
          <div className="explanation">
            <Markdown>{result.explanation}</Markdown>
          </div>
          <button type="button" className="primary" onClick={onNext}>
            {isLast ? "결과 보기" : "다음"}
          </button>
        </div>
      )}
    </section>
  );
}
