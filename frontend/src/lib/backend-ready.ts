export class BackendUnavailableError extends Error {
  constructor(message = "백엔드 서버에 연결할 수 없습니다.") {
    super(message);
    this.name = "BackendUnavailableError";
  }
}

export interface WaitForBackendOptions {
  fetchFn?: typeof fetch;
  /** Total time to keep trying before giving up. */
  timeoutMs?: number;
  /** Pause between failed attempts. */
  intervalMs?: number;
  /** Abort a single hung request after this long. */
  attemptTimeoutMs?: number;
}

const sleep = (ms: number) => new Promise<void>((resolve) => setTimeout(resolve, ms));

async function healthOk(fetchFn: typeof fetch, timeoutMs: number): Promise<boolean> {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  try {
    const res = await fetchFn("/api/health", { signal: controller.signal, cache: "no-store" });
    if (res.status !== 200) return false;
    const body: unknown = await res.json();
    return (body as { status?: unknown } | null)?.status === "ok";
  } catch {
    return false;
  } finally {
    clearTimeout(timer);
  }
}

/** Polls /api/health until it answers 200 with {"status":"ok"} (cold-start wake-up); throws BackendUnavailableError on timeout. */
export async function waitForBackend(options: WaitForBackendOptions = {}): Promise<void> {
  const {
    fetchFn = (...args) => fetch(...args),
    timeoutMs = 150_000,
    intervalMs = 3_000,
    attemptTimeoutMs = 10_000,
  } = options;
  const deadline = Date.now() + timeoutMs;

  for (;;) {
    const remaining = deadline - Date.now();
    if (remaining <= 0) throw new BackendUnavailableError();
    if (await healthOk(fetchFn, Math.min(attemptTimeoutMs, remaining))) return;
    const left = deadline - Date.now();
    if (left <= 0) throw new BackendUnavailableError();
    await sleep(Math.min(intervalMs, left));
  }
}
