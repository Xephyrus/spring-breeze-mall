import { describe, expect, it, vi } from "vitest";
import {
  compWidthRatio,
  DECORATE_ROW_WIDTH_LIMIT,
  normalizeDecorationRows,
  type NormalizeRowLike,
} from "../src/decorate-normalize-rows";

type Row = NormalizeRowLike & {
  id: string | number;
  components: Array<{
    id: string | number;
    componentStyle?: { widthRatio?: number | string | null };
  }>;
};

function row(
  id: string | number,
  widths: Array<number | string | undefined | null>,
  ids?: Array<string | number>,
): Row {
  return {
    id,
    components: widths.map((w, i) => ({
      id: ids?.[i] ?? `${id}-c${i}`,
      componentStyle: w === undefined ? undefined : { widthRatio: w },
    })),
  };
}

function emptyRow(id: string | number): Row {
  return { id, components: [] };
}

function run(
  rows: Row[],
  state: { selectedRowId: string | number | null; selectedCompId: string | number | null },
  createRow: () => Row = () => emptyRow(`n_${Math.random().toString(36).slice(2, 7)}`),
  markDirty: () => void = vi.fn(),
  normalizing: { value: boolean } = { value: false },
) {
  normalizeDecorationRows(
    rows,
    () => state.selectedRowId,
    (id) => {
      state.selectedRowId = id;
    },
    () => state.selectedCompId,
    createRow,
    markDirty,
    normalizing,
  );
  return { rows, state, markDirty };
}

describe("normalizeDecorationRows 逻辑", () => {
  it("清理多行中的空白行，选中空白行时迁到邻居（优先下一行）", () => {
    const rows = [emptyRow("e0"), row("r1", [100]), emptyRow("e2")];
    const state = { selectedRowId: "e0" as string | null, selectedCompId: null as string | null };
    const dirty = vi.fn();
    run(rows, state, () => emptyRow("x"), dirty);
    expect(rows.map((r) => r.id)).toEqual(["r1"]);
    expect(state.selectedRowId).toBe("r1");
    expect(dirty).toHaveBeenCalledTimes(1);
  });

  it("删首行空白且选中该行时，不得把选中钉在已删除 id 上", () => {
    const rows = [emptyRow("gone"), row("keep", [50, 50])];
    const state = { selectedRowId: "gone" as string | null, selectedCompId: null as string | null };
    run(rows, state);
    expect(rows.map((r) => r.id)).toEqual(["keep"]);
    expect(state.selectedRowId).toBe("keep");
  });

  it("单行空白不删除", () => {
    const rows = [emptyRow("only")];
    const dirty = vi.fn();
    run(rows, { selectedRowId: "only", selectedCompId: null }, () => emptyRow("x"), dirty);
    expect(rows).toHaveLength(1);
    expect(dirty).not.toHaveBeenCalled();
  });

  it("超宽拆行：60+60 → 两行，选中组件跟到新行", () => {
    let seq = 0;
    const create = (): Row => ({ id: `nr_${++seq}`, components: [] });
    const rows = [row("r1", [60, 60], ["c1", "c2"])];
    const state = { selectedRowId: "r1" as string | null, selectedCompId: "c2" as string | null };
    run(rows, state, create);
    expect(rows).toHaveLength(2);
    expect(rows[0].components.map((c) => c.id)).toEqual(["c1"]);
    expect(rows[1].components.map((c) => c.id)).toEqual(["c2"]);
    expect(state.selectedRowId).toBe("nr_1");
  });

  it("首个组件自身超宽时剥离后续，而不是整行粘住", () => {
    let seq = 0;
    const create = (): Row => ({ id: `nr_${++seq}`, components: [] });
    // 历史实现会因 splitIdx===0 直接跳过，留下 [120,30]
    const rows = [row("r1", [120, 30], ["big", "tail"])];
    const state = { selectedRowId: "r1" as string | null, selectedCompId: "tail" as string | null };
    run(rows, state, create);
    expect(rows).toHaveLength(2);
    expect(rows[0].components.map((c) => c.id)).toEqual(["big"]);
    expect(rows[1].components.map((c) => c.id)).toEqual(["tail"]);
    expect(state.selectedRowId).toBe("nr_1");
  });

  it("连续超宽组件会拆成多行（120×3）", () => {
    let seq = 0;
    const create = (): Row => ({ id: `nr_${++seq}`, components: [] });
    const rows = [row("r1", [120, 120, 120], ["a", "b", "c"])];
    run(rows, { selectedRowId: null, selectedCompId: null }, create);
    expect(rows).toHaveLength(3);
    expect(rows.map((r) => r.components.map((c) => c.id))).toEqual([["a"], ["b"], ["c"]]);
  });

  it("50+50 邻行合并，选中被吞行时迁到保留行", () => {
    const rows = [row("a", [50], ["a1"]), row("b", [50], ["b1"])];
    const state = { selectedRowId: "b" as string | null, selectedCompId: null as string | null };
    run(rows, state);
    expect(rows).toHaveLength(1);
    expect(rows[0].components.map((c) => c.id)).toEqual(["a1", "b1"]);
    expect(state.selectedRowId).toBe("a");
  });

  it("1/3 + 1/3 + 1/3 链式合并为一行", () => {
    const rows = [
      row("r1", [33.33], ["c1"]),
      row("r2", [33.33], ["c2"]),
      row("r3", [33.33], ["c3"]),
    ];
    run(rows, { selectedRowId: null, selectedCompId: null });
    expect(rows).toHaveLength(1);
    expect(rows[0].components).toHaveLength(3);
  });

  it("100+100 不合并；未变更不 markDirty", () => {
    const rows = [row("a", [100]), row("b", [100])];
    const dirty = vi.fn();
    run(rows, { selectedRowId: null, selectedCompId: null }, () => emptyRow("x"), dirty);
    expect(rows).toHaveLength(2);
    expect(dirty).not.toHaveBeenCalled();
  });

  it("拆开后不应再被合并回去（60+60）", () => {
    let seq = 0;
    const create = (): Row => ({ id: `nr_${++seq}`, components: [] });
    const rows = [row("r1", [60, 60], ["c1", "c2"])];
    run(rows, { selectedRowId: null, selectedCompId: null }, create);
    expect(rows).toHaveLength(2);
  });

  it("重入锁：normalizing=true 时直接返回", () => {
    const rows = [row("a", [50]), row("b", [50])];
    const dirty = vi.fn();
    run(rows, { selectedRowId: null, selectedCompId: null }, () => emptyRow("x"), dirty, {
      value: true,
    });
    expect(rows).toHaveLength(2);
    expect(dirty).not.toHaveBeenCalled();
  });

  it("缺省 widthRatio 按 100 计，两行默认满宽不合并", () => {
    const rows = [row("a", [undefined]), row("b", [undefined])];
    run(rows, { selectedRowId: null, selectedCompId: null });
    expect(rows).toHaveLength(2);
  });

  it("单个超宽组件无法再拆，保持原样", () => {
    const rows = [row("r1", [200], ["only"])];
    const dirty = vi.fn();
    run(rows, { selectedRowId: null, selectedCompId: null }, () => emptyRow("x"), dirty);
    expect(rows).toHaveLength(1);
    expect(rows[0].components).toHaveLength(1);
    expect(dirty).not.toHaveBeenCalled();
  });

  it("阈值与手动合并一致：合计 ≤ 101 可并存/可合并", () => {
    expect(DECORATE_ROW_WIDTH_LIMIT).toBe(101);
    // 50.6 + 50.4 = 101：不应拆；邻行同宽应合并
    const together = [row("r1", [50.6, 50.4], ["a", "b"])];
    run(together, { selectedRowId: null, selectedCompId: null });
    expect(together).toHaveLength(1);
    expect(together[0].components).toHaveLength(2);

    const neighbors = [row("a", [50.6], ["a1"]), row("b", [50.4], ["b1"])];
    run(neighbors, { selectedRowId: null, selectedCompId: null });
    expect(neighbors).toHaveLength(1);
    expect(neighbors[0].components.map((c) => c.id)).toEqual(["a1", "b1"]);
  });

  it("显式 widthRatio=0 不得被当成 100", () => {
    expect(compWidthRatio({ componentStyle: { widthRatio: 0 } })).toBe(0);
    expect(compWidthRatio({ componentStyle: { widthRatio: "0%" } })).toBe(0);
    expect(compWidthRatio({ componentStyle: { widthRatio: "50%" } })).toBe(50);
    expect(compWidthRatio({})).toBe(100);
    expect(compWidthRatio({ componentStyle: { widthRatio: "nope" } })).toBe(100);

    // 0 + 50 邻行应可合并（历史 || 100 会把 0 当成满宽而拒绝）
    const rows = [row("a", [0], ["a1"]), row("b", [50], ["b1"])];
    run(rows, { selectedRowId: null, selectedCompId: null });
    expect(rows).toHaveLength(1);
    expect(rows[0].components.map((c) => c.id)).toEqual(["a1", "b1"]);
  });

  it("行/组件 id 数字与字符串应视为同一选中", () => {
    let seq = 0;
    const create = (): Row => ({ id: `nr_${++seq}`, components: [] });
    const rows = [row(1, [60, 60], [10, 20])];
    const state = { selectedRowId: "1" as string | null, selectedCompId: "20" as string | null };
    run(rows, state, create);
    expect(rows).toHaveLength(2);
    expect(state.selectedRowId).toBe("nr_1");
  });

  it("id 为数字 0 时删空白行不得把选中写成 null", () => {
    const rows = [emptyRow(0), row(1, [100])];
    const state = { selectedRowId: 0 as string | number | null, selectedCompId: null as string | null };
    run(rows, state);
    expect(rows.map((r) => r.id)).toEqual([1]);
    expect(state.selectedRowId).toBe(1);
  });
});
