/**
 * 订单配送展示：无需配送 / 整单 / 拆单文案分支。
 */
import assert from 'node:assert/strict'
import { register } from 'node:module'
import { pathToFileURL } from 'node:url'

register('./ts-resolve-hook.mjs', pathToFileURL('./scripts/'))

const {
  shouldLoadDelivery,
  isNoDelivery,
  getPackageTitle,
  getDeliveryEntryText,
  getOrderAllowOperation,
} = await import('../utils/order-delivery.ts')

let failed = 0
function check(title, fn) {
  try {
    fn()
  } catch (e) {
    failed++
    console.error(`  ✗ ${title}: ${e.message}`)
  }
}

check('shouldLoadDelivery 仅物流且 showLogistics', () => {
  assert.equal(shouldLoadDelivery({ deliveryMethod: 'LOGISTICS', allowOperationVO: { showLogistics: true } }), true)
  assert.equal(shouldLoadDelivery({ deliveryMethod: 'SELF_PICK', allowOperationVO: { showLogistics: true } }), false)
  assert.equal(shouldLoadDelivery({ deliveryMethod: 'LOGISTICS', allowOperationVO: { showLogistics: false } }), false)
})

check('isNoDelivery / getPackageTitle', () => {
  assert.equal(isNoDelivery({ fulfillmentMode: 'NO_DELIVERY' }), true)
  assert.equal(isNoDelivery({ logisticsRequired: false }), true)
  assert.equal(isNoDelivery({ fulfillmentMode: 'WHOLE' }), false)
  assert.equal(getPackageTitle({ fulfillmentMode: 'NO_DELIVERY' }, 0), '无需配送')
  assert.equal(getPackageTitle({ fulfillmentMode: 'WHOLE' }, 0), '整单发货')
  assert.equal(getPackageTitle({ fulfillmentMode: 'SPLIT' }, 1), '包裹 2')
})

check('getDeliveryEntryText 多包裹 / 部分发货 / 旧 traces', () => {
  assert.equal(
    getDeliveryEntryText(
      [{ fulfillmentMode: 'NO_DELIVERY' }, { logisticsRequired: false }],
      'DELIVERED'
    ),
    '查看配送说明'
  )
  assert.equal(
    getDeliveryEntryText([{ fulfillmentMode: 'SPLIT' }], 'PARTS_DELIVERED'),
    '已发出 1 个包裹，剩余商品待发货'
  )
  assert.equal(
    getDeliveryEntryText([{ fulfillmentMode: 'WHOLE' }], 'DELIVERED'),
    '共 1 个配送包裹'
  )
  assert.equal(
    getDeliveryEntryText([], 'DELIVERED', { traces: [{ AcceptStation: '已揽收' }] }),
    '已揽收'
  )
  assert.equal(getDeliveryEntryText([], 'DELIVERED'), '商家已发货，物流信息同步中')
})

check('getOrderAllowOperation 优先 order', () => {
  assert.deepEqual(
    getOrderAllowOperation({ allowOperationVO: { a: 1 } }, { allowOperationVO: { a: 2 } }),
    { a: 1 }
  )
  assert.deepEqual(getOrderAllowOperation({}, { allowOperationVO: { b: 1 } }), { b: 1 })
  assert.deepEqual(getOrderAllowOperation({}, {}), {})
})

if (failed) {
  console.error(`order-delivery: ${failed} failed`)
  process.exit(1)
}
console.log('order-delivery: ok')
