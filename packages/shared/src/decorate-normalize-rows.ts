/**
 * PC 装修画布：自动清空白行 / 超宽拆行 / 邻行合并。
 * manager 与 seller 共用，组件状态通过显式参数注入。
 */

export interface NormalizeRowCompLike {
  id?: string | number | null;
  componentStyle?: { widthRatio?: string | number | null } | null;
}

export interface NormalizeRowLike {
  id?: string | number | null;
  components: NormalizeRowCompLike[];
}

/**
 * 宽度合计容差（百分比）。
 * 与各端 row-ops / 投放校验的 101 对齐，避免手动合并后被自动规范化立刻拆开。
 */
export const DECORATE_ROW_WIDTH_LIMIT = 101;

/** 解析组件 widthRatio；缺省/非法按 100，显式 0 保留为 0 */
export function compWidthRatio(c: NormalizeRowCompLike): number {
  const raw = c.componentStyle?.widthRatio;
  if (raw === null || raw === undefined || raw === "") return 100;
  const w = parseFloat(String(raw));
  if (!Number.isFinite(w) || w < 0) return 100;
  return w;
}

function sameId(
  a: string | number | null | undefined,
  b: string | number | null | undefined,
): boolean {
  if (a == null || b == null) return a == null && b == null;
  return String(a) === String(b);
}

/**
 * @param rows 可变的行列表（即 pageDocument.list）
 * @param getSelectedRowId 当前选中行 id
 * @param setSelectedRowId 写入选中行 id
 * @param getSelectedCompId 当前选中组件 id（只读）
 * @param createRow 创建空行工厂（各端自己的 createRow）
 * @param onModified 有变更时回调（如 markDirty）
 * @param normalizing 重入锁（组件持有，本函数读写 .value）
 */
export function normalizeDecorationRows<T extends NormalizeRowLike>(
  rows: T[],
  getSelectedRowId: () => string | number | null | undefined,
  setSelectedRowId: (id: string | number | null) => void,
  getSelectedCompId: () => string | number | null | undefined,
  createRow: () => T,
  onModified: () => void,
  normalizing: { value: boolean },
): void {
  if (normalizing.value) return;
  if (!Array.isArray(rows)) return;

  normalizing.value = true;
  try {
    let modified = false;

    // 1. 清理孤立的完全空白行（至少保留一行；单行空白不删）
    if (rows.length > 1) {
      for (let i = rows.length - 1; i >= 0; i--) {
        if (!rows[i].components || rows[i].components.length === 0) {
          if (rows.length <= 1) break;
          if (sameId(getSelectedRowId(), rows[i].id)) {
            // 删当前行时选中迁到「下一行，否则上一行」，避免 i===0 时落到即将删除的自身
            const fallback = rows[i + 1]?.id ?? rows[i - 1]?.id ?? null;
            setSelectedRowId(fallback);
          }
          rows.splice(i, 1);
          modified = true;
        }
      }
    }

    // 2. 单行组件总宽超标则拆到新行
    for (let i = 0; i < rows.length; i++) {
      const row = rows[i];
      if (!Array.isArray(row.components) || row.components.length <= 1) continue;

      let currentSum = 0;
      let splitIdx = -1;
      for (let c = 0; c < row.components.length; c++) {
        const w = compWidthRatio(row.components[c]);
        if (currentSum + w > DECORATE_ROW_WIDTH_LIMIT) {
          splitIdx = c;
          break;
        }
        currentSum += w;
      }

      if (splitIdx < 0) continue;

      // 首个组件自身已超宽：保留它在本行，把后续全部挪走（历史代码 splitIdx===0 时直接跳过，会把超宽项和后续粘在一起）
      const peelFrom = splitIdx === 0 ? 1 : splitIdx;
      if (peelFrom >= row.components.length) continue;

      const overflowComps = row.components.splice(peelFrom);
      if (overflowComps.length === 0) continue;

      const newRow = createRow();
      newRow.components = overflowComps as T["components"];
      rows.splice(i + 1, 0, newRow);
      const selectedCompId = getSelectedCompId();
      if (overflowComps.some((c) => sameId(c.id, selectedCompId))) {
        setSelectedRowId(newRow.id ?? null);
      }
      modified = true;
      // for 的 i++ 会落到刚插入的新行，继续检查是否还需再拆
    }

    // 3. 合并相邻未满一整行的行
    let i = 0;
    while (i < rows.length - 1) {
      const rowA = rows[i];
      const rowB = rows[i + 1];

      if (!rowA || !rowB || !Array.isArray(rowA.components) || !Array.isArray(rowB.components)) {
        i++;
        continue;
      }

      if (rowA.components.length === 0 || rowB.components.length === 0) {
        i++;
        continue;
      }

      const widthA = rowA.components.reduce((sum: number, c) => sum + compWidthRatio(c), 0);
      const widthB = rowB.components.reduce((sum: number, c) => sum + compWidthRatio(c), 0);

      if (widthA + widthB <= DECORATE_ROW_WIDTH_LIMIT) {
        rowA.components.push(...(rowB.components as T["components"]));
        if (sameId(getSelectedRowId(), rowB.id)) {
          setSelectedRowId(rowA.id ?? null);
        }
        rows.splice(i + 1, 1);
        modified = true;
        // 不递增 i，继续检查合并后的行是否还能再吸纳后续行
      } else {
        i++;
      }
    }

    if (modified) {
      onModified();
    }
  } finally {
    normalizing.value = false;
  }
}
