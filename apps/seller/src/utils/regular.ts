/**
 * 各种正则表达式
 *
 * qq / name / mobile / email / password / money / IDCard / userName / URL / TEL
 */

export const qq = /^[1-9][0-9]{4,14}$/;
export const name = /^[\u4e00-\u9fa5]{0,}$/;
export const mobile = /^0?(13[0-9]|14[0-9]|15[0-9]|16[0-9]|17[0-9]|18[0-9]|19[0-9])[0-9]{8}$/;
export const email = /^\w+([-+.]\w+)*@\w+([-.]\w+)*\.\w+([-.]\w+)*$/;
export const password = /^[@A-Za-z0-9!#$%^&*.~,]{6,20}$/;

export { positiveInteger, nonNegativeInteger } from "@spring-breeze/shared/regexp";

export const discount = /^((0\.[1-9]{1})|(([1-9]{1})(\.\d{1})?))$/;
export const rate = /^([0-9]{1,2}|100)$/;
export const money =
  /(^[1-9]([0-9]+)?(\.[0-9]{1,2})?$)|(^(0){1}$)|(^[0-9]\.[0-9]([0-9])?$)/;
export const IDCard = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/;
export const userName = /[A-Za-z0-9_\-\u4e00-\u9fa5]$/;
export const URL =
  /^(https?|ftp):\/\/([a-zA-Z0-9.-]+(:[a-zA-Z0-9.&%$-]+)*@)*((25[0-5]|2[0-4][0-9]|1[0-9]{2}|[1-9][0-9]?)(\.(25[0-5]|2[0-4][0-9]|1[0-9]{2}|[1-9]?[0-9])){3}|([a-zA-Z0-9-]+\.)*[a-zA-Z0-9-]+\.(com|edu|gov|int|mil|net|org|biz|arpa|info|name|pro|aero|coop|museum|[a-zA-Z]{2}))(:[0-9]+)*(\/($|[a-zA-Z0-9.,?'\\+&%$#=~_-]+))*$/;
export const TEL = /0\d{2,3}-\d{7,8}/;

export { integerRule } from "@spring-breeze/shared/regexp";

export type PatternRule = { pattern: RegExp; message: string };
export type RequiredRule = { required: boolean; message: string };
export type WhitespaceRule = { whitespace: boolean; message: string };

export const VARCHAR5: PatternRule = {
  pattern: /^.{1,5}$/,
  message: "长度应该限制在1-5个字符",
};

export const VARCHAR20: PatternRule = {
  pattern: /^.{1,20}$/,
  message: "长度应该限制在1-20个字符",
};

export const VARCHAR60: PatternRule = {
  pattern: /^.{1,60}$/,
  message: "长度应该限制在1-60个字符",
};

export const VARCHAR255: PatternRule = {
  pattern: /^.{1,255}$/,
  message: "超出最大长度限制",
};

export const URL200: PatternRule = {
  pattern: /[a-zA-z]+:\/\/[^\s]{1,190}/,
  message: "请输入长度不超过200的URL地址",
};

export const REQUIRED: RequiredRule = {
  required: true,
  message: "请填写参数",
};

export const WHITE_SPACE: WhitespaceRule = {
  whitespace: true,
  message: "不可为纯空格",
};
