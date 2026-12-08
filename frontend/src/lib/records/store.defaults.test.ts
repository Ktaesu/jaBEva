import "fake-indexeddb/auto";
import { afterEach, describe, expect, it, vi } from "vitest";
import { createRecordStore, getRecordStore, resetRecordStoreForTests } from "./store";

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

describe("getRecordStore", () => {
  it("returns the same store for every caller", async () => {
    resetRecordStoreForTests();
    const [a, b] = await Promise.all([getRecordStore(), getRecordStore()]);
    expect(a).toBe(b);
    resetRecordStoreForTests();
  });

  it("shares memory-fallback data between callers", async () => {
    vi.stubGlobal("indexedDB", undefined);
    resetRecordStoreForTests();
    const writer = await getRecordStore();
    expect(writer.persistent).toBe(false);
    const a = {
      questionId: "q9",
      score: 0,
      correct: false,
      selfGraded: false,
      answeredAt: "2026-12-09T00:00:00.000Z",
    };
    await writer.addAttempt(a);
    const reader = await getRecordStore();
    expect((await reader.load()).attempts).toEqual([a]);
    resetRecordStoreForTests();
  });
});
