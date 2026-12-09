import { act, render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, describe, expect, it, vi } from "vitest";
import BackendGate from "./BackendGate";

describe("BackendGate", () => {
  it("shows the wake-up message, then children once ready", async () => {
    let resolve!: () => void;
    const wait = vi.fn(() => new Promise<void>((r) => (resolve = r)));
    render(
      <BackendGate wait={wait}>
        <p>앱 본문</p>
      </BackendGate>,
    );

    expect(screen.getByText("서버를 깨우는 중…")).toBeInTheDocument();
    expect(screen.queryByText("앱 본문")).not.toBeInTheDocument();

    resolve();
    expect(await screen.findByText("앱 본문")).toBeInTheDocument();
  });

  it("shows an error with a retry button that restarts the wait", async () => {
    const wait = vi
      .fn<() => Promise<void>>()
      .mockRejectedValueOnce(new Error("down"))
      .mockResolvedValueOnce(undefined);
    render(
      <BackendGate wait={wait}>
        <p>앱 본문</p>
      </BackendGate>,
    );

    const retry = await screen.findByRole("button", { name: "다시 시도" });
    await userEvent.click(retry);

    expect(await screen.findByText("앱 본문")).toBeInTheDocument();
    expect(wait).toHaveBeenCalledTimes(2);
  });

  describe("slow wake-up hint", () => {
    afterEach(() => {
      vi.useRealTimers();
    });

    it("adds a 'can take up to 2 minutes' hint only after 40 seconds of waiting", async () => {
      vi.useFakeTimers();
      const wait = vi.fn(() => new Promise<void>(() => {}));
      render(
        <BackendGate wait={wait}>
          <p>앱 본문</p>
        </BackendGate>,
      );
      const hint = /최대 2분/;

      await act(async () => {
        await vi.advanceTimersByTimeAsync(39_000);
      });
      expect(screen.queryByText(hint)).not.toBeInTheDocument();

      await act(async () => {
        await vi.advanceTimersByTimeAsync(1_000);
      });
      expect(screen.getByText(hint)).toBeInTheDocument();
      expect(screen.getByText("서버를 깨우는 중…")).toBeInTheDocument();
    });

    it("hides the hint again after a retry restarts the wait", async () => {
      vi.useFakeTimers();
      const wait = vi
        .fn<() => Promise<void>>()
        .mockImplementationOnce(() => new Promise<void>((_, reject) => setTimeout(() => reject(new Error("down")), 45_000)))
        .mockImplementation(() => new Promise<void>(() => {}));
      render(
        <BackendGate wait={wait}>
          <p>앱 본문</p>
        </BackendGate>,
      );

      await act(async () => {
        await vi.advanceTimersByTimeAsync(45_000);
      });
      expect(screen.getByRole("alert")).toHaveTextContent("다시 시도");
      expect(screen.getByRole("alert")).toHaveTextContent("아직 준비되지 않았습니다");

      await act(async () => {
        screen.getByRole("button", { name: "다시 시도" }).click();
      });
      expect(screen.getByText("서버를 깨우는 중…")).toBeInTheDocument();
      expect(screen.queryByText(/최대 2분/)).not.toBeInTheDocument();
    });
  });
});
