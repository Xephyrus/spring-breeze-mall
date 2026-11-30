/**
 * 礼品卡展示工具回归：面值格式、有效期、选中态、操作文案。
 */
import assert from 'node:assert/strict'
import { register } from 'node:module'
import { pathToFileURL } from 'node:url'

register('./ts-resolve-hook.mjs', pathToFileURL('./scripts/'))

const {
  formatGiftFaceValue,
  formatGiftExpire,
  resolveMemberCardId,
  decorateGiftCard,
  giftCardActionLabel,
  GIFT_CARD_STATUS,
} = await import('../utils/gift-card.ts')

let failed = 0
function check(title, fn) {
  try {
    fn()
  } catch (e) {
    failed++
    console.error(`  ✗ ${title}: ${e.message}`)
  }
}

check('面值格式化', () => {
  assert.equal(formatGiftFaceValue(null), '—')
  assert.equal(formatGiftFaceValue(''), '—')
  assert.equal(formatGiftFaceValue(100), '100')
  assert.equal(formatGiftFaceValue(99.5), '99.5')
  assert.equal(formatGiftFaceValue('abc'), 'abc')
})

check('有效期：空 / 非法 / 2099+ 视为长期有效', () => {
  assert.equal(formatGiftExpire(null), '长期有效')
  assert.equal(formatGiftExpire({}), '长期有效')
  assert.equal(formatGiftExpire({ expireTime: 'not-a-date' }), '长期有效')
  assert.equal(formatGiftExpire({ expireTime: '2099-01-01T00:00:00' }), '长期有效')
  assert.equal(formatGiftExpire({ expireTime: '2027-06-15T12:00:00' }), '2027-06-15 到期')
})

check('memberCardId 解析与装饰', () => {
  assert.equal(resolveMemberCardId(null), '')
  assert.equal(resolveMemberCardId({ memberCardId: 9 }), '9')
  assert.equal(resolveMemberCardId({ id: 3 }), '3')

  const decorated = decorateGiftCard({ id: 1, faceValue: 50, expireTime: '' }, [1, 2])
  assert.equal(decorated.selected, true)
  assert.equal(decorated.faceText, '50')
  assert.equal(decorated.expireText, '长期有效')

  assert.equal(giftCardActionLabel(GIFT_CARD_STATUS.PENDING_ACTIVATION), '激活自用')
  assert.equal(giftCardActionLabel(GIFT_CARD_STATUS.AVAILABLE), '去使用')
  assert.equal(giftCardActionLabel(GIFT_CARD_STATUS.UNAVAILABLE), '不可用')
})

if (failed) {
  console.error(`gift-card: ${failed} failed`)
  process.exit(1)
}
console.log('gift-card: ok')
