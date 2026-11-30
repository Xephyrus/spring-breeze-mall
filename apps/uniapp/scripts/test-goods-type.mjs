/**
 * 卡密 / 虚拟 / 非实物商品类型工具回归。
 *
 * 错了会表现为：结算仍要地址、详情露出「送至」、卡密履约行漏展。
 * 与支付/SKU 脚本同风格：用 node 直接跑，不接 Vitest。
 */
import assert from 'node:assert/strict'
import { register } from 'node:module'
import { pathToFileURL } from 'node:url'

register('./ts-resolve-hook.mjs', pathToFileURL('./scripts/'))

const {
  isECoupon,
  isVirtualGoods,
  isNonPhysicalGoods,
  isNonPhysicalOrder,
  getECouponStock,
  getECouponMaxBuyNum,
  hasECouponInCheckout,
  isCardKeyFulfillApplicable,
  collectCardKeyFulfillLines,
  orderHasCardKeyContent,
  flattenOrderCardKeys,
  resolveCardKeyFulfillMessage,
  E_COUPON_MAX_BUY_NUM,
  CARD_KEY_FULFILL_STATUS,
} = await import('../utils/goods-type.ts')

let failed = 0
function check(title, fn) {
  try {
    fn()
  } catch (e) {
    failed++
    console.error(`  ✗ ${title}: ${e.message}`)
  }
}

check('类型判别：卡密 / 虚拟 / 预约属非实物', () => {
  assert.equal(isECoupon('E_COUPON'), true)
  assert.equal(isECoupon('PHYSICAL'), false)
  assert.equal(isVirtualGoods('VIRTUAL_GOODS'), true)
  assert.equal(isNonPhysicalGoods('E_COUPON'), true)
  assert.equal(isNonPhysicalGoods('VIRTUAL_GOODS'), true)
  assert.equal(isNonPhysicalGoods('APPOINTMENT_GOODS'), true)
  assert.equal(isNonPhysicalGoods('PHYSICAL'), false)
  assert.equal(isNonPhysicalOrder('E_COUPON'), true)
  assert.equal(isNonPhysicalOrder('VIRTUAL'), true)
  assert.equal(isNonPhysicalOrder('NORMAL'), false)
})

check('库存与购买上限', () => {
  assert.equal(getECouponStock(null), 0)
  assert.equal(getECouponStock({ quantity: '12' }), 12)
  assert.equal(getECouponMaxBuyNum({ quantity: 0 }), 1)
  assert.equal(getECouponMaxBuyNum({ quantity: 50 }), 50)
  assert.equal(getECouponMaxBuyNum({ quantity: 2000 }), E_COUPON_MAX_BUY_NUM)
})

check('结算页识别 E_COUPON（checkedSkuList / cartList）', () => {
  assert.equal(hasECouponInCheckout(null), false)
  assert.equal(
    hasECouponInCheckout({
      checkedSkuList: [{ goodsSku: { goodsType: 'E_COUPON' } }],
    }),
    true
  )
  assert.equal(
    hasECouponInCheckout({
      cartList: [{ checkedSkuList: [{ goodsSku: { goodsType: 'PHYSICAL' } }] }],
    }),
    false
  )
  assert.equal(
    hasECouponInCheckout({
      cartList: [{ checkedSkuList: [{ goodsSku: { goodsType: 'E_COUPON' } }] }],
    }),
    true
  )
})

check('卡密履约行汇总与展平', () => {
  assert.equal(isCardKeyFulfillApplicable(null), false)
  assert.equal(
    isCardKeyFulfillApplicable({ cardKeyFulfillStatus: CARD_KEY_FULFILL_STATUS.NOT_APPLICABLE }),
    false
  )
  assert.equal(isCardKeyFulfillApplicable({ goodsType: 'E_COUPON' }), true)

  const items = [
    {
      sn: '1',
      goodsName: '卡密A',
      goodsType: 'E_COUPON',
      cardKeyFulfillStatus: CARD_KEY_FULFILL_STATUS.DELIVERED,
      cardKeys: [{ cardSecret: 'AAA' }],
    },
    {
      sn: '2',
      goodsName: '实物',
      goodsType: 'PHYSICAL',
      cardKeyFulfillStatus: CARD_KEY_FULFILL_STATUS.NOT_APPLICABLE,
    },
    {
      sn: '3',
      goodsName: '卡密B',
      goodsType: 'E_COUPON',
      cardKeyFulfillStatus: CARD_KEY_FULFILL_STATUS.PENDING,
      cardKeys: [{ cardSecret: 'should-hide' }],
    },
  ]

  const lines = collectCardKeyFulfillLines(items)
  assert.equal(lines.length, 2)
  assert.equal(lines[0].cardKeys.length, 1)
  assert.equal(lines[1].cardKeys.length, 0) // PENDING 不带出明文

  assert.equal(orderHasCardKeyContent(items), true)
  const flat = flattenOrderCardKeys(items, true)
  assert.equal(flat.length, 1)
  assert.equal(flat[0].cardSecret, 'AAA')
  assert.equal(flat[0].goodsName, '卡密A')

  assert.equal(
    resolveCardKeyFulfillMessage({ status: CARD_KEY_FULFILL_STATUS.FAILED }),
    '发放失败'
  )
  assert.equal(resolveCardKeyFulfillMessage({ message: '自定义' }), '自定义')
})

if (failed) {
  console.error(`goods-type: ${failed} failed`)
  process.exit(1)
}
console.log('goods-type: ok')
