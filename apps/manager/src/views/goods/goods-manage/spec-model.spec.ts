import { describe, expect, it } from "vitest";
import {
  buildPayload,
  categoryCount,
  isEditForm,
  normalizeValues,
  previewValues,
  restValueCount,
  SPEC_VALUE_MAX,
  toValueRows,
  validateValues,
} from "./spec-model";

/**
 * 规格列表页纯逻辑的单元测试。
 *
 * 这些规则的失败方式是「看起来没事、数据脏了」：空行被提交成空规格值、
 * 重复值让用户以为保存了两次、超长文本被后端截断。所以逐条钉住。
 */
describe("spec-model", () => {
  describe("规格值规整", () => {
    it("字符串数组去首尾空格并丢掉空项", () => {
      expect(normalizeValues([" 红色 ", "", "  ", "蓝色"])).toEqual(["红色", "蓝色"]);
    });

    it("兼容表单行对象 { value }", () => {
      expect(normalizeValues([{ value: " S " }, { value: "" }])).toEqual(["S"]);
    });

    it("非数组输入返回空数组，不抛异常", () => {
      expect(normalizeValues(undefined)).toEqual([]);
      expect(normalizeValues(null)).toEqual([]);
      expect(normalizeValues("红色" as unknown as unknown[])).toEqual([]);
    });
  });

  describe("表格预览折叠", () => {
    it("超过上限时只展示前 6 条", () => {
      const values = ["1", "2", "3", "4", "5", "6", "7", "8"];

      expect(previewValues(values)).toEqual(["1", "2", "3", "4", "5", "6"]);
      expect(restValueCount(values)).toBe(2);
    });

    it("未超过上限时没有剩余条数", () => {
      expect(restValueCount(["1", "2"])).toBe(0);
      expect(restValueCount(undefined)).toBe(0);
    });

    it("类目数量为 0 时显示短横线", () => {
      expect(categoryCount([])).toBe("-");
      expect(categoryCount(undefined)).toBe("-");
      expect(categoryCount(["a", "b"])).toBe("2 个");
    });
  });

  describe("编辑回填", () => {
    it("有规格值时逐条还原成表单行", () => {
      expect(toValueRows([" 红色 ", "蓝色"])).toEqual([{ value: "红色" }, { value: "蓝色" }]);
    });

    it("没有规格值时保留一行空行，保证能直接输入", () => {
      expect(toValueRows([])).toEqual([{ value: "" }]);
      expect(toValueRows(undefined)).toEqual([{ value: "" }]);
    });
  });

  describe("提交载荷", () => {
    it("名称去空格、规格值再规整一次", () => {
      const payload = buildPayload({
        specName: "  颜色  ",
        values: [{ value: "红色" }, { value: "  " }, { value: " 蓝色 " }],
      });

      expect(payload).toEqual({ specName: "颜色", values: ["红色", "蓝色"] });
    });

    it("有 id 视为编辑，空 id 视为新增", () => {
      expect(isEditForm({ id: 12, specName: "a", values: [] })).toBe(true);
      expect(isEditForm({ id: "", specName: "a", values: [] })).toBe(false);
      expect(isEditForm({ specName: "a", values: [] })).toBe(false);
    });
  });

  describe("规格值校验", () => {
    /** 执行校验，返回错误文案（无错返回 undefined） */
    function run(value: unknown): string | undefined {
      let message: string | undefined;
      validateValues(undefined, value, (error) => {
        message = error?.message;
      });
      return message;
    }

    it("全部为空时报「至少填写一个」", () => {
      expect(run([{ value: "" }, { value: "   " }])).toBe("请至少填写一个规格值");
      expect(run([])).toBe("请至少填写一个规格值");
      expect(run(undefined)).toBe("请至少填写一个规格值");
    });

    it("单个值超过 255 字符时报超长", () => {
      const long = "x".repeat(SPEC_VALUE_MAX + 1);
      expect(run([{ value: long }])).toContain("不能超过");
    });

    it("恰好 255 字符是允许的（边界）", () => {
      const justFit = "x".repeat(SPEC_VALUE_MAX);
      expect(run([{ value: justFit }])).toBeUndefined();
    });

    it("重复值（去空格后相同）报重复", () => {
      expect(run([{ value: "红色" }, { value: " 红色 " }])).toBe("规格值不能重复");
    });

    it("正常值通过校验", () => {
      expect(run([{ value: "红色" }, { value: "蓝色" }])).toBeUndefined();
    });

    it("空行不参与重复判断（空行已被过滤）", () => {
      expect(run([{ value: "红色" }, { value: "" }])).toBeUndefined();
    });
  });
});
