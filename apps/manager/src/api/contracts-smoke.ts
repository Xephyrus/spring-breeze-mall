/**
 * 契约类型冒烟：证明 packages/shared/src/contracts 里的生成类型能被前端按路径别名消费。
 *
 * 这里的类型别名一旦对不上（快照换了、生成物没更新、别名配错），`typecheck` 会先报错，
 * 比等到某个页面的运行时才发现要早得多。
 *
 * 用法示例：
 *   import type { BrandListResponse } from "@/api/contracts.smoke";
 *   const res: BrandListResponse = await getRequest("/goods/brand/all");
 *   res.result?.forEach((brand) => brand.brandName);
 */

import type { components, paths } from "@spring-breeze/shared/contracts/manager";

/** 实体类型：直接取 schema，避免前端再手写一份 BrandItem */
export type BrandVO = components["schemas"]["BrandVO"];

/**
 * 接口响应类型：用「路径 + 方法」定位，而不是 operationId。
 * operationId 由 springdoc 按方法名生成，重名时会加 `_2`/`_3` 后缀，
 * 新增一个同名方法就会让所有后缀漂移；路径是稳定的。
 */
export type BrandListResponse =
  paths["/manager/goods/brand/all"]["get"]["responses"][200]["content"]["*/*"];

/** 解出 result 段：即 `BrandVO[] | undefined` */
export type BrandListResult = NonNullable<BrandListResponse["result"]>;

/** 编译期校验：响应体形状与生成的类型一致（字段缺失/改名会在这里报错） */
export const brandListResponseSkeleton: BrandListResponse = {
  success: true,
  code: 200,
  result: [],
};

/** 编译期校验：`result` 的元素确实是 BrandVO */
export const firstBrandName = (rows: BrandListResult): string | undefined => rows[0]?.name;
