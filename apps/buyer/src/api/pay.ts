import type { Query, BuyerResponse } from "@/types/api";
import request, { Method } from "@/plugins/request.js";

/**
 * 获取支付详情
 * @param orderType 交易类型,可用值:TRADE,ORDER,RECHARGE
 * @param sn   订单编号
 * @param clientType  调起方式，PC
 */
export function tradeDetail(params: Query = {}): Promise<BuyerResponse> {
  return request({
    url: "/buyer/payment/cashier/tradeDetail",
    needToken: true,
    method: Method.GET,
    params,
  });
}

/**
 * 支付
 * @param orderType 交易类型,可用值:TRADE,ORDER,RECHARGE
 * @param paymentMethod 支付方式 可用值:ALIPAY,WECHAT
 * @param payClient  调起方式 可用值：APP,NATIVE,JSAPI,H5
 * @param sn   订单编号
 */
export function pay(params: Query, config: Query = {}) {
  return request({
    url: `/buyer/payment/cashier/pay/${params.paymentMethod}/${params.paymentClient}`,
    needToken: true,
    method: Method.GET,
    params,
    skipMessage: !!config.skipMessage,
  });
}

/**
 * 余额支付（密码走请求体，不进 URL）。
 *
 * 支付密码是资金凭证，不能出现在 query：那会落到浏览器历史、网关访问日志与 Referer 里。
 *
 * @param params 支付参数（含 walletPassword，md5 后 32 位）
 * @param config 请求配置（skipMessage 等）
 */
export function payByWallet(params: Query, config: Query = {}) {
  return request({
    url: `/buyer/payment/cashier/pay/${params.paymentMethod}/${params.paymentClient}`,
    needToken: true,
    method: Method.POST,
    data: params,
    skipMessage: !!config.skipMessage,
  });
}

/**
 * 支付结果查询
 * @param orderType 交易类型,可用值:TRADE,ORDER,RECHARGE
 * @param sn   订单编号
 */
export function payCallback(params: Query = {}): Promise<BuyerResponse> {
  return request({
    url: `/buyer/payment/cashier/result`,
    needToken: true,
    method: Method.GET,
    params,
  });
}

/**
 * 支付结果查询
 * @param orderType 交易类型,可用值:TRADE,ORDER,RECHARGE
 * @param sn   订单编号
 */
export function withdrawalSettingVO(params: Query = {}): Promise<BuyerResponse> {
  return request({
    url: `/buyer/wallet/wallet/withdrawalSettingVO`,
    needToken: true,
    method: Method.GET,
    params,
  });
}
