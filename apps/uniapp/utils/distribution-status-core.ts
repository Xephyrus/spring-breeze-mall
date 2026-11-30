/**
 * 分销资格状态纯逻辑（无 @/api 依赖，便于 Node 脚本单测）。
 */

export const DISTRIBUTION_STATUS = {
  PASS: 'PASS',
  APPLY: 'APPLY',
  REFUSE: 'REFUSE',
  RETREAT: 'RETREAT',
}

/** 全端统一清退文案 */
export const DISTRIBUTION_RETREAT_MESSAGE = '您的分销资格已被清退。请联系管理员！'

export const DISTRIBUTION_APPLY_MESSAGE = '您的信息正在审核'

export const DISTRIBUTION_NOT_MEMBER_MESSAGE = '您还不是分销员'

/** 线上自助招募入口关闭（22009） */
export const DISTRIBUTION_ONLINE_ENTRY_CLOSED_MESSAGE = '暂未开放线上招募'

/** 邀请 token 无效或已失效（22010） */
export const DISTRIBUTION_RECRUIT_INVITE_INVALID_MESSAGE = '邀请无效或已失效'

/** 分销总闸关闭时的前端展示文案（接口码 22000） */
export const DISTRIBUTION_CLOSE_MESSAGE = '分销功能暂未开启'

export const DISTRIBUTION_CLOSE_CODE = 22000

export function getDistributionStatus(distribution) {
  return distribution && distribution.distributionStatus ? distribution.distributionStatus : null
}

/** 能力页：仅在职分销员可看业绩 / 提现 / 等级等 */
export function isActiveDistributor(distribution) {
  return getDistributionStatus(distribution) === DISTRIBUTION_STATUS.PASS
}

/**
 * 关闭判断与后端一致：onlineEntryVisible !== true（含 false / null / 缺字段）。
 */
export function isOnlineEntryVisible(page) {
  return !!(page && page.onlineEntryVisible === true)
}

/**
 * 解析招募页响应，决定自助入口是否可进。
 * 22000 不算 fail-open；其它非 success 或网络失败为 fail-open。
 * @returns {'open'|'entry_closed'|'distribution_closed'|'fail_open'}
 */
export function resolveRecruitPageGate(res) {
  const data = res && res.data ? res.data : res
  if (!data) {
    return 'fail_open'
  }
  if (data.code == DISTRIBUTION_CLOSE_CODE) {
    return 'distribution_closed'
  }
  if (data.success) {
    return isOnlineEntryVisible(data.result) ? 'open' : 'entry_closed'
  }
  return 'fail_open'
}
