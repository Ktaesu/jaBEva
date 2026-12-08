import { Suspense } from "react";
import QuizSession from "./QuizSession";

export default function QuizPage() {
  return (
    <Suspense fallback={<p className="muted">불러오는 중…</p>}>
      <QuizSession />
    </Suspense>
  );
}
