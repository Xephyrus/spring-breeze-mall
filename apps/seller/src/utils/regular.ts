/**
 * 各种正则表达式与表单规则。
 *
 * 与 manager / buyer 共用 `@spring-breeze/shared/regexp` 的部分直接 re-export，
 * 避免同一套号码规则在不同端写成不同版本（历史上有过 19x 号段被判非法的问题）。
 */

/** 正整数 / 非负整数：统一到共享包 */
export { positiveInteger, nonNegativeInteger } from "@spring-breeze/shared/regexp";

/** 整数表单规则（与 manager 共用同一份锚好的规则） */
export { integerRule } from "@spring-breeze/shared/regexp";

/** QQ 号 */
export const qq = /^[1-9][0-9]{4,14}$/;
/** 汉字 */
export const name = /^[\u4e00-\u9fa5]{0,}$/;
/** 手机号（含 19x 号段） */
export const mobile = /^0?(13[0-9]|14[0-9]|15[0-9]|16[0-9]|17[0-9]|18[0-9]|19[0-9])[0-9]{8}$/;
/** 电子邮箱 */
export const email = /^\w+([-+.]\w+)*@\w+([-.]\w+)*\.\w+([-.]\w+)*$/;
/** 密码【6-20 位】 */
export const password = /^[@A-Za-z0-9!#$%^&*.~,]{6,20}$/;
/** 折扣（0.1-9.9） */
export const discount = /^((0\.[1-9]{1})|(([1-9]{1})(\.\d{1})?))$/;
/** 0-100 正整数 */
export const rate = /^([0-9]{1,2}|100)$/;
/** 金额（整数或两位小数） */
export const money = /(^[1-9]([0-9]+)?(\.[0-9]{1,2})?$)|(^(0){1}$)|(^[0-9]\.[0-9]([0-9])?$)/;
/** 身份证 */
export const IDCard = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/;
/** 账户名称【汉字、字母、数字、“-”、“_”】 */
export const userName = /[A-Za-z0-9_\-\u4e00-\u9fa5]$/;
/** URL */
export const URL =
  /^(https?|ftp):\/\/([a-zA-Z0-9.-]+(:[a-zA-Z0-9.&%$-]+)*@)*((25[0-5]|2[0-4][0-9]|1[0-9]{2}|[1-9][0-9]?)(\.(25[0-5]|2[0-4][0-9]|1[0-9]{2}|[1-9]?[0-9])){3}|([a-zA-Z0-9-]+\.)*[a-zA-Z0-9-]+\.(com|edu|gov|int|mil|net|org|biz|arpa|info|name|pro|aero|coop|museum|[a-zA-Z]{2}))(:[0-9]+)*(\/($|[a-zA-Z0-9.,?'\\+&%$#=~_-]+))*$/;
/** 固定电话 */
export const TEL = /0\d{2,3}-\d{7,8}/;

/** Element Plus 表单规则：长度 1-5 */
export const VARCHAR5 = {
  pattern: /^.{1,5}$/,
  message: "长度应该限制在1-5个字符",
};
/** 长度 1-20 */
export const VARCHAR20 = {
  pattern: /^.{1,20}$/,
  message: "长度应该限制在1-20个字符",
};
/** 长度 1-60 */
export const VARCHAR60 = {
  pattern: /^.{1,60}$/,
  message: "长度应该限制在1-60个字符",
};
/** 长度 1-255 */
export const VARCHAR255 = {
  pattern: /^.{1,255}$/,
  message: "超出最大长度限制",
};
/** URL，长度不超过 200 */
export const URL200 = {
  pattern: /[a-zA-z]+:\/\/[^\s]{1,190}/,
  message: "请输入长度不超过200的URL地址",
};
/** 必填 */
export const REQUIRED = {
  required: true,
  message: "请填写参数",
};
/** 不可为纯空格 */
export const WHITE_SPACE = {
  whitespace: true,
  message: "不可为纯空格",
};
