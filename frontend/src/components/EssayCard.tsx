"use client";

import { useRef, useState } from "react";
import Markdown from "react-markdown";
import type { EssayMode, EssayResult, FallbackReason, Question } from "@/lib/api";
import { sumChecked } from "@/lib/essay-score";

const MAX_LENGTH = 2000;

const FALLBACK_MESSAGES: Record<FallbackReason, string> = {
  quota: "오늘 AI 채점 한도를 다 썼어요. 자가 채점으로 전환했어요.",
  timeout: "AI 응답이 늦어 자가 채점으로 전환했어요.",
  error: "AI 채점에 문제가 생겨 자가 채점으로 전환했어요.",
  invalid: "AI 응답을 확인할 수 없어 자가 채점으로 전환했어요.",
  unavailable: "지금은 AI 채점을 쓸 수 없어 자가 채점으로 전환했어요.",
};

export interface EssayOutcome {
  score: number;
  correct: boolean;
  selfGraded: boolean;
}

interface Props {
  question: Question;
  onSubmit: (text: string, mode: EssayMode) => Promise<EssayResult>;
  /** Called once, when the user moves on after seeing the graded result. */
  onComplete: (outcome: EssayOutcome) => void;
  /** In review mode self-grading is the primary action (결정 5). */
  mode?: "learn" | "review";
  isLast?: boolean;
}

export default function EssayCard({ question, onSubmit, onComplete, mode = "learn", isLast = false }: Props) {
  const [text, setText] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(false);
  const [result, setResult] = useState<EssayResult | null>(null);
  const [checked, setChecked] = useState<boolean[]>([]);
  const [finished, setFinished] = useState(false);
  const submitLock = useRef(false);
  const completeLock = useRef(false);

  const trimmed = text.trim();
  const canSubmit = trimmed.length > 0 && !submitting && result === null;
  const reviewing = mode === "review";

  async function submit(gradeMode: EssayMode) {
    if (submitLock.current || trimmed.length === 0 || result !== null) return;
    submitLock.current = true;
    setSubmitting(true);
    setError(false);
    try {
      const res = await onSubmit(trimmed, gradeMode);
      setChecked(res.items.map(() => false));
      setResult(res);
      if (res.mode === "AI") setFinished(true);
    } catch {
      setError(true);
    } finally {
      submitLock.current = false;
      setSubmitting(false);
    }
  }

  const selfScore = result ? sumChecked(result.items, checked) : 0;
  const score = result?.mode === "AI" ? (result.score ?? 0) : selfScore;
  const correct = result ? score >= result.passScore : false;

  function next() {
    if (completeLock.current || !result || !finished) return;
    completeLock.current = true;
    onComplete({ score, correct, selfGraded: result.mode === "SELF" });
  }

  return (
    <section className="card" aria-label="서술형 문제">
      <div className="question-body">
        <Markdown>{question.body}</Markdown>
      </div>

      <textarea
        className="essay-input"
        aria-label="답안 입력"
        maxLength={MAX_LENGTH}
        rows={8}
        value={text}
        disabled={submitting || result !== null}
        onChange={(e) => setText(e.target.value)}
      />
      <p className="muted essay-count">
        {text.length} / {MAX_LENGTH}
      </p>

      {result === null && (
        <div className="essay-actions">
          <div className="essay-action">
            <button
              type="button"
              className={reviewing ? "secondary-btn" : "primary"}
              disabled={!canSubmit}
              onClick={() => void submit("AI")}
            >
              AI 채점
            </button>
            <span className="muted essay-notice">답안이 외부 AI 서비스로 전송됩니다</span>
          </div>
          <div className="essay-action">
            <button
              type="button"
              className={reviewing ? "primary" : "secondary-btn"}
              disabled={!canSubmit}
              onClick={() => void submit("SELF")}
            >
              자가 채점
            </button>
          </div>
        </div>
      )}

      {submitting && (
        <p className="muted" aria-live="polite">
          채점 중…
        </p>
      )}

      {error && (
        <p role="alert" className="error">
          채점하지 못했습니다. 네트워크를 확인하고 다시 시도해 주세요.
        </p>
      )}

      {result && result.mode === "SELF" && result.fallbackReason && (
        <p className="notice">{FALLBACK_MESSAGES[result.fallbackReason]}</p>
      )}

      {result && result.mode === "SELF" && !finished && (
        <div className="essay-self">
          <h3>모범답안</h3>
          <div className="explanation">
            <Markdown>{result.modelAnswer}</Markdown>
          </div>
          <h3>채점 기준</h3>
          <ul className="essay-checklist">
            {result.items.map((item, i) => (
              <li key={item.point}>
                <label>
                  <input
                    type="checkbox"
                    checked={checked[i] ?? false}
                    onChange={(e) =>
                      setChecked((prev) => prev.map((v, j) => (j === i ? e.target.checked : v)))
                    }
                  />{" "}
                  {item.point} ({item.weight}점)
                </label>
              </li>
            ))}
          </ul>
          <p>
            <strong>{selfScore}점</strong>
          </p>
          <button type="button" className="primary" onClick={() => setFinished(true)}>
            채점 완료
          </button>
        </div>
      )}

      {result && finished && (
        <div className="result" data-correct={correct} aria-live="polite">
          <p>
            <strong>{score}점</strong> <strong>{correct ? "합격" : "불합격"}</strong>
          </p>
          {result.mode === "AI" ? (
            <ul className="essay-items">
              {result.items.map((item) => (
                <li key={item.point}>
                  <span>{item.point}</span> <span>{`${item.score ?? 0} / ${item.weight}`}</span>
                  {item.comment && <span className="muted">{item.comment}</span>}
                </li>
              ))}
            </ul>
          ) : (
            <ul className="essay-items">
              {result.items.map((item, i) => (
                <li key={item.point}>
                  <span>{item.point}</span> <span>{checked[i] ? "충족" : "미충족"}</span>
                </li>
              ))}
            </ul>
          )}
          <h3>모범답안</h3>
          <div className="explanation">
            <Markdown>{result.modelAnswer}</Markdown>
          </div>
          <h3>해설</h3>
          <div className="explanation">
            <Markdown>{result.explanation}</Markdown>
          </div>
          <button type="button" className="primary" onClick={next}>
            {isLast ? "결과 보기" : "다음"}
          </button>
        </div>
      )}
    </section>
  );
}
