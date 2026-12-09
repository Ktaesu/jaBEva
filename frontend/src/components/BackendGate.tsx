"use client";

import { useCallback, useEffect, useState, type ReactNode } from "react";
import { waitForBackend } from "@/lib/backend-ready";

type Status = "waiting" | "ready" | "failed";

/** After this long the free server is clearly cold-starting; tell the user it can take a while. */
const SLOW_HINT_MS = 40_000;

export default function BackendGate({
  children,
  wait = waitForBackend,
}: {
  children: ReactNode;
  wait?: () => Promise<void>;
}) {
  const [status, setStatus] = useState<Status>("waiting");
  const [attempt, setAttempt] = useState(0);
  const [slow, setSlow] = useState(false);

  useEffect(() => {
    if (status !== "waiting") return;
    const timer = setTimeout(() => setSlow(true), SLOW_HINT_MS);
    return () => clearTimeout(timer);
  }, [status, attempt]);

  useEffect(() => {
    let cancelled = false;
    wait().then(
      () => {
        if (!cancelled) setStatus("ready");
      },
      () => {
        if (!cancelled) setStatus("failed");
      },
    );
    return () => {
      cancelled = true;
    };
  }, [attempt, wait]);

  const retry = useCallback(() => {
    setSlow(false);
    setStatus("waiting");
    setAttempt((n) => n + 1);
  }, []);

  if (status === "ready") return <>{children}</>;

  return (
    <div className="gate" role={status === "failed" ? "alert" : "status"}>
      {status === "waiting" ? (
        <>
          <p>서버를 깨우는 중…</p>
          {slow && <p className="muted">무료 서버라 처음 접속할 때는 최대 2분 정도 걸릴 수 있어요.</p>}
        </>
      ) : (
        <>
          <p>서버가 아직 준비되지 않았습니다. 잠시 후 다시 시도해 주세요.</p>
          <button type="button" onClick={retry}>
            다시 시도
          </button>
        </>
      )}
    </div>
  );
}
