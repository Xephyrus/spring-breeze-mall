/**
 * 直播模块的 VO。
 *
 * 这些类型不再手写：直接引用后端契约（`docs/openapi/manager.json` 生成的类型）。
 * 后端字段改名/改类型时，这里的引用会在 `typecheck` 阶段报错，而不是等到页面上取不到值。
 *
 * 字段层面的差异说明：
 * - 旧版手写类型里有 `goodsImage` / `name` / `quantity` 等后端并不返回的字段，
 *   视图靠 `??` 兜底，实际是死代码；映射后这些访问会报错，已随本次改动清理。
 * - 旧版用 `[key: string]: unknown` 兜底任意属性，等于放弃类型检查，这里一并去掉。
 */

import type { components } from "@spring-breeze/shared/contracts/manager";

type Schemas = components["schemas"];

/** 直播间详情（`GET /manager/live/room/{id}` 的 result） */
export type LiveDetail = Schemas["LiveRoomVO"];

/** 直播间已关联的优惠券行（`GET /manager/live/coupon/list/{liveId}` 的 result 元素） */
export type LiveCouponRow = Schemas["LiveCouponVO"];

/** 直播间商品行（`GET /manager/live/goods/list/{liveId}` 的 result 元素） */
export type LiveGoodsRow = Schemas["LiveGoodsVO"];
