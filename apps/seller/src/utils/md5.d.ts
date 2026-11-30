/**
 * 第三方 MD5 实现（保持 `.js`，不改成 TS）。
 *
 * 这份算法是从旧项目整段搬过来的、逐位运算的纯实现，改成 TS 只能加类型、
 * 没有现代化收益，反而增加回归风险；按 manager 的惯例（第三方脚本保留 `.js`
 * 并配 `.d.ts`）在这里只声明导出签名。
 *
 * 用途：登录 / 改密 / 找回密码时对密码做前端摘要（服务端仍会再校验）。
 */

/** 计算字符串的 MD5（32 位小写十六进制） */
export declare function md5(input: string): string;

declare const _default: { md5: (input: string) => string };
export default _default;
