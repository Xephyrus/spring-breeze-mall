import { describe, expect, it } from "vitest";
import { formatPrice, unitPrice } from "../src/money";

describe("formatPrice / unitPrice", () => {
  it("formats numbers with thousands separators", () => {
    expect(formatPrice(1234.5)).toBe("1,234.50");
    expect(formatPrice("99")).toBe("99.00");
  });

  it("empty / invalid → 0.00", () => {
    expect(formatPrice(null)).toBe("0.00");
    expect(formatPrice("")).toBe("0.00");
    expect(formatPrice("x")).toBe("0.00");
  });

  it("unitPrice prepends unit and supports before/after", () => {
    expect(unitPrice(1234.5, "￥")).toBe("￥1,234.50");
    expect(unitPrice(12.34, "", "before")).toBe("12");
    expect(unitPrice(12.34, "", "after")).toBe("34");
  });
});
