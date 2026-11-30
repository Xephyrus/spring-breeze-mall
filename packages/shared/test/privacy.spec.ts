import { describe, expect, it } from "vitest";
import { secrecyMobile } from "../src/privacy";

describe("secrecyMobile", () => {
  it("masks middle 4 digits of 11-digit mobile", () => {
    expect(secrecyMobile("13888888888")).toBe("138****8888");
    expect(secrecyMobile(13888888888)).toBe("138****8888");
  });

  it("returns non-mobile as-is", () => {
    expect(secrecyMobile("010-12345678")).toBe("010-12345678");
    expect(secrecyMobile("")).toBe("");
  });
});
