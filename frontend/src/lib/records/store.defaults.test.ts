import "fake-indexeddb/auto";
import { afterEach, describe, expect, it, vi } from "vitest";
import { createRecordStore } from "./store";

afterEach(() => {
  vi.unstubAllGlobals();
});

describe("createRecordStore with default globals", () => {
  it("uses the global IndexedDB and IDBKeyRange when no options are given", async () => {
    const store = await createRecordStore();
    expect(store.persistent).toBe(true);
    const a = {
      questionId: "q1",
      score: 1,
      correct: true,
      selfGraded: false,
      answeredAt: "2026-12-09T00:00:00.000Z",
    };
    await store.addAttempt(a);
    expect((await store.load()).attempts).toEqual([a]);
  });

  it("returns the memory store without throwing when no global indexedDB exists (SSR)", async () => {
    vi.stubGlobal("indexedDB", undefined);
    const store = await createRecordStore();
    expect(store.persistent).toBe(false);
  });
});
