import { describe, expect, it } from "vitest";
import { backendHeaders } from "./proxy";

describe("backendHeaders", () => {
  it("adds the edge secret when configured", () => {
    const h = backendHeaders(new Headers({ accept: "application/json" }), "s3cret");
    expect(h.get("x-edge-secret")).toBe("s3cret");
    expect(h.get("accept")).toBe("application/json");
  });

  it("replaces a client-supplied secret header", () => {
    const h = backendHeaders(new Headers({ "x-edge-secret": "forged" }), "s3cret");
    expect(h.get("x-edge-secret")).toBe("s3cret");
  });

  it("drops a client-supplied secret header when none is configured", () => {
    const h = backendHeaders(new Headers({ "x-edge-secret": "forged" }), undefined);
    expect(h.has("x-edge-secret")).toBe(false);
  });

  it("treats an empty secret as not configured", () => {
    expect(backendHeaders(new Headers(), "").has("x-edge-secret")).toBe(false);
  });
});
