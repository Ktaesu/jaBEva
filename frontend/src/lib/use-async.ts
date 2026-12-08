"use client";

import { useCallback, useEffect, useRef, useState } from "react";

type Settled<T> = { token: number; data?: T; failed?: boolean };

/** Runs `load` on mount / when `deps` key changes / on reload(); any thrown error becomes `failed`. */
export function useAsync<T>(load: () => Promise<T>, key: string) {
  const [attempt, setAttempt] = useState(0);
  const [settled, setSettled] = useState<Settled<T> | null>(null);
  const loadRef = useRef(load);
  useEffect(() => {
    loadRef.current = load;
  });
  const token = `${key}#${attempt}`;
  const tokenRef = useRef(token);

  useEffect(() => {
    tokenRef.current = token;
    let cancelled = false;
    loadRef
      .current()
      .then((data) => !cancelled && setSettled({ token: hash(token), data }))
      .catch(() => !cancelled && setSettled({ token: hash(token), failed: true }));
    return () => {
      cancelled = true;
    };
  }, [token]);

  const reload = useCallback(() => setAttempt((n) => n + 1), []);
  const current = settled && settled.token === hash(token) ? settled : null;
  return {
    loading: current === null,
    failed: current?.failed === true,
    data: current?.data,
    reload,
  };
}

function hash(s: string): number {
  let h = 0;
  for (let i = 0; i < s.length; i++) h = (h * 31 + s.charCodeAt(i)) | 0;
  return h;
}
