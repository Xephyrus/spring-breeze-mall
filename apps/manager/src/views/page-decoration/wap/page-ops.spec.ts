import { describe, expect, it } from "vitest";
import {
  PAGE_SETTING_DEFAULTS,
  buildCanvasStyle,
  buildModelGroups,
  buildTitleBarStyle,
  cloneModel,
  copyFloorAt,
  mergePageData,
  moveFloorAt,
  packageFloorModel,
  resolveInsertModel,
  safeParsePageData,
  toggleFloorHidden,
  type ComponentModel,
} from "./page-ops";

/**
 * H5 装修交互层：合并页面设置、魔方默认风格、楼层克隆/移动/复制、画布样式。
 * 这些曾埋在 index.vue 里，拖拽与点击路径不一致会出「魔方没图」类问题。
 */
const catalog: ComponentModel[] = [
  {
    type: "leftOneRightTwo",
    name: "左一右二",
    drawer: true,
    options: { list: [{ img: "a.png" }, { img: "b.png" }, { img: "c.png" }] },
  },
  {
    type: "tpl_ad_list",
    name: "图片魔方",
    group: "base",
    options: { list: [{ img: "" }] },
  },
  {
    type: "menu",
    name: "宫格导航",
    group: "base",
    options: { list: [] },
  },
  {
    type: "coupon",
    name: "优惠券",
    group: "marketing",
    options: {},
  },
];

describe("safeParsePageData / mergePageData", () => {
  it("空值与合法 JSON", () => {
    expect(safeParsePageData(null)).toBeNull();
    expect(safeParsePageData("")).toBeNull();
    expect(safeParsePageData('{"title":"首页","list":[]}')).toEqual({
      title: "首页",
      list: [],
    });
    expect(safeParsePageData({ title: "已解析", list: [] })).toEqual({
      title: "已解析",
      list: [],
    });
  });

  it("非法 JSON 抛错", () => {
    expect(() => safeParsePageData("{bad")).toThrow();
  });

  it("合并时补页面设置默认值，list 非数组置空", () => {
    expect(mergePageData(null)).toEqual({ ...PAGE_SETTING_DEFAULTS, list: [] });
    expect(mergePageData({ title: "双11", list: "x" as unknown as [] })).toMatchObject({
      title: "双11",
      bgColor: "#F5F5F5",
      list: [],
    });
    const floors = [{ type: "menu", options: {} }];
    expect(mergePageData({ list: floors }).list).toBe(floors);
  });
});

describe("resolveInsertModel / cloneModel / packageFloorModel", () => {
  it("普通组件原样返回；魔方落到左一右二", () => {
    const menu = catalog.find((m) => m.type === "menu")!;
    expect(resolveInsertModel(menu, catalog)).toBe(menu);

    const cube = catalog.find((m) => m.type === "tpl_ad_list")!;
    const resolved = resolveInsertModel(cube, catalog);
    expect(resolved.type).toBe("leftOneRightTwo");
    expect((resolved.options as { list: unknown[] }).list).toHaveLength(3);
  });

  it("catalog 无左一右二时魔方回退自身", () => {
    const cube = catalog.find((m) => m.type === "tpl_ad_list")!;
    expect(resolveInsertModel(cube, [cube]).type).toBe("tpl_ad_list");
  });

  it("cloneModel 深拷贝并写入 key/model，魔方走默认风格", () => {
    const cube = catalog.find((m) => m.type === "tpl_ad_list")!;
    const cloned = cloneModel(cube, catalog, "k1");
    expect(cloned.type).toBe("leftOneRightTwo");
    expect(cloned.key).toBe("k1");
    expect(cloned.model).toBe("leftOneRightTwo_k1");
    expect(cloned.options).not.toBe(catalog.find((m) => m.type === "leftOneRightTwo")!.options);
  });

  it("packageFloorModel 与 clone 同样解析魔方", () => {
    const cube = catalog.find((m) => m.type === "tpl_ad_list")!;
    const floor = packageFloorModel(cube, catalog, "drag1");
    expect(floor.type).toBe("leftOneRightTwo");
    expect(floor.key).toBe("drag1");
    expect(floor.model).toBe("leftOneRightTwo_drag1");
  });
});

describe("copyFloorAt / moveFloorAt / toggleFloorHidden", () => {
  const list = [
    { type: "menu", key: "a", options: {} },
    { type: "coupon", key: "b", options: {} },
    { type: "title", key: "c", options: {} },
  ];

  it("复制到下一格并换新 key", () => {
    const result = copyFloorAt(list, 0, "copy_key");
    expect(result.list).toHaveLength(4);
    expect(result.selected).toBe(1);
    expect(result.list[1].key).toBe("copy_key");
    expect(result.list[1].model).toBe("menu_copy_key");
    expect(result.list[0].key).toBe("a");
  });

  it("上移下移；越界返回 null", () => {
    expect(moveFloorAt(list, 0, -1)).toBeNull();
    expect(moveFloorAt(list, 2, 1)).toBeNull();

    const down = moveFloorAt(list, 0, 1)!;
    expect(down.list.map((i) => i.key)).toEqual(["b", "a", "c"]);
    expect(down.selected).toBe(1);

    const up = moveFloorAt(list, 2, -1)!;
    expect(up.list.map((i) => i.key)).toEqual(["a", "c", "b"]);
    expect(up.selected).toBe(1);
  });

  it("切换 hidden", () => {
    const item: ComponentModel = { type: "menu", options: {} };
    expect(toggleFloorHidden(item)).toBe(true);
    expect(item.hidden).toBe(true);
    expect(toggleFloorHidden(item)).toBe(false);
  });
});

describe("buildCanvasStyle / buildTitleBarStyle / buildModelGroups", () => {
  it("纯色背景与图片背景（含 fill 映射）", () => {
    expect(
      buildCanvasStyle({ bgType: "color", bgColor: "#eee", bgImage: "", bgFill: "stretch" }),
    ).toEqual({
      backgroundColor: "#eee",
    });
    expect(
      buildCanvasStyle({
        bgType: "image",
        bgImage: "https://x/a.png",
        bgFill: "cover",
        bgColor: "#111",
      }),
    ).toMatchObject({
      backgroundImage: "url(https://x/a.png)",
      backgroundSize: "cover",
      backgroundColor: "#111",
    });
  });

  it("标题栏文字色随 titleColor", () => {
    expect(buildTitleBarStyle({ topColor: "#f00", titleColor: "black" })).toEqual({
      background: "#f00",
      color: "#000",
    });
    expect(buildTitleBarStyle({ topColor: "", titleColor: "white" }).color).toBe("#fff");
  });

  it("分组过滤 drawer 风格", () => {
    const groups = buildModelGroups(catalog);
    const base = groups.find((g) => g.key === "base")!;
    expect(base.list.map((m) => m.type)).toEqual(["tpl_ad_list", "menu"]);
    expect(base.list.some((m) => m.type === "leftOneRightTwo")).toBe(false);
    expect(groups.find((g) => g.key === "marketing")!.list).toHaveLength(1);
  });
});
