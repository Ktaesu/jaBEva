"use client";

import { useCallback, useEffect, useState, type ReactNode } from "react";
import { waitForBackend } from "@/lib/backend-ready";

type Status = "waiting" | "ready" | "failed";

export default function BackendGate({
  children,
  wait = waitForBackend,
}: {
  children: ReactNode;
  wait?: () => Promise<void>;
}) {
  const [status, setStatus] = useState<Status>("waiting");
  const [attempt, setAttempt] = useState(0);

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
    setStatus("waiting");
    setAttempt((n) => n + 1);
  }, []);

  if (status === "ready") return <>{children}</>;

  return (
    <div className="gate" role={status === "failed" ? "alert" : "status"}>
      {status === "waiting" ? (
        <p>서버를 깨우는 중…</p>
      ) : (
        <>
          <p>서버에 연결할 수 없습니다.</p>
          <button type="button" onClick={retry}>
            다시 시도
          </button>
        </>
      )}
    </div>
  );
}
