export type AttemptRecord = {
  questionId: string;
  score: number | null;
  correct: boolean;
  selfGraded: boolean;
  answeredAt: string;
};

export type WrongNote = {
  questionId: string;
  correctStreak: number;
  addedAt: string;
  resolvedAt?: string;
};

export type RecordsV1 = {
  schemaVersion: 1;
  attempts: AttemptRecord[];
  wrongNotes: WrongNote[];
};
