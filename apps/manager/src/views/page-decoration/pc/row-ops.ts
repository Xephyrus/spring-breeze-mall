import { compWidthRatio } from "@spring-breeze/shared";
import type { PcComponent, PcRow } from "../types";

/**
 * PC 装修行操作纯函数。
 *
 * 从 `pc/index.vue` 抽出：行高规范化、同行宽度合计、能否合并到上一行、合并结果。
 */

/** 自适应高度组件：这些类型不应保留历史写死的行高 */
export const AUTO_HEIGHT_COMP_TYPES = [
  "goodsGrid",
  "gridFloor",
  "bannerFloor",
  "goodsBar",
  "channelFloor",
  "goodsList",
  "recommendFeed",
  "articleContent",
  "brandWall",
  "channelGrid",
  "couponList",
] as const;

/** 历史遗留的固定行高（数字/字符串都要清掉） */
export const LEGACY_ROW_HEIGHTS = [
  40,
  "40",
  280,
  "280",
  420,
  "420",
  560,
  "560",
  620,
  "620",
  980,
  "980",
  1270,
  "1270",
] as const;

/** 合计组件 widthRatio（委托 shared.compWidthRatio，避免与自动规范化漂移） */
export function sumWidthRatio(components: PcComponent[] | null | undefined): number {
  return (components || []).reduce((sum, c) => sum + compWidthRatio(c), 0);
}

/**
 * 规范化行列表：
 * - height 为 40 的历史值清空
 * - 含自适应组件且 height 落在 legacy 集合时清空
 * 就地改 rowStyle（与原实现一致），返回过滤后的数组。
 */
export function normalizeRows(list: PcRow[] | null | undefined): PcRow[] {
  if (!Array.isArray(list)) return [];
  const legacy = new Set(LEGACY_ROW_HEIGHTS.map(String));
  const normalized: PcRow[] = [];
  list.forEach((r) => {
    if (!r) return;
    if (r.rowStyle) {
      if (r.rowStyle.height === 40 || r.rowStyle.height === "40") {
        r.rowStyle.height = "";
      }
      const hasAutoComp =
        Array.isArray(r.components) &&
        r.components.some((c) => (AUTO_HEIGHT_COMP_TYPES as readonly string[]).includes(c?.type));
      if (hasAutoComp && legacy.has(String(r.rowStyle.height))) {
        r.rowStyle.height = "";
      }
    }
    normalized.push(r);
  });
  return normalized;
}

/** 两行宽度合计 ≤ 101 时可同行合并 */
export function canMergeRows(
  prevRow: PcRow | null | undefined,
  curRow: PcRow | null | undefined,
): boolean {
  if (!prevRow || !curRow) return false;
  return sumWidthRatio(prevRow.components) + sumWidthRatio(curRow.components) <= 101;
}

/** 按列表下标判断能否与上一行合并 */
export function canMergeWithPrev(list: PcRow[], rIndex: number): boolean {
  if (rIndex <= 0) return false;
  return canMergeRows(list[rIndex - 1], list[rIndex]);
}

/**
 * 合并当前行组件到上一行，删除当前行。
 * 不能合并时返回 null；成功返回新列表与合并后行 id。
 */
export function mergeRowWithPrev(
  list: PcRow[],
  rIndex: number,
): { list: PcRow[]; selectedRowId: string } | null {
  if (!canMergeWithPrev(list, rIndex)) return null;
  const next = list.slice();
  const prevRow = { ...next[rIndex - 1], components: [...(next[rIndex - 1].components || [])] };
  const curRow = next[rIndex];
  prevRow.components.push(...(curRow.components || []));
  next[rIndex - 1] = prevRow;
  next.splice(rIndex, 1);
  return { list: next, selectedRowId: prevRow.id };
}

/**
 * 同行剩余宽度 → 建议 widthRatio。
 * 与 `handleAppendComponent` 里的分段一致。
 */
export function suggestWidthRatio(remaining: number): string | null {
  if (remaining >= 48 && remaining <= 52) return "50%";
  if (remaining >= 30 && remaining <= 35) return "33.33%";
  if (remaining >= 15 && remaining <= 20) return "16.67%";
  if (remaining >= 60 && remaining <= 70) return "66.67%";
  return null;
}
