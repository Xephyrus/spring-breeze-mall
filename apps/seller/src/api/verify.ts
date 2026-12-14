/**
 * 滑块拼图验证（未登录接口）。
 *
 * 登录页在拿到 token 之前就要请求验证码，所以走 NoToken 系列请求。
 */
import { sellerUrl, getRequestWithNoToken, postRequestWithNoToken } from "@/libs/axios";
import type { ResultMessage } from "@spring-breeze/shared";

/** 验证码类型（登录 / 注册 / 找回密码等，与后端枚举一致） */
export type VerificationEnum = string;

/**
 * 验证码图片与拼图参数。
 *
 * 字段名与后端 SliderImageUtil.pictureTemplatesCut 的返回值一致：
 * backImage 是带缺口的背景图（data URI），slidingImage 是拼图块（data URI）。
 */
export interface VerifyImageResult {
  /** 带缺口的背景图（data URI） */
  backImage?: string;
  /** 拼图块（data URI） */
  slidingImage?: string;
  /** 背景图高度 */
  originalHeight?: number;
  /** 背景图宽度 */
  originalWidth?: number;
  /** 拼图块宽度 */
  sliderWidth?: number;
  /** 拼图块高度 */
  sliderHeight?: number;
  /** 拼图块纵坐标 */
  randomY?: number;
  /** 本次验证的缓存 key（后端记录缺口横坐标） */
  key?: string;
  /** 验证有效期（秒） */
  effectiveTime?: number;
  [key: string]: unknown;
}

/** 提交验证的参数（后端按 xPos 与缓存中的缺口横坐标比对） */
export interface VerifyParams {
  verificationEnums: VerificationEnum;
  /** 滑块拖动后的横坐标 */
  xPos: number;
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
