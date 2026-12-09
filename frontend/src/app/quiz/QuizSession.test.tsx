import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";
import type { AnswerResult, EssayResult, Question } from "@/lib/api";
import type { RecordStore, WrongNote } from "@/lib/records";

const api = vi.hoisted(() => ({ getQuestions: vi.fn(), submitAnswer: vi.fn(), submitEssay: vi.fn() }));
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

  const essayQ: Question = { id: "e1", level: "ADVANCED", type: "ESSAY", body: "서술형", choices: null };

  function essayResult(overrides: Partial<EssayResult> = {}): EssayResult {
    return {
      mode: "SELF",
      passScore: 70,
      items: [
        { point: "분리 이유", weight: 60 },
        { point: "회전", weight: 40 },
      ],
      modelAnswer: "모범답안",
      explanation: "해설",
      ...overrides,
    };
  }

  async function selfGradeAll(user: ReturnType<typeof userEvent.setup>, boxes: RegExp[]) {
    await user.type(await screen.findByRole("textbox", { name: "답안 입력" }), "내 답안");
    await user.click(screen.getByRole("button", { name: "자가 채점" }));
    for (const name of boxes) await user.click(await screen.findByRole("checkbox", { name }));
    await user.click(screen.getByRole("button", { name: "채점 완료" }));
    await user.click(screen.getByRole("button", { name: "결과 보기" }));
  }

  it("plays an ESSAY question: self-grading saves a selfGraded attempt with the score", async () => {
    const store = fakeStore();
    api.getQuestions.mockResolvedValue([essayQ]);
    api.submitEssay.mockResolvedValue(essayResult());
    const user = userEvent.setup();
    render(<QuizSession />);
    await selfGradeAll(user, [/분리 이유/, /회전/]);
    await screen.findByText("100점 (1/1)");
    expect(api.submitEssay).toHaveBeenCalledWith("e1", "내 답안", "SELF");
    expect(store.addAttempt).toHaveBeenCalledTimes(1);
    expect(store.addAttempt).toHaveBeenCalledWith(
      expect.objectContaining({ questionId: "e1", score: 100, correct: true, selfGraded: true }),
    );
    expect(store.saveWrongNote).not.toHaveBeenCalled();
  });

  it("adds an ESSAY below the pass score to the wrong notes in learn mode", async () => {
    const store = fakeStore();
    api.getQuestions.mockResolvedValue([essayQ]);
    api.submitEssay.mockResolvedValue(essayResult());
    const user = userEvent.setup();
    render(<QuizSession />);
    await selfGradeAll(user, [/회전/]);
    await screen.findByText("0점 (0/1)");
    expect(store.addAttempt).toHaveBeenCalledWith(
      expect.objectContaining({ questionId: "e1", score: 40, correct: false, selfGraded: true }),
    );
    expect(store.saveWrongNote).toHaveBeenCalledWith(
      expect.objectContaining({ questionId: "e1", correctStreak: 0 }),
    );
  });

  it("stores an AI-graded ESSAY with selfGraded false and the server total", async () => {
    const store = fakeStore();
    api.getQuestions.mockResolvedValue([essayQ]);
    api.submitEssay.mockResolvedValue(
      essayResult({
        mode: "AI",
        score: 75,
        correct: true,
        items: [
          { point: "분리 이유", weight: 60, score: 55, comment: "좋음" },
          { point: "회전", weight: 40, score: 20, comment: "부족" },
        ],
      }),
    );
    const user = userEvent.setup();
    render(<QuizSession />);
    await user.type(await screen.findByRole("textbox", { name: "답안 입력" }), "내 답안");
    await user.click(screen.getByRole("button", { name: "AI 채점" }));
    await user.click(await screen.findByRole("button", { name: "결과 보기" }));
    await screen.findByText("100점 (1/1)");
    expect(store.addAttempt).toHaveBeenCalledWith(
      expect.objectContaining({ questionId: "e1", score: 75, correct: true, selfGraded: false }),
    );
  });

  it("mixes ESSAY with other questions in one session", async () => {
    fakeStore();
    api.getQuestions.mockResolvedValue([essayQ, q1]);
    render(<QuizSession />);
    expect(await screen.findByText("1 / 2")).toBeInTheDocument();
    // whichever question comes first, the player renders the matching card type
    expect(screen.queryByRole("textbox", { name: "답안 입력" }) ?? screen.queryByRole("radiogroup")).not.toBeNull();
  });
});
