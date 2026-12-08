import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";
import type { AnswerResult, Question } from "@/lib/api";
import type { RecordStore, WrongNote } from "@/lib/records";

const api = vi.hoisted(() => ({ getQuestions: vi.fn(), submitAnswer: vi.fn() }));
const records = vi.hoisted(() => ({ getRecordStore: vi.fn() }));

vi.mock("next/navigation", () => ({
  useSearchParams: () => new URLSearchParams("keyword=jwt&level=BASIC"),
}));
vi.mock("@/lib/api", async (orig) => ({ ...(await orig<typeof import("@/lib/api")>()), ...api }));
vi.mock("@/lib/records", async (orig) => ({
  ...(await orig<typeof import("@/lib/records")>()),
  ...records,
}));

import QuizSession from "./QuizSession";

const q1: Question = {
  id: "q1",
  level: "BASIC",
  type: "CHOICE",
  body: "첫 문제",
  choices: [
    { id: "a", text: "보기A" },
    { id: "b", text: "보기B" },
  ],
};

function fakeStore(
  opts: { persistent?: boolean; notes?: WrongNote[]; failAdd?: boolean; addGate?: Promise<void> } = {},
) {
  const store = {
    persistent: opts.persistent ?? true,
    load: vi.fn(async () => ({ schemaVersion: 1 as const, attempts: [], wrongNotes: opts.notes ?? [] })),
    addAttempt: vi.fn(async () => {
      await opts.addGate;
      if (opts.failAdd) throw new Error("disk");
    }),
    saveWrongNote: vi.fn(async () => {}),
  };
  records.getRecordStore.mockResolvedValue(store as RecordStore);
  return store;
}

const wrong: AnswerResult = { correct: false, explanation: "해설", correctChoiceId: "a" };
const right: AnswerResult = { correct: true, explanation: "해설", correctChoiceId: "a" };

async function answer(user: ReturnType<typeof userEvent.setup>, text = "보기B") {
  await user.click(await screen.findByRole("radio", { name: text }));
  await user.click(screen.getByRole("button", { name: "제출" }));
}

beforeEach(() => {
  vi.clearAllMocks();
  api.getQuestions.mockResolvedValue([q1]);
});

describe("QuizSession", () => {
  it("records nothing when submit fails, then exactly one attempt after a resubmit", async () => {
    const store = fakeStore();
    api.submitAnswer.mockRejectedValueOnce(new TypeError("Failed to fetch")).mockResolvedValueOnce(right);
    const user = userEvent.setup();
    render(<QuizSession />);
    await answer(user);
    expect(await screen.findByRole("alert")).toBeInTheDocument();
    expect(store.addAttempt).not.toHaveBeenCalled();
    await user.click(screen.getByRole("button", { name: "제출" }));
    await user.click(await screen.findByRole("button", { name: "결과 보기" }));
    await screen.findByText("100점 (1/1)");
    expect(store.addAttempt).toHaveBeenCalledTimes(1);
  });

  it("persists once on a double click of 다음 and saves a fresh wrong note", async () => {
    let release!: () => void;
    const store = fakeStore({ addGate: new Promise<void>((r) => (release = r)) });
    api.submitAnswer.mockResolvedValue(wrong);
    const user = userEvent.setup();
    render(<QuizSession />);
    await answer(user);
    const next = await screen.findByRole("button", { name: "결과 보기" });
    // the first persist is still in flight when the second click lands
    await user.dblClick(next);
    release();
    await screen.findByText("0점 (0/1)");
    expect(store.addAttempt).toHaveBeenCalledTimes(1);
    expect(store.addAttempt).toHaveBeenCalledWith(
      expect.objectContaining({ questionId: "q1", score: 0, correct: false, selfGraded: false }),
    );
    expect(store.saveWrongNote).toHaveBeenCalledTimes(1);
    expect(store.saveWrongNote).toHaveBeenCalledWith(
      expect.objectContaining({ questionId: "q1", correctStreak: 0 }),
    );
    expect(screen.getAllByRole("listitem")).toHaveLength(1);
  });

  it("does not save a wrong note for a correct answer without an existing note", async () => {
    const store = fakeStore();
    api.submitAnswer.mockResolvedValue(right);
    const user = userEvent.setup();
    render(<QuizSession />);
    await answer(user, "보기A");
    await user.click(await screen.findByRole("button", { name: "결과 보기" }));
    await screen.findByText("100점 (1/1)");
    expect(store.addAttempt).toHaveBeenCalledWith(
      expect.objectContaining({ questionId: "q1", score: 100, correct: true }),
    );
    expect(store.saveWrongNote).not.toHaveBeenCalled();
  });

  it("keeps the flow going without double writes when persistence throws", async () => {
    const store = fakeStore({ failAdd: true });
    api.submitAnswer.mockResolvedValue(wrong);
    const user = userEvent.setup();
    render(<QuizSession />);
    await answer(user);
    await user.dblClick(await screen.findByRole("button", { name: "결과 보기" }));
    await screen.findByText("0점 (0/1)");
    expect(store.addAttempt).toHaveBeenCalledTimes(1);
  });

  it("still saves the wrong note when addAttempt fails", async () => {
    const store = fakeStore({ failAdd: true });
    api.submitAnswer.mockResolvedValue(wrong);
    const user = userEvent.setup();
    render(<QuizSession />);
    await answer(user);
    await user.click(await screen.findByRole("button", { name: "결과 보기" }));
    await screen.findByText("0점 (0/1)");
    expect(store.saveWrongNote).toHaveBeenCalledTimes(1);
  });

  it("shows the not-saved notice for a non-persistent store", async () => {
    fakeStore({ persistent: false });
    api.submitAnswer.mockResolvedValue(right);
    const user = userEvent.setup();
    render(<QuizSession />);
    await answer(user, "보기A");
    await user.click(await screen.findByRole("button", { name: "결과 보기" }));
    expect(await screen.findByText(/저장되지 않습니다/)).toBeInTheDocument();
  });

  it("filters out ESSAY questions and explains when none are left", async () => {
    fakeStore();
    api.getQuestions.mockResolvedValue([
      { id: "e1", level: "BASIC", type: "ESSAY", body: "서술형", choices: null },
    ]);
    render(<QuizSession />);
    expect(await screen.findByText("풀 수 있는 문제가 없습니다")).toBeInTheDocument();
    expect(screen.queryByText("서술형")).not.toBeInTheDocument();
  });

  it("skips ESSAY but plays the remaining questions", async () => {
    fakeStore();
    api.getQuestions.mockResolvedValue([
      { id: "e1", level: "BASIC", type: "ESSAY", body: "서술형", choices: null },
      q1,
    ]);
    render(<QuizSession />);
    expect(await screen.findByText("첫 문제")).toBeInTheDocument();
    expect(screen.getByText("1 / 1")).toBeInTheDocument();
    await waitFor(() => expect(screen.queryByText("서술형")).not.toBeInTheDocument());
  });
});
