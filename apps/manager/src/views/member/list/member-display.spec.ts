import { describe, expect, it } from "vitest";
import { avatarFallback, memberName, purgeConfirmText, showUsername } from "./member-display";
import type { MemberRecycleRow } from "@/types/vo/member";

/** 造一名回收站会员；默认只有 id，其余字段按用例补 */
function row(partial: Partial<MemberRecycleRow> = {}): MemberRecycleRow {
  return { id: 1, ...partial } as MemberRecycleRow;
}

/**
 * 回收站列表展示逻辑的单元测试。
 *
 * 这三处兜底是运营看列表时最直接的判断依据：显示成空、头像空一片、
 * 或者看不出是哪个账号，都会导致误删。所以把边界写死。
 */
describe("member-display", () => {
  describe("memberName", () => {
    it("优先昵称", () => {
      expect(memberName(row({ nickName: "小明", username: "user001" }))).toBe("小明");
    });

    it("没有昵称时退回用户名", () => {
      expect(memberName(row({ username: "user001" }))).toBe("user001");
    });

    it("两者都没有时给短横线，而不是空串", () => {
      expect(memberName(row({ nickName: "", username: "" }))).toBe("-");
      expect(memberName(row())).toBe("-");
    });
  });

  describe("showUsername", () => {
    it("昵称与用户名都在且不同，才显示副标题", () => {
      expect(showUsername(row({ nickName: "小明", username: "user001" }))).toBe(true);
    });

    it("昵称与用户名相同不显示（重复展示没意义）", () => {
      expect(showUsername(row({ nickName: "小明", username: "小明" }))).toBe(false);
    });

    it("缺昵称或缺用户名时不显示", () => {
      expect(showUsername(row({ username: "user001" }))).toBe(false);
      expect(showUsername(row({ nickName: "小明" }))).toBe(false);
    });
  });

  describe("avatarFallback", () => {
    it("取昵称首字", () => {
      expect(avatarFallback(row({ nickName: "小明", username: "user001" }))).toBe("小");
    });

    it("没有昵称时取用户名首字", () => {
      expect(avatarFallback(row({ username: "user001" }))).toBe("u");
    });

    it("都没有时退回「会」字，保证头像不空", () => {
      expect(avatarFallback(row())).toBe("会");
    });
  });

  describe("purgeConfirmText", () => {
    it("文案里带上会员名，避免误删说不清是谁", () => {
      expect(purgeConfirmText(row({ nickName: "小明" }))).toContain("小明");
      expect(purgeConfirmText(row({ nickName: "小明" }))).toContain("无法恢复");
    });

    it("没有名字时用短横线占位，文案仍然完整", () => {
      expect(purgeConfirmText(row())).toContain("「-」");
    });
  });
});
