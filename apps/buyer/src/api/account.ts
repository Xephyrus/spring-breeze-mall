// import {
//   getRequest,
//   postRequest,
//   putRequest,
//   deleteRequest,
//   importRequest,
//   getRequestWithNoToken
// } from '@/axios/index.js';
import request, { Method } from "@/plugins/request.js";
import type { Query, BuyerResponse } from "@/types/api";

// 设置密码
export function setPwd(params: Query = {}): Promise<BuyerResponse> {
  return request({
    url: "/buyer/passport/member/wallet/set-password",
    method: Method.POST,
    needToken: true,
    data: params,
  });
}

// 修改会员资料
export function editMemberInfo(params: Query = {}): Promise<BuyerResponse> {
  return request({
    url: "/buyer/passport/member/editOwn",
    method: Method.PUT,
    needToken: true,
    data: params,
    loading: false,
  });
}

// 修改密码
export function editPwd(params: Query = {}): Promise<BuyerResponse> {
  return request({
    url: `/buyer/passport/member/modifyPass`,
    method: Method.PUT,
    needToken: true,
    data: params,
    loading: false,
    skipMessage: true,
  });
}

// 获取密码状态
export function logout() {
  return request({
    url: "/buyer/passport/member/logout",
    method: Method.POST,
    needToken: true,
  });
}
