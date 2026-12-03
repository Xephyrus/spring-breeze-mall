import { describe, expect, it, vi } from "vitest";

vi.mock("../use-live-setting", () => ({
  resolveImConfigFromDetail: vi.fn(),
}));

vi.mock("../../utils/generate-test-user-sig", () => ({
  genTestUserSig: vi.fn(() => ({ userSig: "generated" })),
}));

describe("resolveImCredentials", () => {
  it("缺 sdkAppId / 缺凭证时报错；有 userSig 或 secretKey 则成功", async () => {
    const { resolveImConfigFromDetail } = await import("../use-live-setting");
    const { genTestUserSig } = await import("../../utils/generate-test-user-sig");
    const { resolveImCredentials } = await import("./im-auth");
    const resolve = vi.mocked(resolveImConfigFromDetail);

    resolve.mockReturnValue({ sdkAppId: 0, secretKey: "", userSig: "" });
    expect(resolveImCredentials({})).toEqual({
      ok: false,
      error: "直播间详情缺少 IM SDK APPID",
    });

    resolve.mockReturnValue({ sdkAppId: 1, secretKey: "", userSig: "" });
    expect(resolveImCredentials({})).toEqual({
      ok: false,
      error: "直播间详情缺少 IM 登录凭证",
    });

    resolve.mockReturnValue({ sdkAppId: 1, secretKey: "", userSig: "from-detail" });
    expect(resolveImCredentials({})).toEqual({
      ok: true,
      sdkAppId: 1,
      userSig: "from-detail",
    });

    resolve.mockReturnValue({ sdkAppId: 2, secretKey: "sk", userSig: "" });
    expect(resolveImCredentials({})).toEqual({ ok: true, sdkAppId: 2, userSig: "generated" });
    expect(genTestUserSig).toHaveBeenCalled();
  });
});
