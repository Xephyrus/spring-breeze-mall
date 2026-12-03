/**
 * 回收站列表的展示逻辑。
 *
 * 抽成纯函数的原因：昵称/用户名/手机号三者的兜底关系有真实边界
 * （昵称缺失、昵称与用户名相同、首字取不到），写在模板里只能靠眼睛验。
 */
import type { MemberRecycleRow } from "@/types/vo/member";

/** 主展示名：昵称优先，没有昵称退回用户名，都没有给短横线 */
export function memberName(row: MemberRecycleRow): string {
  return row.nickName || row.username || "-";
}

/** 已有昵称时把用户名作为副标题，方便运营对着手机号核对 */
export function showUsername(row: MemberRecycleRow): boolean {
  return Boolean(row.nickName && row.username && row.username !== row.nickName);
}

/** 无头像时用名字首字兜底，避免一片空白头像 */
export function avatarFallback(row: MemberRecycleRow): string {
  const name = row.nickName || row.username || "会员";
  return name.slice(0, 1);
}

/** 彻底删除的确认文案：把会员名带上，避免误删说不清是谁 */
export function purgeConfirmText(row: MemberRecycleRow): string {
  return `彻底删除后，会员「${memberName(row)}」的账号及相关数据将被永久清除，且无法恢复。确认继续？`;
}
