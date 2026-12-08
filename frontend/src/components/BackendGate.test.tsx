import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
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
});
