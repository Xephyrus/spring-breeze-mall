import { describe, expect, it } from "vitest";
import { createComponent, createRow, DEFAULT_ROW_STYLE } from "./config";

/**
 * PC 装修：从组件定义生成行/组件实例。
 *
 * createComponent 必须深拷贝默认值，否则改一个实例会污染定义表；
 * createRow 要区分「定义」与「已有实例」，并带上 defaultRowHeight。
 */
describe("createComponent", () => {
  it("深拷贝 defaultOptions / defaultComponentStyle，并补齐缺省样式字段", () => {
    const def = {
      type: "topBar",
      name: "快捷栏",
      icon: "Menu",
      defaultOptions: { welcomeText: "欢迎", nested: { a: 1 } },
      defaultComponentStyle: { backgroundColor: "#f8fafc", height: 36 },
    };
    const cmp = createComponent(def);

    expect(cmp.id).toMatch(/^cmp_/);
    expect(cmp.type).toBe("topBar");
    expect(cmp.name).toBe("快捷栏");
    expect(cmp.options).toEqual(def.defaultOptions);
    expect(cmp.options).not.toBe(def.defaultOptions);
    (cmp.options as { nested: { a: number } }).nested.a = 99;
    expect(def.defaultOptions.nested.a).toBe(1);

    expect(cmp.componentStyle).toMatchObject({
      backgroundColor: "#f8fafc",
      height: 36,
      margin: [0, 0, 0, 0],
      padding: [0, 0, 0, 0],
      radius: [0, 0, 0, 0],
      widthRatio: "100%",
      backgroundImage: "",
    });
    expect(cmp.componentStyle).not.toBe(def.defaultComponentStyle);
  });

  it("空定义时仍给出可渲染的默认样式", () => {
    const cmp = createComponent({ type: "custom", name: "x" });
    expect(cmp.componentStyle.backgroundColor).toBe("#ffffff");
    expect(cmp.componentStyle.widthRatio).toBe("100%");
    expect(cmp.options).toEqual({});
  });
});

describe("createRow", () => {
  it("createRow(null) 生成空行与默认 rowStyle", () => {
    const row = createRow(null);
    expect(row.id).toMatch(/^row_/);
    expect(row.components).toEqual([]);
    expect(row.rowStyle).toEqual({ ...DEFAULT_ROW_STYLE });
  });

  it("传入组件定义时内部 createComponent，并应用 defaultRowHeight", () => {
    const def = {
      type: "topBar",
      name: "快捷栏",
      icon: "Menu",
      defaultRowHeight: 40,
      defaultOptions: { welcomeText: "hi" },
      defaultComponentStyle: {},
    };
    const row = createRow(def);
    expect(row.components).toHaveLength(1);
    expect(row.components[0].id).toMatch(/^cmp_/);
    expect(row.components[0].type).toBe("topBar");
    expect(row.components[0].options).toEqual({ welcomeText: "hi" });
    expect(row.rowStyle.height).toBe("40");
  });

  it("传入已有实例时不二次包装，按 type 查 definition 高度", () => {
    const existing = {
      id: "cmp_keep",
      type: "topBar",
      name: "快捷栏",
      componentStyle: { backgroundColor: "#fff" },
      options: { welcomeText: "已有" },
    };
    const row = createRow(existing);
    expect(row.components).toHaveLength(1);
    expect(row.components[0]).toBe(existing);
    // COMPONENT_DEFINITIONS 里 topBar.defaultRowHeight = 40
    expect(row.rowStyle.height).toBe("40");
  });
});
