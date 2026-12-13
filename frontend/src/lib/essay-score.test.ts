import { describe, expect, it } from "vitest";
import { sumChecked } from "./essay-score";

const items = [
  { point: "a", weight: 30 },
  { point: "b", weight: 25 },
  { point: "c", weight: 25 },
  { point: "d", weight: 20 },
];

describe("sumChecked", () => {
  it("sums the weights of checked items only", () => {
    expect(sumChecked(items, [true, false, false, true])).toBe(50);
  });

  it("is 0 when nothing is checked and the full weight when everything is", () => {
    expect(sumChecked(items, [false, false, false, false])).toBe(0);
    expect(sumChecked(items, [true, true, true, true])).toBe(100);
  });

  it("treats missing flags as unchecked", () => {
    expect(sumChecked(items, [true])).toBe(30);
  });
});
