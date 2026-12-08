import { IndexedDbRecordStore, type IndexedDbOptions } from "./indexeddb-store";
import { MemoryRecordStore } from "./memory-store";
import type { AttemptRecord, RecordsV1, WrongNote } from "./types";

export interface RecordStore {
  load(): Promise<RecordsV1>;
  addAttempt(a: AttemptRecord): Promise<void>;
  saveWrongNote(w: WrongNote): Promise<void>;
  /** true when records survive a page reload (IndexedDB); false for the in-memory fallback. */
  readonly persistent: boolean;
}

export type CreateRecordStoreOptions = Omit<IndexedDbOptions, "indexedDB"> & {
  /** Override the IndexedDB factory (tests). `null` forces the memory fallback. */
  indexedDB?: IDBFactory | null;
};

/** Opens the IndexedDB store, falling back to memory when it is unavailable. Never throws. */
export async function createRecordStore(
  options: CreateRecordStoreOptions = {},
): Promise<RecordStore> {
  const factory =
    options.indexedDB === undefined
      ? (globalThis as { indexedDB?: IDBFactory }).indexedDB
      : options.indexedDB;
  if (!factory) return new MemoryRecordStore();
  try {
    return await IndexedDbRecordStore.open({ ...options, indexedDB: factory });
  } catch {
    return new MemoryRecordStore();
  }
}

let shared: Promise<RecordStore> | undefined;

/** Shared lazy singleton used by all pages (one IndexedDB connection / one memory fallback per tab). */
export function getRecordStore(): Promise<RecordStore> {
  return (shared ??= createRecordStore());
}

/** Test helper: forget the shared store so the next getRecordStore() creates a fresh one. */
export function resetRecordStoreForTests(): void {
  shared = undefined;
}
