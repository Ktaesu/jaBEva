import { afterEach, describe, expect, it, vi } from "vitest";
import { ApiError, getCategories, getQuestionsBatch, submitAnswer, submitEssay } from "./api";

function mockFetch(response: Response) {
  const fn = vi.fn<typeof fetch>().mockResolvedValue(response);
  vi.stubGlobal("fetch", fn);
  return fn;
}

afterEach(() => {
  vi.unstubAllGlobals();
});

describe("api", () => {
  it("submitAnswer POSTs to the answer URL with a JSON body", async () => {
    const result = { correct: true, explanation: "ok", correctChoiceId: "c1" };
    const fn = mockFetch(Response.json(result));

    await expect(submitAnswer("q1", { choiceId: "c1" })).resolves.toEqual(result);

    const [url, init] = fn.mock.calls[0];
    expect(url).toBe("/api/questions/q1/answer");
    expect(init?.method).toBe("POST");
    expect(new Headers(init?.headers).get("Content-Type")).toBe("application/json");
    expect(JSON.parse(init?.body as string)).toEqual({ choiceId: "c1" });
  });

  it("submitEssay POSTs text and mode to the essay URL", async () => {
    const result = { mode: "AI", score: 70, correct: true, passScore: 70, items: [], modelAnswer: "m", explanation: "e" };
    const fn = mockFetch(Response.json(result));

    await expect(submitEssay("q 1", "내 답안", "AI")).resolves.toEqual(result);

    const [url, init] = fn.mock.calls[0];
    expect(url).toBe("/api/questions/q%201/essay");
    expect(init?.method).toBe("POST");
    expect(JSON.parse(init?.body as string)).toEqual({ text: "내 답안", mode: "AI" });
  });

  it("throws ApiError with status and the body message on non-2xx", async () => {
    mockFetch(Response.json({ error: "not_found", message: "no such question" }, { status: 404 }));

    const err = await submitAnswer("zz", { text: "x" }).catch((e: unknown) => e);
    expect(err).toBeInstanceOf(ApiError);
    expect(err).toMatchObject({ status: 404, message: "no such question" });
  });

  it("falls back to a generic message when the error body is not JSON", async () => {
    mockFetch(new Response("<html>bad gateway</html>", { status: 502 }));

    const err = await getCategories().catch((e: unknown) => e);
    expect(err).toBeInstanceOf(ApiError);
    expect((err as ApiError).status).toBe(502);
    expect((err as ApiError).message).toBeTruthy();
  });

  it("getQuestionsBatch POSTs ids", async () => {
    const fn = mockFetch(Response.json([]));
    await getQuestionsBatch(["a", "b"]);
    const [url, init] = fn.mock.calls[0];
    expect(url).toBe("/api/questions/batch");
    expect(JSON.parse(init?.body as string)).toEqual({ ids: ["a", "b"] });
  });
});
