// 统一请求路径前缀在libs/axios.js中修改
import { getRequest, getRequestHasHeader } from "@/libs/axios";
import type { Query } from "@/types/api";

// 通过id查询详情
export const getLogisticsDetail = (id: string | number) => {
  return getRequest<unknown>(`/other/logistics/get/${id}`);
};

/** 获取商家已选择物流公司并且使用电子面单列表 */
export const getCheckedOn = <T = unknown>(params: Query = {}) => {
  return getRequest<T[]>(`/other/logistics/getCheckedFaceSheet`, params);
};

/**
 * 获取平台物流设置的类型（SHUNFENG / KUAIDINIAO / KUAIDI100）。
 *
 * 注意：不能打 `/other/logistics`（那返回的是商家物流公司列表 StoreLogisticsVO[]），
 * 类型字符串在 `/other/logistics/setting`（后端 ResultMessage<String>）。
 */
export const getLogisticsSetting = () => {
  return getRequest<string>(`/other/logistics/setting`);
};

export const getShunFengFaceSheet = (url: string | number, headers: Record<string, string>) => {
  return getRequestHasHeader(`${url}`, undefined, headers);
};
