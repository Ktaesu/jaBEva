import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { BackendUnavailableError, waitForBackend } from "./backend-ready";

const ok = () => new Response('{"status":"ok"}', { status: 200 });

describe("waitForBackend", () => {
  beforeEach(() => {
    vi.useFakeTimers();
  });
  afterEach(() => {
    vi.useRealTimers();
  });

  it("resolves after the first two attempts fail", async () => {
    const fetchFn = vi
      .fn<typeof fetch>()
      .mockRejectedValueOnce(new TypeError("down"))
      .mockResolvedValueOnce(new Response("", { status: 503 }))
      .mockResolvedValue(ok());

    const p = waitForBackend({ fetchFn });
    await vi.advanceTimersByTimeAsync(6000);
    await expect(p).resolves.toBeUndefined();
    expect(fetchFn).toHaveBeenCalledTimes(3);
    expect(fetchFn.mock.calls[0][0]).toBe("/api/health");
  });

  it("rejects with BackendUnavailableError after timeoutMs", async () => {
    const fetchFn = vi.fn<typeof fetch>().mockRejectedValue(new TypeError("down"));

    const p = waitForBackend({ fetchFn, timeoutMs: 10000, intervalMs: 3000 });
    const assertion = expect(p).rejects.toBeInstanceOf(BackendUnavailableError);
    await vi.advanceTimersByTimeAsync(10000);
    await assertion;
    expect(fetchFn.mock.calls.length).toBeGreaterThan(1);
  });

  it("resolves when the first request answers late", async () => {
    const fetchFn = vi.fn<typeof fetch>().mockImplementation(
      () => new Promise((resolve) => setTimeout(() => resolve(ok()), 5000)),
    );

    const p = waitForBackend({ fetchFn });
    await vi.advanceTimersByTimeAsync(5000);
    await expect(p).resolves.toBeUndefined();
    expect(fetchFn).toHaveBeenCalledTimes(1);
  });

  it("aborts a hung attempt and retries", async () => {
    let calls = 0;
    const fetchFn = vi.fn<typeof fetch>().mockImplementation((_url, init) => {
      calls += 1;
      if (calls > 1) return Promise.resolve(ok());
      return new Promise((_resolve, reject) => {
        init?.signal?.addEventListener("abort", () =>
          reject(new DOMException("aborted", "AbortError")),
        );
      });
    });

    const p = waitForBackend({ fetchFn, attemptTimeoutMs: 10000 });
    await vi.advanceTimersByTimeAsync(13000);
    await expect(p).resolves.toBeUndefined();
    expect(fetchFn).toHaveBeenCalledTimes(2);
  });
});

describe("waitForBackend body check", () => {
  beforeEach(() => {
    vi.useFakeTimers();
  });
  afterEach(() => {
    vi.useRealTimers();
  });

  it("does not accept a 200 whose body lacks status ok", async () => {
    const fetchFn = vi
      .fn<typeof fetch>()
      .mockResolvedValueOnce(new Response("<html>waking</html>", { status: 200 }))
      .mockResolvedValueOnce(new Response('{"status":"down"}', { status: 200 }))
      .mockResolvedValue(ok());
    const p = waitForBackend({ fetchFn });
    await vi.advanceTimersByTimeAsync(6000);
    await expect(p).resolves.toBeUndefined();
    expect(fetchFn).toHaveBeenCalledTimes(3);
  });
});

describe("waitForBackend default timeout", () => {
  beforeEach(() => {
    vi.useFakeTimers();
  });
  afterEach(() => {
    vi.useRealTimers();
  });

  it("keeps trying for 150s (measured cold start was 116s) and then gives up", async () => {
    const fetchFn = vi.fn<typeof fetch>().mockRejectedValue(new TypeError("down"));
    let settled = false;
    const p = waitForBackend({ fetchFn });
    const assertion = expect(p).rejects.toBeInstanceOf(BackendUnavailableError);
    void p.catch(() => {
      settled = true;
    });

    await vi.advanceTimersByTimeAsync(149_000);
    expect(settled).toBe(false);
    await vi.advanceTimersByTimeAsync(1_000);
    await assertion;
  });
});
