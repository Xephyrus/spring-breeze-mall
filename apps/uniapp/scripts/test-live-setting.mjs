/**
 * 直播 SDK AppId 解析回归。
 */
import assert from 'node:assert/strict'
import { register } from 'node:module'
import { pathToFileURL } from 'node:url'

register('./ts-resolve-hook.mjs', pathToFileURL('./scripts/'))

const { resolveSdkAppId } = await import('../pages/promotion/live/utils/live-sdk.ts')

let failed = 0
function check(title, fn) {
  try {
    fn()
  } catch (e) {
    failed++
    console.error(`  ✗ ${title}: ${e.message}`)
  }
}

check('resolveSdkAppId：合法数字 / NaN / 缺省', () => {
  assert.equal(resolveSdkAppId(null), 0)
  assert.equal(resolveSdkAppId({}), 0)
  assert.equal(resolveSdkAppId({ imSdkAppid: '140000' }), 140000)
  assert.equal(resolveSdkAppId({ imSdkAppid: 42 }), 42)
  assert.equal(resolveSdkAppId({ imSdkAppid: 'abc' }), 0)
})

if (failed) {
  console.error(`live-setting: ${failed} failed`)
  process.exit(1)
}
console.log('live-setting: ok')
