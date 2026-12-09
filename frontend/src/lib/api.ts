export type Level = "BASIC" | "INTERMEDIATE" | "ADVANCED";
export type QuestionType = "CHOICE" | "SHORT" | "ESSAY";

export interface Keyword {
  id: string;
  name: string;
}

export interface Category {
  id: string;
  name: string;
  keywords: Keyword[];
}

export interface KeywordDetail {
  id: string;
  name: string;
  categoryId: string;
  conceptMd: string;
  counts: Record<Level, number>;
}

export interface Choice {
  id: string;
  text: string;
}

export interface Question {
  id: string;
  level: Level;
  type: QuestionType;
  body: string;
  choices?: Choice[] | null;
}

export interface AnswerInput {
  choiceId?: string;
  text?: string;
}

export interface AnswerResult {
  correct: boolean;
  explanation: string;
  correctChoiceId?: string;
  acceptedAnswers?: string[];
}

export class ApiError extends Error {
  readonly status: number;

  constructor(status: number, message: string) {
    super(message);
    this.name = "ApiError";
    this.status = status;
  }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(path, init);
  if (!res.ok) {
    let message = `요청에 실패했습니다 (${res.status})`;
    try {
      const body = (await res.json()) as { message?: unknown };
      if (typeof body.message === "string" && body.message) message = body.message;
    } catch {
      // non-JSON error body: keep the generic message
    }
    throw new ApiError(res.status, message);
  }
  return (await res.json()) as T;
}

function postJson<T>(path: string, body: unknown): Promise<T> {
  return request<T>(path, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
}

export const getCategories = () => request<Category[]>("/api/categories");

export const getKeyword = (id: string) =>
  request<KeywordDetail>(`/api/keywords/${encodeURIComponent(id)}`);

export const getQuestions = (keywordId: string, level: Level) =>
  request<Question[]>(
    `/api/keywords/${encodeURIComponent(keywordId)}/questions?level=${level}`,
  );

export const getQuestionsBatch = (ids: string[]) =>
  postJson<Question[]>("/api/questions/batch", { ids });

export const submitAnswer = (id: string, answer: AnswerInput) =>
  postJson<AnswerResult>(`/api/questions/${encodeURIComponent(id)}/answer`, answer);

export type EssayMode = "AI" | "SELF";
export type FallbackReason = "quota" | "timeout" | "error" | "invalid" | "unavailable";

export interface EssayItemResult {
  point: string;
  weight: number;
  score?: number;
  comment?: string;
}

export interface EssayResult {
  mode: EssayMode;
  fallbackReason?: FallbackReason;
  score?: number;
  correct?: boolean;
  passScore: number;
  items: EssayItemResult[];
  modelAnswer: string;
  explanation: string;
}

export const submitEssay = (id: string, text: string, mode: EssayMode) =>
  postJson<EssayResult>(`/api/questions/${encodeURIComponent(id)}/essay`, { text, mode });
