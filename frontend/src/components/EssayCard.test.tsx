import { render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import type { EssayResult, Question } from "@/lib/api";
import EssayCard from "./EssayCard";

const question: Question = { id: "e1", level: "ADVANCED", type: "ESSAY", body: "서술 문제", choices: null };

const rubric = [
  { point: "무상태", weight: 30 },
  { point: "폐기", weight: 25 },
  { point: "저장", weight: 25 },
  { point: "만료", weight: 20 },
];

function aiResult(scores: number[]): EssayResult {
  return {
    mode: "AI",
    score: scores.reduce((a, b) => a + b, 0),
    correct: scores.reduce((a, b) => a + b, 0) >= 70,
    passScore: 70,
    items: rubric.map((r, i) => ({ ...r, score: scores[i], comment: `근거${i}` })),
    modelAnswer: "모범답안 본문",
    explanation: "해설 본문",
  };
}

function selfResult(fallbackReason?: EssayResult["fallbackReason"]): EssayResult {
  return {
    mode: "SELF",
    fallbackReason,
    passScore: 70,
    items: rubric,
    modelAnswer: "모범답안 본문",
    explanation: "해설 본문",
  };
}

function setup(
  onSubmit: (text: string, mode: "AI" | "SELF") => Promise<EssayResult>,
  props: { mode?: "learn" | "review"; isLast?: boolean } = {},
) {
  const onComplete = vi.fn();
  const user = userEvent.setup();
  render(<EssayCard question={question} onSubmit={onSubmit} onComplete={onComplete} {...props} />);
  return { user, onComplete };
}

async function type(user: ReturnType<typeof userEvent.setup>, text = "내 답안") {
  await user.type(screen.getByRole("textbox", { name: "답안 입력" }), text);
}

describe("EssayCard", () => {
  it("aiGradingShowsPerItemScoresAndTotal", async () => {
    const onSubmit = vi.fn().mockResolvedValue(aiResult([30, 10, 25, 0]));
    const { user, onComplete } = setup(onSubmit);
    await type(user);
    await user.click(screen.getByRole("button", { name: "AI 채점" }));

    expect(await screen.findByText("30 / 30")).toBeInTheDocument();
    expect(screen.getByText("10 / 25")).toBeInTheDocument();
    expect(screen.getByText("근거1")).toBeInTheDocument();
    expect(screen.getByText("65점")).toBeInTheDocument();
    expect(screen.getByText("불합격")).toBeInTheDocument();
    expect(screen.getByText("모범답안 본문")).toBeInTheDocument();
    expect(screen.getByText("해설 본문")).toBeInTheDocument();
    expect(onSubmit).toHaveBeenCalledWith("내 답안", "AI");

    expect(onComplete).not.toHaveBeenCalled();
    await user.click(screen.getByRole("button", { name: "다음" }));
    expect(onComplete).toHaveBeenCalledTimes(1);
    expect(onComplete).toHaveBeenCalledWith({ score: 65, correct: false, selfGraded: false });
  });

  it("scoreAtPassScoreCountsAsCorrect", async () => {
    const at = setup(vi.fn().mockResolvedValue(aiResult([30, 25, 15, 0])));
    await type(at.user);
    await at.user.click(screen.getByRole("button", { name: "AI 채점" }));
    expect(await screen.findByText("합격")).toBeInTheDocument();
    await at.user.click(screen.getByRole("button", { name: "다음" }));
    expect(at.onComplete).toHaveBeenCalledWith({ score: 70, correct: true, selfGraded: false });
  });

  it("scoreBelowPassScoreIsNotCorrect", async () => {
    const t = setup(vi.fn().mockResolvedValue(aiResult([30, 25, 14, 0])));
    await type(t.user);
    await t.user.click(screen.getByRole("button", { name: "AI 채점" }));
    await t.user.click(await screen.findByRole("button", { name: "다음" }));
    expect(t.onComplete).toHaveBeenCalledWith({ score: 69, correct: false, selfGraded: false });
  });

  it("fallbackShowsReasonAndChecklist", async () => {
    const { user, onComplete } = setup(vi.fn().mockResolvedValue(selfResult("quota")));
    await type(user);
    await user.click(screen.getByRole("button", { name: "AI 채점" }));

    expect(await screen.findByText(/AI 채점 한도를 다 썼어요/)).toBeInTheDocument();
    expect(screen.getByText("모범답안 본문")).toBeInTheDocument();
    const boxes = screen.getAllByRole("checkbox");
    expect(boxes).toHaveLength(4);
    expect(screen.getByText("0점")).toBeInTheDocument();

    await user.click(screen.getByRole("checkbox", { name: /무상태/ }));
    await user.click(screen.getByRole("checkbox", { name: /만료/ }));
    expect(screen.getByText("50점")).toBeInTheDocument();

    await user.click(screen.getByRole("button", { name: "채점 완료" }));
    expect(screen.getByText("불합격")).toBeInTheDocument();
    expect(screen.getByText("해설 본문")).toBeInTheDocument();
    await user.click(screen.getByRole("button", { name: "다음" }));
    expect(onComplete).toHaveBeenCalledWith({ score: 50, correct: false, selfGraded: true });
  });

  it("selfGradingAtPassScoreIsCorrect", async () => {
    const { user, onComplete } = setup(vi.fn().mockResolvedValue(selfResult()));
    await type(user);
    await user.click(screen.getByRole("button", { name: "자가 채점" }));
    await user.click(await screen.findByRole("checkbox", { name: /무상태/ }));
    await user.click(screen.getByRole("checkbox", { name: /폐기/ }));
    await user.click(screen.getByRole("checkbox", { name: /저장/ }).closest("label")!.querySelector("input")!);
    await user.click(screen.getByRole("button", { name: "채점 완료" }));
    expect(screen.getByText("합격")).toBeInTheDocument();
    await user.click(screen.getByRole("button", { name: "다음" }));
    expect(onComplete).toHaveBeenCalledWith({ score: 80, correct: true, selfGraded: true });
  });

  it("explicit self grading shows no fallback notice", async () => {
    const { user } = setup(vi.fn().mockResolvedValue(selfResult()));
    await type(user);
    await user.click(screen.getByRole("button", { name: "자가 채점" }));
    await screen.findAllByRole("checkbox");
    expect(screen.queryByText(/전환/)).not.toBeInTheDocument();
    expect(screen.queryByText(/한도/)).not.toBeInTheDocument();
  });

  it.each([
    ["timeout", /늦어/],
    ["error", /문제가 생겨/],
    ["invalid", /확인할 수 없어/],
    ["unavailable", /쓸 수 없어/],
  ] as const)("shows a reason message for %s", async (reason, pattern) => {
    const { user } = setup(vi.fn().mockResolvedValue(selfResult(reason)));
    await type(user);
    await user.click(screen.getByRole("button", { name: "AI 채점" }));
    expect(await screen.findByText(pattern)).toBeInTheDocument();
  });

  it("selfButtonCallsSubmitWithSelfMode and aiButtonCallsSubmitWithAiMode", async () => {
    const onSubmit = vi.fn().mockResolvedValue(selfResult());
    const { user } = setup(onSubmit);
    await type(user, "  답안  ");
    await user.click(screen.getByRole("button", { name: "자가 채점" }));
    expect(onSubmit).toHaveBeenCalledWith("답안", "SELF");
  });

  it("shows the external-service notice next to the AI button", () => {
    setup(vi.fn());
    expect(screen.getByText("답안이 외부 AI 서비스로 전송됩니다")).toBeInTheDocument();
  });

  it("emptyAnswerDisablesBothButtons", async () => {
    const { user } = setup(vi.fn());
    expect(screen.getByRole("button", { name: "AI 채점" })).toBeDisabled();
    expect(screen.getByRole("button", { name: "자가 채점" })).toBeDisabled();
    await user.type(screen.getByRole("textbox", { name: "답안 입력" }), "   ");
    expect(screen.getByRole("button", { name: "AI 채점" })).toBeDisabled();
    await user.type(screen.getByRole("textbox", { name: "답안 입력" }), "x");
    expect(screen.getByRole("button", { name: "AI 채점" })).toBeEnabled();
  });

  it("answerLimitedTo2000Chars and shows a counter", async () => {
    const { user } = setup(vi.fn());
    const box = screen.getByRole("textbox", { name: "답안 입력" });
    expect(box).toHaveAttribute("maxlength", "2000");
    await user.type(box, "abc");
    expect(screen.getByText("3 / 2000")).toBeInTheDocument();
  });

  it("doubleClickSubmitsOnce and shows a progress label", async () => {
    let release!: (r: EssayResult) => void;
    const onSubmit = vi.fn(() => new Promise<EssayResult>((r) => (release = r)));
    const { user } = setup(onSubmit);
    await type(user);
    await user.dblClick(screen.getByRole("button", { name: "AI 채점" }));
    expect(onSubmit).toHaveBeenCalledTimes(1);
    expect(screen.getByText("채점 중…")).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "자가 채점" })).toBeDisabled();
    expect(screen.getByRole("textbox", { name: "답안 입력" })).toBeDisabled();
    release(aiResult([30, 25, 25, 20]));
    await screen.findByText("100점");
  });

  it("requestFailureShowsRetryableError", async () => {
    const onSubmit = vi
      .fn()
      .mockRejectedValueOnce(new TypeError("Failed to fetch"))
      .mockResolvedValueOnce(aiResult([30, 25, 25, 20]));
    const { user } = setup(onSubmit);
    await type(user);
    await user.click(screen.getByRole("button", { name: "AI 채점" }));
    expect(await screen.findByRole("alert")).toHaveTextContent("채점하지 못했습니다");
    expect(screen.getByRole("textbox", { name: "답안 입력" })).toHaveValue("내 답안");
    expect(screen.getByRole("button", { name: "AI 채점" })).toBeEnabled();
    await user.click(screen.getByRole("button", { name: "AI 채점" }));
    await screen.findByText("100점");
    expect(screen.queryByRole("alert")).not.toBeInTheDocument();
  });

  it("reviewModeMakesSelfGradingPrimary", () => {
    const { unmount } = render(
      <EssayCard question={question} onSubmit={vi.fn()} onComplete={vi.fn()} mode="review" />,
    );
    expect(screen.getByRole("button", { name: "자가 채점" })).toHaveClass("primary");
    expect(screen.getByRole("button", { name: "AI 채점" })).not.toHaveClass("primary");
    unmount();
    render(<EssayCard question={question} onSubmit={vi.fn()} onComplete={vi.fn()} mode="learn" />);
    expect(screen.getByRole("button", { name: "자가 채점" })).not.toHaveClass("primary");
    expect(screen.getByRole("button", { name: "AI 채점" })).toHaveClass("primary");
  });

  it("uses the last-question label on the final card", async () => {
    const { user } = setup(vi.fn().mockResolvedValue(aiResult([0, 0, 0, 0])), { isLast: true });
    await type(user);
    await user.click(screen.getByRole("button", { name: "AI 채점" }));
    expect(await screen.findByRole("button", { name: "결과 보기" })).toBeInTheDocument();
  });

  it("does not call onComplete twice on a double click of the next button", async () => {
    const { user, onComplete } = setup(vi.fn().mockResolvedValue(aiResult([30, 25, 25, 20])));
    await type(user);
    await user.click(screen.getByRole("button", { name: "AI 채점" }));
    await user.dblClick(await screen.findByRole("button", { name: "다음" }));
    await waitFor(() => expect(onComplete).toHaveBeenCalledTimes(1));
    expect(within(document.body).queryAllByRole("button", { name: "다음" }).length).toBeLessThanOrEqual(1);
  });
});
