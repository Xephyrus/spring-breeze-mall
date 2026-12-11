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

/**
 * 设置支付密码。
 *
 * 后端 `MemberWalletBuyerController#setPassword` 的签名是
 * `setPassword(String password, @RequestHeader String uuid)`：
 * password 走 query（不是 body），uuid 是必填请求头，用于校验 WALLET_PASSWORD 拼图验证标记。
 * password 要求 32 位 md5 十六进制（后端直接 BCrypt 存）。
 *
 * 注意：后端设置成功时抛的是 `ServiceException(ResultCode.SUCCESS)`，
 * 前端收到的是 HTTP 400 + `{ success: false, code: 200, message: "成功" }`，
 * 所以这里关掉全局错误提示，由调用方按 code 判定成功。
 */
export function setPwd(password: string, uuid: string, smsCode?: string): Promise<BuyerResponse> {
  return request({
    url: "/buyer/wallet/wallet/set-password",
    method: Method.POST,
    needToken: true,
    // 已设置过支付密码时属于「找回」，后端要求同时校验绑定手机的短信码
    params: smsCode ? { password, smsCode } : { password },
    headers: { uuid },
    skipMessage: true,
  });
}

/**
 * 修改支付密码（普通方式，不需要验证码）。
 * 后端 `@RequestParam` 接收 oldPassword / newPassword，两者都要求 32 位 md5 十六进制。
 */
export function updateWalletPassword(
  oldPassword: string,
  newPassword: string,
): Promise<BuyerResponse> {
  return request({
    url: "/buyer/wallet/wallet/update-password/ordinary",
    method: Method.POST,
    needToken: true,
    params: { oldPassword, newPassword },
  });
}

/** 查询当前客户是否设置过支付密码（result 为 true 表示已设置） */
export function checkWalletPassword(): Promise<BuyerResponse<boolean>> {
  return request<BuyerResponse<boolean>>({
    url: "/buyer/wallet/wallet/check",
    method: Method.GET,
    needToken: true,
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
