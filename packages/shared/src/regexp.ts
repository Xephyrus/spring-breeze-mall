/**
 * 常用正则表达式 —— **全站唯一来源**（manager / seller / buyer 都从这里取）。
 *
 * ## 关于整数：为什么拆成两个名字
 *
 * 历史上这里有 `integer` 和 `Integer` 两个只差首字母大小写的常量：
 * - `integer` = `/^[1-9]\d*$/`：正整数，**不含 0**
 * - `Integer` = `/^[0-9]\d*$/`：非负整数，**含 0**
 *
 * 两者语义不同（0 与前导 0 的处理），但名字只差大小写：
 * 补全、review、grep 都极容易看错，而且 `Integer` 这种写法本身违反项目的 camelCase 约定。
 * 现在改成 `positiveInteger` / `nonNegativeInteger`，语义直接写在名字里。
 *
 * 另外 manager 原来还有个 `INTEGER` 表单规则对象，pattern 写成 `/^[0-9]\d{0,10}|0$/` ——
 * 缺分组导致等于 `(^[0-9]\d{0,10}) | (0$)`：左分支不锚结尾、右分支不锚开头，
 * `1.5` / `1abc` / `abc0` 都能通过校验。现在统一为下面锚好的 `integerRule`。
 */
export const mobile = /^0?(13[0-9]|14[0-9]|15[0-9]|16[0-9]|17[0-9]|18[0-9]|19[0-9])[0-9]{8}$/;
export const email = /^\w+([-+.]\w+)*@\w+([-.]\w+)*\.\w+([-.]\w+)*$/;
export const password = /^[@A-Za-z0-9!#$%^&*.~,]{6,20}$/;

/** 正整数：不含 0，也不接受前导 0（如 `1`、`10` 通过；`0`、`01` 不通过） */
export const positiveInteger = /^[1-9]\d*$/;

/**
 * 非负整数：含 0（如 `0`、`1`、`10` 通过；`-1`、`1.5` 不通过）。
 *
 * 注意：沿用历史行为，**允许前导 0**（`007` 通过）。需要严格校验请用 {@link integerRule}。
 */
export const nonNegativeInteger = /^[0-9]\d*$/;

/**
 * 表单规则对象（Element Plus 的 `pattern` 规则）：0 ~ 11 位整数，不接受前导 0。
 *
 * 用于排序号、数量、佣金比例等「整数输入」场景。
 */
export const integerRule = {
  pattern: /^(0|[1-9]\d{0,10})$/,
  message: "请输入正整数",
} as const;

/** 数字（可带正负号，最多 11 位整数部分） */
export const numberRule = {
  pattern: /^[+-]?\d{0,10}$/,
  message: "请输入数字",
} as const;

export const money = /(^[1-9]([0-9]+)?(\.[0-9]{1,2})?$)|(^(0){1}$)|(^[0-9]\.[0-9]([0-9])?$)/;
export const TINumber = /^((\d{6}[0-9A-Z]{9})|([0-9A-Za-z]{2}\d{6}[0-9A-Za-z]{10,12}))$/;
export const IDCard = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/;
export const userName = /[A-Za-z0-9_\-\u4e00-\u9fa5]$/;
export const URL =
  /^(https?|ftp):\/\/([a-zA-Z0-9.-]+(:[a-zA-Z0-9.&%$-]+)*@)*((25[0-5]|2[0-4][0-9]|1[0-9]{2}|[1-9][0-9]?)(\.(25[0-5]|2[0-4][0-9]|1[0-9]{2}|[1-9]?[0-9])){3}|([a-zA-Z0-9-]+\.)*[a-zA-Z0-9-]+\.(com|edu|gov|int|mil|net|org|biz|arpa|info|name|pro|aero|coop|museum|[a-zA-Z]{2}))(:[0-9]+)*(\/($|[a-zA-Z0-9.,?'\\+&%$#=~_-]+))*$/;
export const TEL = /0\d{2,3}-\d{7,8}/;

// 营业执照号（buyer 开店申请 / uniapp 商家入驻共用）
export const licenseNum = /(^(?:(?![IOZSV])[\dA-Z]){2}\d{6}(?:(?![IOZSV])[\dA-Z]){10}$)|(^\d{15}$)/;
