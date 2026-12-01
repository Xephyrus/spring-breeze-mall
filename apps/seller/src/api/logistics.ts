// 统一请求路径前缀在libs/axios.js中修改
import {
  getRequest,
  postRequest,
  putRequest,
  deleteRequest,
  getRequestHasHeader
} from "@/libs/axios";
import type { Query } from "@/types/api";



import type { PageRows } from "@/types/vo/common";
import type { VoRow } from "@/types/vo/common";
// 分页获取物流公司
export const getLogisticsPage = (params: Query) => {
  return getRequest<PageRows>(`/other/logistics/getByPage`, params);
};
// 删除
export const delLogistics = (id: string | number) => {
  return deleteRequest<null>(`/other/logistics/delete/${id}`);
};
// 添加
export const addLogistics = (params: Query) => {
  return postRequest<null>(`/other/logistics/save`,params);
};
// 通过id查询详情
export const getLogisticsDetail = (id: string | number) => {
  return getRequest<VoRow>(`/other/logistics/get/${id}`);
};
// 编辑
export const updateLogistics = (id: string | number, params: Query) => {
  return putRequest<null>(`/other/logistics/${id}`,params);
};

/** 获取商家已选择物流公司并且使用电子面单列表 */
export const getCheckedOn = <T = VoRow>(params: Query = {}) => {
  return getRequest<T[]>(`/other/logistics/getCheckedFaceSheet`, params);
}

/**
 * 获取平台物流设置的类型（SHUNFENG / KUAIDINIAO / KUAIDI100）。
 *
 * 注意：不能打 `/other/logistics`（那返回的是商家物流公司列表 StoreLogisticsVO[]），
 * 类型字符串在 `/other/logistics/setting`（后端 ResultMessage<String>）。
 */
export const getLogisticsSetting = () => {
  return getRequest<string>(`/other/logistics/setting`);
}

export const getShunFengFaceSheet = (url: string | number, headers: Record<string, string>) =>{
  return getRequestHasHeader(`${url}`, undefined, headers);
}


