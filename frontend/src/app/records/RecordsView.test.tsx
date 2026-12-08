import { render, screen } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import type { Category, Question } from "@/lib/api";
import type { AttemptRecord, RecordStore } from "@/lib/records";

const api = vi.hoisted(() => ({ getCategories: vi.fn(), getQuestions: vi.fn() }));
const records = vi.hoisted(() => ({ createRecordStore: vi.fn() }));

vi.mock("@/lib/api", async (orig) => ({ ...(await orig<typeof import("@/lib/api")>()), ...api }));
vi.mock("@/lib/records", async (orig) => ({
  ...(await orig<typeof import("@/lib/records")>()),
  ...records,
}));

import RecordsView from "./RecordsView";

const attempt = (questionId: string, correct: boolean): AttemptRecord => ({
  questionId,
  score: correct ? 100 : 0,
  correct,
  selfGraded: false,
  answeredAt: new Date().toISOString(),
});
const question = (id: string): Question => ({ id, level: "BASIC", type: "SHORT", body: id });
const categories: Category[] = [
  { id: "c", name: "분류", keywords: [{ id: "jwt", name: "JWT" }, { id: "oauth", name: "OAuth" }] },
];

function seed(attempts: AttemptRecord[], persistent = true) {
  records.createRecordStore.mockResolvedValue({
    persistent,
    load: async () => ({ schemaVersion: 1, attempts, wrongNotes: [] }),
  } as unknown as RecordStore);
}

beforeEach(() => {
  vi.clearAllMocks();
  api.getCategories.mockResolvedValue(categories);
  api.getQuestions.mockImplementation(async (keywordId: string, level: string) =>
    level === "BASIC" ? (keywordId === "jwt" ? [question("q1"), question("q2")] : [question("q3")]) : [],
  );
});

describe("RecordsView", () => {
  it("shows totals, streak and per-keyword accuracy with names", async () => {
    seed([attempt("q1", true), attempt("q2", false), attempt("q3", true), attempt("gone", true)]);
    render(<RecordsView />);
    expect(await screen.findByText("JWT: 50% (1/2)")).toBeInTheDocument();
    expect(screen.getByText("OAuth: 100% (1/1)")).toBeInTheDocument();
    expect(screen.getByText("4개")).toBeInTheDocument();
    expect(screen.getByText("3개")).toBeInTheDocument();
    expect(screen.getByText("1일")).toBeInTheDocument();
  });

  it("falls back to totals with a note when the keyword mapping fails", async () => {
    seed([attempt("q1", true)]);
    api.getCategories.mockRejectedValue(new TypeError("Failed to fetch"));
    render(<RecordsView />);
    expect(await screen.findByText("키워드별 정답률을 지금은 불러올 수 없습니다")).toBeInTheDocument();
    expect(screen.getByText("푼 문제")).toBeInTheDocument();
    expect(screen.queryByRole("alert")).not.toBeInTheDocument();
  });

  it("shows an empty state without calling the API when there are no attempts", async () => {
    seed([]);
    render(<RecordsView />);
    expect(await screen.findByText("아직 풀이 기록이 없습니다")).toBeInTheDocument();
    expect(api.getCategories).not.toHaveBeenCalled();
  });

  it("shows the banner on a non-persistent store", async () => {
    seed([], false);
    render(<RecordsView />);
    expect(await screen.findByText("이 기기에서는 기록이 저장되지 않습니다")).toBeInTheDocument();
  });

  it("shows the retry UI when the store cannot be read", async () => {
    records.createRecordStore.mockRejectedValue(new Error("boom"));
    render(<RecordsView />);
    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });
});
