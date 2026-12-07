import { getRequest, putRequest, deleteRequest, postRequest } from "@/libs/axios";
import type { ApiParams, Id } from "@/types/api";
import type { ApiResult, PathResponse } from "@spring-breeze/shared/contracts/helpers";
import type { paths } from "@spring-breeze/shared/contracts/manager";

type Paths = paths;

/** 设置域：能从契约推导形状的接口 */
type MessagePageBody = PathResponse<Paths, "/manager/other/message", "get">;
type NoticeMessagePageBody = PathResponse<Paths, "/manager/setting/noticeMessage", "get">;
type NoticeMessageDetailBody = PathResponse<Paths, "/manager/setting/noticeMessage/{id}", "get">;
type VerificationPageBody = PathResponse<Paths, "/manager/other/verificationSource", "get">;
type AppVersionPageBody = PathResponse<Paths, "/manager/other/appVersion", "get">;
type PaymentSupportFormBody = PathResponse<
  Paths,
  "/manager/setting/settingx/paymentSupport",
  "get"
>;
import type { PageRows, VoRow } from "@/types/vo/common";

// 查询站内信信息
export const getMessageData = (params: ApiParams) => {
  return getRequest<ApiResult<MessagePageBody>>("/other/message", params);
};
//修改站内信模板
export const editNoticeMessage = (id: string | number, params?: Record<string, unknown>) => {
  return putRequest<null>(`/setting/noticeMessage/${id}`, params);
};

//微信消息同步
export const wechatMessageSync = (params?: Record<string, unknown>) => {
  return getRequest("/wechat/wechatMessage/init", params);
};

//微信消息码同步
export const wechatMPMessageSync = (params?: Record<string, unknown>) => {
  return getRequest("/wechat/wechatMPMessage/init", params);
};

// 查询站内信模板信息
export const getNoticeMessageData = (params: ApiParams) => {
  return getRequest<ApiResult<NoticeMessagePageBody>>("/setting/noticeMessage", params);
};
//删除站内信
export const deleteMessage = (id: string | number) => {
  return deleteRequest<null>(`/other/message/${id}`);
};
// 开启站内信模板
export const openNoticeMessage = (id: string | number) => {
  return putRequest<null>(`/setting/noticeMessage/${id}/open`);
};
// 修改站内信状态
export const updateMessageStatus = (id: Id, status: string) => {
  return putRequest<null>(`/setting/noticeMessage/${id}/${status}`);
};
//获取设置
export const getSetting = (key: string) => {
  return getRequest<VoRow>(`/setting/setting/get/${key}`);
};
//根据类型查看配置信息
export const getSettingList = (params?: Record<string, unknown>) => {
  return getRequest<VoRow>(`/setting/setting/all`, params);
};
//设置配置信息
export const setSetting = (key: string | number, params?: Record<string, unknown>) => {
  // 后端 SettingManagerController 的保存接口是 PUT /setting/setting/put/{key}
  return putRequest<null>(`/setting/setting/put/${key}`, params);
};

// 验证码源文件添加
export const createVerification = (params?: Record<string, unknown>) => {
  return postRequest<null>(`/other/verificationSource`, params);
};
// 验证码源文件修改
export const updateVerification = (id: string | number, params?: Record<string, unknown>) => {
  return putRequest<null>(`/other/verificationSource/${id}`, params);
};
// 验证码源文件删除
export const deleteVerification = (id: string | number) => {
  return deleteRequest<null>(`/other/verificationSource/${id}`);
};
// 验证码源文件列表
export const verificationPage = (params?: Record<string, unknown>) => {
  return getRequest<ApiResult<VerificationPageBody>>(`/other/verificationSource`, params);
};

//获取通知类站内信
export const getNoticeMessageDetail = (id: string | number, params?: Record<string, unknown>) => {
  return getRequest<ApiResult<NoticeMessageDetailBody>>(`/setting/noticeMessage/${id}`, params);
};

// 统一消息模板聚合分页（站内信 + 短信 + 微信服务号 + 小程序订阅）
export const getMessageTemplateAggregatePage = (params: ApiParams) => {
  return getRequest<PageRows>("/setting/messageTemplate/page", params);
};

// 快速切换渠道开关 (channel: NOTICE / SMS / WECHAT_OA / WECHAT_MP, status: OPEN / CLOSE)
export const updateMessageChannelSwitch = (params: ApiParams) => {
  return putRequest<null>("/setting/messageTemplate/switch", params);
};

// 保存站内信配置 (title, content, status)
export const updateNoticeMessageTemplate = (params: ApiParams) => {
  return putRequest<null>("/setting/messageTemplate/notice", params);
};

// 保存短信配置 (smsTemplateCode, status; 内容只读不可编辑)
export const updateSmsMessageTemplateConfig = (params: ApiParams) => {
  return putRequest<null>("/setting/messageTemplate/sms", params);
};

// 保存微信公众号服务号配置 (code, enable; 内容只读)
export const updateWechatOaMessageTemplate = (params: ApiParams) => {
  return putRequest<null>("/setting/messageTemplate/wechat-oa", params);
};

// 保存微信小程序订阅消息配置 (code, enable; 内容只读)
export const updateWechatMpMessageTemplate = (params: ApiParams) => {
  return putRequest<null>("/setting/messageTemplate/wechat-mp", params);
};

// -------------------------------------------------------------
// 补充缺失的系统配置、版本及验证码 API
// -------------------------------------------------------------

// 支付支持方式表单 (PAYMENT_SUPPORT.vue)
export const getPaymentSupportForm = () => {
  return getRequest<ApiResult<PaymentSupportFormBody>>(`/setting/settingx/paymentSupport`);
};

// 验证码源管理别名 (slider.vue)
export const addVerification = createVerification;

export const editVerification = updateVerification;

export const delVerification = deleteVerification;

// APP版本管理 (appVersion.vue)
export const appVersionPage = (params?: Record<string, unknown>) => {
  return getRequest<ApiResult<AppVersionPageBody>>(`/other/appVersion`, params);
};

export const addVersion = (params?: Record<string, unknown>) => {
  return postRequest<null>(`/other/appVersion`, params);
};

export const editVersion = (params?: Record<string, unknown>, id?: Id) => {
  return putRequest<null>(`/other/appVersion/${id}`, params);
};

export const deleteVersion = (id: string | number) => {
  return deleteRequest<null>(`/other/appVersion/${id}`);
};
