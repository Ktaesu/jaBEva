import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import type { AnswerResult, Question } from "@/lib/api";
import QuestionCard from "./QuestionCard";

const choiceQ: Question = {
  id: "q1",
  level: "BASIC",
  type: "CHOICE",
  body: "JWT의 약자는?",
  choices: [
    { id: "c1", text: "JSON Web Token" },
    { id: "c2", text: "Java Web Tool" },
  ],
};
const shortQ: Question = { id: "q2", level: "BASIC", type: "SHORT", body: "토큰 약자를 쓰세요", choices: null };

function deferred() {
  let resolve!: (r: AnswerResult) => void;
  let reject!: (e: unknown) => void;
  const promise = new Promise<AnswerResult>((res, rej) => {
    resolve = res;
    reject = rej;
  });
  return { promise, resolve, reject };
}

describe("QuestionCard", () => {
  it("calls onSubmit once on a fast double click and disables the button while pending", async () => {
    const d = deferred();
    const onSubmit = vi.fn(() => d.promise);
    const user = userEvent.setup();
    render(<QuestionCard question={choiceQ} onSubmit={onSubmit} onNext={() => {}} />);

    await user.click(screen.getByRole("radio", { name: "JSON Web Token" }));
    const submit = screen.getByRole("button", { name: "제출" });
    await user.dblClick(submit);
    expect(onSubmit).toHaveBeenCalledTimes(1);
    expect(onSubmit).toHaveBeenCalledWith({ choiceId: "c1" });
    expect(screen.getByRole("button", { name: "제출 중…" })).toBeDisabled();

    d.resolve({ correct: true, explanation: "해설입니다", correctChoiceId: "c1" });
    expect(await screen.findByText("정답입니다")).toBeInTheDocument();
  });

  it("shows the result with explanation and highlights the correct choice, then calls onNext", async () => {
    const onNext = vi.fn();
    const user = userEvent.setup();
    render(
      <QuestionCard
        question={choiceQ}
        onSubmit={async () => ({ correct: false, explanation: "해설입니다", correctChoiceId: "c1" })}
        onNext={onNext}
        isLast
      />,
    );
    await user.click(screen.getByRole("radio", { name: "Java Web Tool" }));
    await user.click(screen.getByRole("button", { name: "제출" }));
    expect(await screen.findByText("오답입니다")).toBeInTheDocument();
    expect(screen.getByText("해설입니다")).toBeInTheDocument();
    expect(screen.getByRole("radio", { name: /JSON Web Token/ })).toHaveAttribute("data-state", "correct");
    await user.click(screen.getByRole("button", { name: "결과 보기" }));
    expect(onNext).toHaveBeenCalledTimes(1);
  });

  it("shows an error after reject, records nothing, and allows resubmit", async () => {
    const onSubmit = vi
      .fn<(a: { text?: string }) => Promise<AnswerResult>>()
      .mockRejectedValueOnce(new TypeError("Failed to fetch"))
      .mockResolvedValueOnce({ correct: true, explanation: "ok", acceptedAnswers: ["jwt"] });
    const onNext = vi.fn();
    const user = userEvent.setup();
    render(<QuestionCard question={shortQ} onSubmit={onSubmit} onNext={onNext} />);

    const submit = screen.getByRole("button", { name: "제출" });
    expect(submit).toBeDisabled();
    await user.type(screen.getByLabelText("정답 입력"), "  jwt  ");
    await user.click(submit);
    expect(await screen.findByRole("alert")).toHaveTextContent("다시 시도");
    expect(onNext).not.toHaveBeenCalled();
    await waitFor(() => expect(screen.getByRole("button", { name: "제출" })).toBeEnabled());

    await user.click(screen.getByRole("button", { name: "제출" }));
    expect(await screen.findByText("정답입니다")).toBeInTheDocument();
    expect(onSubmit).toHaveBeenCalledTimes(2);
    expect(onSubmit).toHaveBeenLastCalledWith({ text: "jwt" });
    expect(screen.getByText(/jwt/, { selector: ".accepted" })).toBeInTheDocument();
    expect(screen.queryByRole("alert")).not.toBeInTheDocument();
  });
});

describe("QuestionCard markdown", () => {
  const mdQ: Question = {
    id: "q3",
    level: "BASIC",
    type: "CHOICE",
    body: "`alg` 헤더는 **무엇**인가?",
    choices: [
      { id: "c1", text: "`HS256`" },
      { id: "c2", text: "그 외" },
    ],
  };

  it("renders inline code and bold in body and choices; choices stay clickable by name", async () => {
    const user = userEvent.setup();
    const { container } = render(<QuestionCard question={mdQ} onSubmit={vi.fn()} onNext={() => {}} />);
    expect(container.querySelector(".question-body code")?.textContent).toBe("alg");
    expect(container.querySelector(".question-body strong")?.textContent).toBe("무엇");
    const radio = screen.getByRole("radio", { name: "HS256" });
    expect(radio.querySelector("code")).not.toBeNull();
    expect(radio.querySelector("p")).toBeNull();
    await user.click(radio);
    expect(radio).toHaveAttribute("aria-checked", "true");
  });

  it("renders a multi-paragraph explanation as multiple paragraphs", async () => {
    const user = userEvent.setup();
    const onSubmit = vi.fn().mockResolvedValue({
      correct: true,
      explanation: "첫째 문단 `x`\n\n둘째 문단",
      correctChoiceId: "c1",
    } satisfies AnswerResult);
    const { container } = render(<QuestionCard question={mdQ} onSubmit={onSubmit} onNext={() => {}} />);
    await user.click(screen.getByRole("radio", { name: "HS256" }));
    await user.click(screen.getByRole("button", { name: "제출" }));
    await waitFor(() => expect(container.querySelectorAll(".explanation p")).toHaveLength(2));
    expect(container.querySelector(".explanation code")?.textContent).toBe("x");
  });
});
