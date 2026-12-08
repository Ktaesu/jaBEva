export function Loading() {
  return <p className="muted">불러오는 중…</p>;
}

export function LoadError({ onRetry }: { onRetry: () => void }) {
  return (
    <div role="alert" className="error-box">
      <p>불러오지 못했습니다. 잠시 후 다시 시도해 주세요.</p>
      <button type="button" className="primary" onClick={onRetry}>
        다시 시도
      </button>
    </div>
  );
}
