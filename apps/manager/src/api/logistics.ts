// 统一请求路径前缀在libs/axios.js中修改
//
// 响应类型从后端契约（`docs/openapi/manager.json` 生成的类型）推导。
import { getRequest, postRequest, putRequest, deleteRequest } from "@/libs/axios";
import type { ApiParams, Id } from "@/types/api";
import type { ApiResult, PathResponse } from "@spring-breeze/shared/contracts/helpers";
import type { paths } from "@spring-breeze/shared/contracts/manager";

type Paths = paths;

type LogisticsPageBody = PathResponse<Paths, "/manager/other/logistics/getByPage", "get">;
type LogisticsDetailBody = PathResponse<Paths, "/manager/other/logistics/{id}", "get">;
type LogisticsSaveBody = PathResponse<Paths, "/manager/other/logistics", "post">;

// 分页获取物流公司
export const getLogisticsPage = (params: ApiParams) => {
  return getRequest<ApiResult<LogisticsPageBody>>(`/other/logistics/getByPage`, params);
};

// 删除
export const delLogistics = (id: Id) => {
  return deleteRequest(`/other/logistics/${id}`);
};

// 添加
function buildLogisticsFormBody(params: ApiParams) {
  const parts: string[] = [];
  const appendField = (key: string, value: string | number | boolean) => {
    if (value === undefined || value === null || value === "") return;
    parts.push(`${encodeURIComponent(key)}=${encodeURIComponent(value)}`);
  };
  appendField("name", params.name);
  appendField("code", params.code);
  appendField("disabled", params.disabled);
  appendField("standBy", params.standBy);
  appendField("formItems", params.formItems);
  return parts.join("&");
}

export const addLogistics = (params: ApiParams) => {
  const body = buildLogisticsFormBody(params);
  return postRequest<ApiResult<LogisticsSaveBody>>("/other/logistics", body, {
    "Content-Type": "application/x-www-form-urlencoded",
  });
};

// 通过 id 查询详情
//
// 原实现请求的是 `/other/logistics/get/{id}`，后端只暴露 `GET /manager/other/logistics/{id}`——
// 这个地址一直是 404（该函数当时没有调用方，所以没人发现）。这里对齐后端路径。
export const getLogisticsDetail = (id: Id) => {
  return getRequest<ApiResult<LogisticsDetailBody>>(`/other/logistics/${id}`);
};

// 编辑
export const updateLogistics = (id: string | number, params?: Record<string, unknown>) => {
  return putRequest<ApiResult<LogisticsDetailBody>>(`/other/logistics/${id}`, params);
};
