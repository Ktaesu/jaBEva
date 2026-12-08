import type { RecordStore } from "./store";
import type { AttemptRecord, RecordsV1, WrongNote } from "./types";

export class MemoryRecordStore implements RecordStore {
  readonly persistent = false;
  private attempts: AttemptRecord[] = [];
  private wrongNotes = new Map<string, WrongNote>();

  async load(): Promise<RecordsV1> {
    return {
      schemaVersion: 1,
      attempts: this.attempts.map((a) => ({ ...a })),
      wrongNotes: [...this.wrongNotes.values()].map((w) => ({ ...w })),
    };
  }

  async addAttempt(a: AttemptRecord): Promise<void> {
    this.attempts.push({ ...a });
  }

  async saveWrongNote(w: WrongNote): Promise<void> {
    this.wrongNotes.set(w.questionId, { ...w });
  }
}
