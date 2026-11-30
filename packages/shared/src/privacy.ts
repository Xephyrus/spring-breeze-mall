/**
 * 隐私展示工具（手机号打码等），多端 filters / Foundation 共用。
 */

/** 13888888888 → 138****8888；非 11 位数字原样返回 */
export function secrecyMobile(mobile: string | number): string {
  const text = String(mobile);
  if (!/\d{11}/.test(text)) {
    return text;
  }
  return text.replace(/(\d{3})(\d{4})(\d{4})/, "$1****$3");
}
