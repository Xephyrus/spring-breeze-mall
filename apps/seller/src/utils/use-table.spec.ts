import { describe, expect, it, vi, beforeEach, afterEach } from "vitest";
import { flushPromises } from "@vue/test-utils";
import { useTable } from "./use-table";

function okPage<T>(records: T[], total = records.length) {
  return Promise.resolve({
    success: true,
    result: { records, total },
    code: 200,
    message: "ok",
  });
}

describe("useTable", () => {
  beforeEach(() => {
    vi.useFakeTimers();
  });
  afterEach(() => {
    vi.useRealTimers();
  });

  it("immediate=false 时不自动请求", async () => {
    const fetcher = vi.fn(() => okPage([{ id: 1 }]));
    const { data, total } = useTable(fetcher, { immediate: false });
    await flushPromises();
    expect(fetcher).not.toHaveBeenCalled();
    expect(data.value).toEqual([]);
    expect(total.value).toBe(0);
  });

  it("getDataList 写入 records / total", async () => {
    const fetcher = vi.fn(() => okPage([{ id: 1 }, { id: 2 }], 2));
    const { data, total, getDataList, loading } = useTable(fetcher, { immediate: false });
    const p = getDataList();
    expect(loading.value).toBe(true);
    await p;
    expect(loading.value).toBe(false);
    expect(data.value).toEqual([{ id: 1 }, { id: 2 }]);
    expect(total.value).toBe(2);
  });

  it("handleSearch 重置到第 1 页再查询", async () => {
    const fetcher = vi.fn(() => okPage([]));
    const { searchForm, handleSearch } = useTable(fetcher, {
      immediate: false,
      pageSize: 20,
      form: { keyword: "" },
    });
    searchForm.pageNumber = 3;
    searchForm.keyword = "abc";
    await handleSearch();
    expect(searchForm.pageNumber).toBe(1);
    expect(fetcher).toHaveBeenCalledWith(
      expect.objectContaining({ pageNumber: 1, pageSize: 20, keyword: "abc" })
    );
  });

  it("只采纳最后一次请求结果（并发保护）", async () => {
    let resolveFirst!: (v: unknown) => void;
    let resolveSecond!: (v: unknown) => void;
    const fetcher = vi
      .fn()
      .mockImplementationOnce(
        () =>
          new Promise((resolve) => {
            resolveFirst = resolve;
          })
      )
      .mockImplementationOnce(
        () =>
          new Promise((resolve) => {
            resolveSecond = resolve;
          })
      );

    const { data, total, getDataList } = useTable(fetcher, { immediate: false });
    const p1 = getDataList();
    const p2 = getDataList();

    resolveSecond(
      okPage([{ id: "second" }], 1) as unknown as Awaited<ReturnType<typeof okPage>>
    );
    await p2;
    expect(data.value).toEqual([{ id: "second" }]);
    expect(total.value).toBe(1);

    resolveFirst(okPage([{ id: "first" }], 9) as unknown as Awaited<ReturnType<typeof okPage>>);
    await p1;
    // 旧请求回来后不应覆盖
    expect(data.value).toEqual([{ id: "second" }]);
    expect(total.value).toBe(1);
  });
});
