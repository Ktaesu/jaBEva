import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";
import type { AnswerResult, Question } from "@/lib/api";
import { MemoryRecordStore } from "@/lib/records";
import type { RecordStore, WrongNote } from "@/lib/records";

const api = vi.hoisted(() => ({
  getQuestionsBatch: vi.fn(),
  submitAnswer: vi.fn(),
  submitEssay: vi.fn(),
}));
const records = vi.hoisted(() => ({ getRecordStore: vi.fn() }));

vi.mock("@/lib/api", async (orig) => ({ ...(await orig<typeof import("@/lib/api")>()), ...api }));
vi.mock("@/lib/records", async (orig) => ({
  ...(await orig<typeof import("@/lib/records")>()),
  ...records,
}));

import ReviewSession from "./ReviewSession";

const choiceQ = (id: string, body = `문제 ${id}`): Question => ({
  id,
  level: "BASIC",
  type: "CHOICE",
  body,
  choices: [
    { id: "a", text: "보기A" },
    { id: "b", text: "보기B" },
  ],
});
const essay: Question = { id: "e1", level: "BASIC", type: "ESSAY", body: "서술 문제", choices: null };
const note = (questionId: string, extra: Partial<WrongNote> = {}): WrongNote => ({
  questionId,
  correctStreak: 0,
  addedAt: "2026-12-01T00:00:00.000Z",
  ...extra,
});
const right: AnswerResult = { correct: true, explanation: "해설", correctChoiceId: "a" };
const wrong: AnswerResult = { correct: false, explanation: "해설", correctChoiceId: "a" };

async function seeded(notes: WrongNote[], persistent = true) {
  const store = new MemoryRecordStore();
  for (const n of notes) await store.saveWrongNote(n);
  Object.defineProperty(store, "persistent", { value: persistent });
  records.getRecordStore.mockResolvedValue(store as RecordStore);
  return store;
}

async function solve(user: ReturnType<typeof userEvent.setup>) {
  await user.click(await screen.findByRole("radio", { name: "보기A" }));
  await user.click(screen.getByRole("button", { name: "제출" }));
  await user.click(await screen.findByRole("button", { name: "결과 보기" }));
}

beforeEach(() => {
  vi.clearAllMocks();
});

describe("ReviewSession", () => {
  it("shows the empty state without calling the batch API", async () => {
    await seeded([note("q1", { resolvedAt: "2026-12-02T00:00:00.000Z" })]);
    render(<ReviewSession />);
    expect(await screen.findByText("오답노트가 비었습니다")).toBeInTheDocument();
    expect(api.getQuestionsBatch).not.toHaveBeenCalled();
  });

  it("hides questions the server no longer returns but keeps their records", async () => {
    const store = await seeded([note("q1"), note("gone")]);
    api.getQuestionsBatch.mockResolvedValue([choiceQ("q1")]);
    render(<ReviewSession />);
    expect(await screen.findByText("틀린 문제 1개")).toBeInTheDocument();
    expect(screen.getByText("문제 q1")).toBeInTheDocument();
    expect((await store.load()).wrongNotes.map((n) => n.questionId)).toContain("gone");
  });

  it("requests ids in chunks of at most 100", async () => {
    await seeded(Array.from({ length: 250 }, (_, i) => note(`q${i}`)));
    api.getQuestionsBatch.mockResolvedValue([]);
    render(<ReviewSession />);
    await screen.findByText("오답노트가 비었습니다");
    expect(api.getQuestionsBatch.mock.calls.map(([ids]) => ids.length)).toEqual([100, 100, 50]);
  });

  async function selfGradeEssay(user: ReturnType<typeof userEvent.setup>, boxes: RegExp[]) {
    api.submitEssay.mockResolvedValue({
      mode: "SELF",
      passScore: 70,
      items: [
        { point: "분리 이유", weight: 60 },
        { point: "회전", weight: 40 },
      ],
      modelAnswer: "모범답안",
      explanation: "해설",
    });
    await user.type(await screen.findByRole("textbox", { name: "답안 입력" }), "내 답안");
    await user.click(screen.getByRole("button", { name: "자가 채점" }));
    for (const name of boxes) await user.click(await screen.findByRole("checkbox", { name }));
    await user.click(screen.getByRole("button", { name: "채점 완료" }));
    await user.click(screen.getByRole("button", { name: "결과 보기" }));
  }

  it("lists ESSAY notes and makes them playable with self-grading as the primary action", async () => {
    await seeded([note("e1")]);
    api.getQuestionsBatch.mockResolvedValue([essay]);
    const user = userEvent.setup();
    render(<ReviewSession />);
    expect(await screen.findByText("틀린 문제 1개")).toBeInTheDocument();
    await user.click(screen.getByRole("button", { name: "풀기" }));
    expect(await screen.findByRole("button", { name: "자가 채점" })).toHaveClass("primary");
    expect(screen.getByRole("button", { name: "AI 채점" })).not.toHaveClass("primary");
  });

  it("resolves an ESSAY note after two self-graded reviews at or above the pass score", async () => {
    const store = await seeded([note("e1")]);
    api.getQuestionsBatch.mockResolvedValue([essay]);
    const user = userEvent.setup();
    render(<ReviewSession />);
    await user.click(await screen.findByRole("button", { name: "풀기" }));
    await selfGradeEssay(user, [/분리 이유/, /회전/]);
    await screen.findByText("100점 (1/1)");
    expect((await store.load()).wrongNotes[0].correctStreak).toBe(1);
    await user.click(screen.getByRole("button", { name: "다시 풀기" }));
    await selfGradeEssay(user, [/분리 이유/, /회전/]);
    await screen.findByText("100점 (1/1)");
    const saved = await store.load();
    expect(saved.wrongNotes[0].resolvedAt).toBeDefined();
    expect(saved.attempts).toHaveLength(2);
    expect(saved.attempts[0]).toMatchObject({ questionId: "e1", score: 100, correct: true, selfGraded: true });
  });

  it("does not count an ESSAY below the pass score toward the streak", async () => {
    const store = await seeded([note("e1", { correctStreak: 1 })]);
    api.getQuestionsBatch.mockResolvedValue([essay]);
    const user = userEvent.setup();
    render(<ReviewSession />);
    await user.click(await screen.findByRole("button", { name: "풀기" }));
    await selfGradeEssay(user, [/분리 이유/]);
    await screen.findByText("0점 (0/1)");
    const saved = await store.load();
    expect(saved.wrongNotes[0]).toMatchObject({ correctStreak: 0 });
    expect(saved.wrongNotes[0].resolvedAt).toBeUndefined();
    expect(saved.attempts[0]).toMatchObject({ score: 60, correct: false, selfGraded: true });
  });

  it("shows the banner on a non-persistent store", async () => {
    await seeded([], false);
    render(<ReviewSession />);
    expect(await screen.findByText("이 기기에서는 기록이 저장되지 않습니다")).toBeInTheDocument();
  });

  it("shows the retry UI when loading fails", async () => {
    await seeded([note("q1")]);
    api.getQuestionsBatch.mockRejectedValue(new TypeError("Failed to fetch"));
    render(<ReviewSession />);
    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });

  it("resolves a note after two correct review answers and records attempts", async () => {
    const store = await seeded([note("q1")]);
    api.getQuestionsBatch.mockResolvedValue([choiceQ("q1")]);
    api.submitAnswer.mockResolvedValue(right);
    const user = userEvent.setup();
    render(<ReviewSession />);
    await user.click(await screen.findByRole("button", { name: "풀기" }));
    await solve(user);
    await screen.findByText("100점 (1/1)");
    expect((await store.load()).wrongNotes[0].correctStreak).toBe(1);
    await user.click(screen.getByRole("button", { name: "다시 풀기" }));
    await solve(user);
    await screen.findByText("100점 (1/1)");
    const saved = await store.load();
    expect(saved.wrongNotes[0].resolvedAt).toBeDefined();
    expect(saved.attempts).toHaveLength(2);
    expect(saved.attempts[0]).toMatchObject({ questionId: "q1", score: 100, correct: true, selfGraded: false });
    await user.click(screen.getByRole("button", { name: "다시 풀기" }));
    expect(await screen.findByText("오답노트가 비었습니다")).toBeInTheDocument();
  });

  it("resets the streak on a wrong review answer", async () => {
    const store = await seeded([note("q1", { correctStreak: 1 })]);
    api.getQuestionsBatch.mockResolvedValue([choiceQ("q1")]);
    api.submitAnswer.mockResolvedValue(wrong);
    const user = userEvent.setup();
    render(<ReviewSession />);
    await user.click(await screen.findByRole("button", { name: "풀기" }));
    await solve(user);
    await screen.findByText("0점 (0/1)");
    const saved = await store.load();
    expect(saved.wrongNotes[0]).toMatchObject({ correctStreak: 0 });
    expect(saved.wrongNotes[0].resolvedAt).toBeUndefined();
    expect(saved.attempts[0]).toMatchObject({ score: 0, correct: false });
  });
});
