/**
 * 分销员资格状态（与后端 DistributionStatusEnum 对齐）。
 *
 * 入口按 distributionStatus 分支；能力页只有 PASS 才渲染业务。
 * 有返回 ≠ 有效分销员。
 *
 * @author Mike
 * @date 2026-09-09
 */

import { distribution, getRecruitPage } from '@/api/distribution'
export {
  DISTRIBUTION_STATUS,
  DISTRIBUTION_RETREAT_MESSAGE,
  DISTRIBUTION_APPLY_MESSAGE,
  DISTRIBUTION_NOT_MEMBER_MESSAGE,
  DISTRIBUTION_ONLINE_ENTRY_CLOSED_MESSAGE,
  DISTRIBUTION_RECRUIT_INVITE_INVALID_MESSAGE,
  DISTRIBUTION_CLOSE_MESSAGE,
  DISTRIBUTION_CLOSE_CODE,
  getDistributionStatus,
  isActiveDistributor,
  isOnlineEntryVisible,
  resolveRecruitPageGate,
} from './distribution-status-core'
import {
  DISTRIBUTION_STATUS,
  DISTRIBUTION_RETREAT_MESSAGE,
  DISTRIBUTION_APPLY_MESSAGE,
  DISTRIBUTION_NOT_MEMBER_MESSAGE,
  DISTRIBUTION_ONLINE_ENTRY_CLOSED_MESSAGE,
  DISTRIBUTION_CLOSE_MESSAGE,
  getDistributionStatus,
  isActiveDistributor,
  resolveRecruitPageGate,
} from './distribution-status-core'

const JOIN_PATH = '/pages/mine/distribution/join'
const MINE_TAB = '/pages/tabbar/user/my'
const TOAST_DURATION = 2000

function showStatusToast(title) {
  uni.showToast({ title, duration: TOAST_DURATION, icon: 'none' })
}

function leaveCapabilityPage() {
  setTimeout(() => {
    const pages = typeof getCurrentPages === 'function' ? getCurrentPages() : []
    if (pages.length > 1) {
      uni.navigateBack({ delta: 1 })
    } else {
      uni.switchTab({ url: MINE_TAB })
    }
  }, TOAST_DURATION)
}

function goRecruitJoin() {
  uni.redirectTo({
    url: JOIN_PATH,
    fail: () => {
      uni.navigateTo({ url: JOIN_PATH })
    },
  })
}

/**
 * 拉招募页判断自助入口。仅成功且入口关闭时拦截；22000 走总闸；失败 fail-open。
 * @returns {Promise<'open'|'entry_closed'|'distribution_closed'|'fail_open'>}
 */
export function checkSelfRecruitEntry() {
  return getRecruitPage()
    .then((res) => resolveRecruitPageGate(res))
    .catch((err) => resolveRecruitPageGate(err && err.data ? err : null))
}

/**
 * 能力页非 PASS 提示并退出。RETREAT 用统一清退文案；APPLY / REFUSE 与入口一致。
 */
export function leaveInactiveDistributor(member) {
  const status = getDistributionStatus(member)
  if (status === DISTRIBUTION_STATUS.RETREAT) {
    showStatusToast(DISTRIBUTION_RETREAT_MESSAGE)
    leaveCapabilityPage()
    return
  }
  if (status === DISTRIBUTION_STATUS.REFUSE) {
    checkSelfRecruitEntry().then((gate) => {
      if (gate === 'distribution_closed') {
        showStatusToast(DISTRIBUTION_CLOSE_MESSAGE)
        leaveCapabilityPage()
        return
      }
      if (gate === 'entry_closed') {
        showStatusToast(DISTRIBUTION_ONLINE_ENTRY_CLOSED_MESSAGE)
        leaveCapabilityPage()
        return
      }
      goRecruitJoin()
    })
    return
  }
  if (status === DISTRIBUTION_STATUS.APPLY) {
    showStatusToast(DISTRIBUTION_APPLY_MESSAGE)
    leaveCapabilityPage()
    return
  }
  showStatusToast(DISTRIBUTION_NOT_MEMBER_MESSAGE)
  leaveCapabilityPage()
}

/**
 * 能力页守卫：请求 GET /distribution，仅 PASS 返回对象，否则提示并退出。
 * @returns {Promise<object|null>}
 */
export function assertActiveDistributor() {
  return distribution().then((res) => {
    const result = res && res.data ? res.data.result : null
    if (isActiveDistributor(result)) {
      return result
    }
    leaveInactiveDistributor(result)
    return null
  })
}
