// 付费会员的 4 个查询接口后端都返回 `ResultMessage<Object>`（Map/Object 结构），
// 契约只能推导出 Object，拿不到具体字段，因此保持宽松类型；要类型化需先让后端返回具体类型。
import { getRequest, putRequestWithNoForm } from "@/libs/axios";
import type { ApiParams, Id } from "@/types/api";

export const getPaidConfig = () => getRequest("/member/paid/config");

export const savePaidConfig = (data: ApiParams) =>
  putRequestWithNoForm("/member/paid/config", data);

export const getPaidOrders = (params: ApiParams) => getRequest("/member/paid/orders", params);

export const getPaidResources = (type: string, ids: Id | Id[]) =>
  getRequest("/member/paid/resources", { type, ids: (Array.isArray(ids) ? ids : [ids]).join(",") });

export const getPaidDiscountSkus = (params: ApiParams) =>
  getRequest("/member/paid/discount-skus", params);
