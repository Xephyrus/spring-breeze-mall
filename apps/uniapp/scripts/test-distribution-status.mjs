/**
 * 分销资格状态与招募页闸门（纯函数部分）。
 */
import assert from 'node:assert/strict'
import { register } from 'node:module'
import { pathToFileURL } from 'node:url'

register('./ts-resolve-hook.mjs', pathToFileURL('./scripts/'))

const {
  DISTRIBUTION_STATUS,
  getDistributionStatus,
  isActiveDistributor,
  isOnlineEntryVisible,
  resolveRecruitPageGate,
} = await import('../utils/distribution-status-core.ts')

let failed = 0
function check(title, fn) {
  try {
    fn()
  } catch (e) {
    failed++
    console.error(`  ✗ ${title}: ${e.message}`)
  }
}

check('getDistributionStatus / isActiveDistributor', () => {
  assert.equal(getDistributionStatus(null), null)
  assert.equal(getDistributionStatus({}), null)
  assert.equal(getDistributionStatus({ distributionStatus: 'PASS' }), 'PASS')
  assert.equal(isActiveDistributor({ distributionStatus: DISTRIBUTION_STATUS.PASS }), true)
  assert.equal(isActiveDistributor({ distributionStatus: 'APPLY' }), false)
})

check('isOnlineEntryVisible 仅 true 开放', () => {
  assert.equal(isOnlineEntryVisible({ onlineEntryVisible: true }), true)
  assert.equal(isOnlineEntryVisible({ onlineEntryVisible: false }), false)
  assert.equal(isOnlineEntryVisible({}), false)
  assert.equal(isOnlineEntryVisible(null), false)
})

check('resolveRecruitPageGate', () => {
  assert.equal(resolveRecruitPageGate(null), 'fail_open')
  assert.equal(resolveRecruitPageGate({ code: 22000 }), 'distribution_closed')
  assert.equal(
    resolveRecruitPageGate({ success: true, result: { onlineEntryVisible: true } }),
    'open'
  )
  assert.equal(
    resolveRecruitPageGate({ success: true, result: { onlineEntryVisible: false } }),
    'entry_closed'
  )
  assert.equal(resolveRecruitPageGate({ success: false, code: 500 }), 'fail_open')
  assert.equal(
    resolveRecruitPageGate({ data: { success: true, result: { onlineEntryVisible: true } } }),
    'open'
  )
})

if (failed) {
  console.error(`distribution-status: ${failed} failed`)
  process.exit(1)
}
console.log('distribution-status: ok')
