/**
 * 滑块拼图验证（未登录接口）。
 *
 * 登录页在拿到 token 之前就要请求验证码，所以走 NoToken 系列请求。
 */
import { sellerUrl, getRequestWithNoToken, postRequestWithNoToken } from "@/libs/axios";
import type { ResultMessage } from "@spring-breeze/shared";

/** 验证码类型（登录 / 注册 / 找回密码等，与后端枚举一致） */
export type VerificationEnum = string;

/** 验证码图片与拼图参数 */
export interface VerifyImageResult {
  /** base64 图片 */
  originalImageBase64?: string;
  /** 拼图块 */
  jigsawImageBase64?: string;
  /** 本次验证的 token */
  token?: string;
  /** 拼图偏移量 */
  secretKey?: string;
  [key: string]: unknown;
}

/** 提交验证的参数 */
export interface VerifyParams {
  verificationEnums: VerificationEnum;
  /** 拼图 token */
  token?: string;
  /** 用户拖动结果（加密后） */
  pointJson?: string;
  [key: string]: unknown;
}

/** 获取拼图验证码 */
export function getVerifyImg(
  verificationEnums: VerificationEnum,
): Promise<ResultMessage<VerifyImageResult>> {
  return getRequestWithNoToken(`${sellerUrl}/store/common/slider/${verificationEnums}`);
}

/** 提交拼图验证结果 */
export function postVerifyImg(params: VerifyParams): Promise<ResultMessage<null>> {
  return postRequestWithNoToken(
    `${sellerUrl}/store/common/slider/${params.verificationEnums}`,
    params,
  );
}
