import Link from "next/link";

export interface SummaryItem {
  questionId: string;
  body: string;
  correct: boolean;
}

interface Props {
  items: SummaryItem[];
  keywordId: string;
  persistent: boolean;
  onRetry: () => void;
}

export default function ResultSummary({ items, keywordId, persistent, onRetry }: Props) {
  const correctCount = items.filter((i) => i.correct).length;
  const score = items.length === 0 ? 0 : Math.round((correctCount / items.length) * 100);
  return (
    <section className="card" aria-label="풀이 결과">
      <h2>
        {score}점 ({correctCount}/{items.length})
      </h2>
      {!persistent && <p className="notice">이 기기에서는 기록이 저장되지 않습니다</p>}
      <ul className="summary-list">
        {items.map((i) => (
          <li key={i.questionId} data-correct={i.correct}>
            <span aria-label={i.correct ? "정답" : "오답"}>{i.correct ? "O" : "X"}</span> {i.body}
          </li>
        ))}
      </ul>
      <div className="actions">
        <button type="button" className="primary" onClick={onRetry}>
          다시 풀기
        </button>
        <Link className="secondary" href={`/keyword/${encodeURIComponent(keywordId)}`}>
          키워드로 돌아가기
        </Link>
      </div>
    </section>
  );
}
