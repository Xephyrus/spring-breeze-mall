/**
 * 支付密码相关的前端判定与引导。
 *
 * 后端 `ResultCode` 把「未设置」和「密码错误」拆成了两个码：
 * 34009 请先设置支付密码、34010 支付密码错误。两者都在 HTTP 400 的响应体里，
 * 余额支付（WalletPlugin）与提现（MemberWalletBuyerController#withdrawal）共用同一口径，
 * 页面据此决定「引导去设置页」还是「停在原地让用户重输」。
 */
import type { Router } from "vue-router";
import { Modal } from "@/utils/message";

/** 未设置支付密码 */
const NOT_SET_CODE = 34009;

/** 支付密码错误 */
const WRONG_CODE = 34010;

/** 从请求错误（HTTP 400 + body.code）里取业务码，取不到返回 0 */
function codeOf(error: unknown): number {
  const data = (error as { data?: { code?: unknown } } | null | undefined)?.data;
  return Number(data?.code) || 0;
}

/** 错误提示文案，业务码缺失时用它兜底识别 */
function messageOf(error: unknown): string {
  return String((error as { message?: unknown } | null | undefined)?.message ?? "");
}

/** 是否「未设置支付密码」：应引导去设置页，而不是让用户反复试密码 */
export function isWalletPasswordNotSet(error: unknown): boolean {
  return codeOf(error) === NOT_SET_CODE || messageOf(error).includes("请先设置支付密码");
}

/** 是否「支付密码错误」：只提示重输，不跳转 */
export function isWalletPasswordWrong(error: unknown): boolean {
  return codeOf(error) === WRONG_CODE || messageOf(error).includes("支付密码错误");
}

/**
 * 引导到「设置支付密码」页。
 *
 * 该页是 `modify-pwd`，`status=2` 表示设置支付密码（`status=1` 是改登录密码）。
 *
 * @param router    当前页面的 router 实例
 * @param content   弹窗说明，说明为什么需要支付密码
 * @param returnUrl 设置成功后要回到的站内路径（不传则回首页）
 */
export function guideToSetWalletPassword(
  router: Router,
  content: string,
  returnUrl?: string,
): void {
  Modal.confirm({
    title: "请先设置支付密码",
    content,
    okText: "去设置",
    cancelText: "暂不设置",
    onOk: () =>
      router.push({
        name: "modify-pwd",
        query: returnUrl ? { status: 2, returnUrl } : { status: 2 },
      }),
  });
}
