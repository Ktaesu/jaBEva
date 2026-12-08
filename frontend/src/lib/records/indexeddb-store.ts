import Dexie, { type Table } from "dexie";
import type { RecordStore } from "./store";
import type { AttemptRecord, RecordsV1, WrongNote } from "./types";

export type IndexedDbOptions = {
  dbName?: string;
  indexedDB?: IDBFactory;
  IDBKeyRange?: typeof IDBKeyRange;
};

const DEFAULT_DB_NAME = "quiz-records";

type AttemptRow = AttemptRecord & { id?: number };

class RecordsDb extends Dexie {
  attempts!: Table<AttemptRow, number>;
  wrongNotes!: Table<WrongNote, string>;

  constructor(options: IndexedDbOptions) {
    // Omit undefined keys: Dexie merges options, and an explicit undefined
    // would override its default global IndexedDB/IDBKeyRange.
    super(options.dbName ?? DEFAULT_DB_NAME, {
      ...(options.indexedDB && { indexedDB: options.indexedDB }),
      ...(options.IDBKeyRange && { IDBKeyRange: options.IDBKeyRange }),
    });
    this.version(1).stores({
      attempts: "++id, questionId",
      wrongNotes: "questionId",
    });
  }
}

export class IndexedDbRecordStore implements RecordStore {
  readonly persistent = true;

  private constructor(private readonly db: RecordsDb) {}

  /** Opens the database; rejects if IndexedDB is unusable. */
  static async open(options: IndexedDbOptions = {}): Promise<IndexedDbRecordStore> {
    const db = new RecordsDb(options);
    try {
      await db.open();
    } catch (e) {
      db.close();
      throw e;
    }
    return new IndexedDbRecordStore(db);
  }

  async load(): Promise<RecordsV1> {
    const [rows, wrongNotes] = await Promise.all([
      this.db.attempts.orderBy("id").toArray(),
      this.db.wrongNotes.toArray(),
    ]);
    return {
      schemaVersion: 1,
      attempts: rows.map((row) => {
        const attempt: AttemptRow = { ...row };
        delete attempt.id;
        return attempt;
      }),
      wrongNotes,
    };
  }

  async addAttempt(a: AttemptRecord): Promise<void> {
    await this.db.attempts.add({ ...a });
  }

  async saveWrongNote(w: WrongNote): Promise<void> {
    await this.db.wrongNotes.put({ ...w });
  }

  close(): void {
    this.db.close();
  }
}
