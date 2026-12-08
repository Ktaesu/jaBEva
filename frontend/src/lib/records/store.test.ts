import { IDBFactory, IDBKeyRange } from "fake-indexeddb";
import { describe, expect, it } from "vitest";
import { IndexedDbRecordStore } from "./indexeddb-store";
import { MemoryRecordStore } from "./memory-store";
import { createRecordStore, type RecordStore } from "./store";
import type { AttemptRecord, WrongNote } from "./types";

const attempt = (questionId: string, correct = true): AttemptRecord => ({
  questionId,
  score: correct ? 1 : 0,
  correct,
  selfGraded: false,
  answeredAt: "2026-12-09T00:00:00.000Z",
});

const note = (questionId: string, correctStreak: number): WrongNote => ({
  questionId,
  correctStreak,
  addedAt: "2026-12-09T00:00:00.000Z",
});

const implementations: [string, () => Promise<RecordStore>][] = [
  ["MemoryRecordStore", async () => new MemoryRecordStore()],
  [
    "IndexedDbRecordStore",
    () =>
      IndexedDbRecordStore.open({
        dbName: `contract-${Math.random()}`,
        indexedDB: new IDBFactory(),
        IDBKeyRange,
      }),
  ],
];

describe.each(implementations)("RecordStore contract: %s", (_name, make) => {
  it("returns the exact empty shape for a new store", async () => {
    expect(await (await make()).load()).toEqual({
      schemaVersion: 1,
      attempts: [],
      wrongNotes: [],
    });
  });

  it("appends attempts in order without exposing internal ids", async () => {
    const store = await make();
    await store.addAttempt(attempt("q1"));
    await store.addAttempt(attempt("q1", false));
    await store.addAttempt(attempt("q2"));
    const { attempts } = await store.load();
    expect(attempts).toEqual([attempt("q1"), attempt("q1", false), attempt("q2")]);
    expect(Object.keys(attempts[0]).sort()).toEqual([
      "answeredAt",
      "correct",
      "questionId",
      "score",
      "selfGraded",
    ]);
  });

  it("upserts wrong notes by questionId", async () => {
    const store = await make();
    await store.saveWrongNote(note("q1", 0));
    await store.saveWrongNote(note("q2", 1));
    await store.saveWrongNote({ ...note("q1", 2), resolvedAt: "2026-12-10T00:00:00.000Z" });
    const { wrongNotes } = await store.load();
    expect(wrongNotes).toHaveLength(2);
    expect(wrongNotes.find((w) => w.questionId === "q1")).toEqual({
      ...note("q1", 2),
      resolvedAt: "2026-12-10T00:00:00.000Z",
    });
  });

  it("returns copies so callers cannot mutate stored state", async () => {
    const store = await make();
    await store.addAttempt(attempt("q1"));
    await store.saveWrongNote(note("q1", 0));
    const first = await store.load();
    first.attempts.push(attempt("hacked"));
    first.attempts[0].correct = false;
    first.wrongNotes[0].correctStreak = 99;
    first.wrongNotes.length = 0;
    const second = await store.load();
    expect(second.attempts).toEqual([attempt("q1")]);
    expect(second.wrongNotes).toEqual([note("q1", 0)]);
  });

  it("does not alias objects passed in", async () => {
    const store = await make();
    const a = attempt("q1");
    const w = note("q1", 0);
    await store.addAttempt(a);
    await store.saveWrongNote(w);
    a.correct = false;
    w.correctStreak = 5;
    const loaded = await store.load();
    expect(loaded.attempts[0].correct).toBe(true);
    expect(loaded.wrongNotes[0].correctStreak).toBe(0);
  });
});

describe("IndexedDbRecordStore persistence", () => {
  it("is persistent and survives re-opening the same database", async () => {
    const options = { dbName: "persist", indexedDB: new IDBFactory(), IDBKeyRange };
    const first = await IndexedDbRecordStore.open(options);
    expect(first.persistent).toBe(true);
    await first.addAttempt(attempt("q1"));
    await first.saveWrongNote(note("q1", 1));
    first.close();

    const second = await IndexedDbRecordStore.open(options);
    expect(await second.load()).toEqual({
      schemaVersion: 1,
      attempts: [attempt("q1")],
      wrongNotes: [note("q1", 1)],
    });
    second.close();
  });
});

describe("createRecordStore", () => {
  it("returns a persistent IndexedDB store when available", async () => {
    const store = await createRecordStore({
      dbName: "factory-ok",
      indexedDB: new IDBFactory(),
      IDBKeyRange,
    });
    expect(store.persistent).toBe(true);
    await store.addAttempt(attempt("q1"));
    expect((await store.load()).attempts).toEqual([attempt("q1")]);
  });

  it("falls back to memory when opening IndexedDB throws", async () => {
    const broken = {
      open: () => {
        throw new Error("blocked");
      },
    } as unknown as IDBFactory;
    const store = await createRecordStore({ indexedDB: broken, IDBKeyRange });
    expect(store.persistent).toBe(false);
    await store.addAttempt(attempt("q1"));
    await store.saveWrongNote(note("q1", 0));
    expect(await store.load()).toEqual({
      schemaVersion: 1,
      attempts: [attempt("q1")],
      wrongNotes: [note("q1", 0)],
    });
  });

  it("falls back to memory when IndexedDB is unavailable (SSR / null)", async () => {
    const store = await createRecordStore({ indexedDB: null });
    expect(store.persistent).toBe(false);
  });
});
