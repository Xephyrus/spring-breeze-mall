/**
 * 展示格式化纯函数回归（从 filters 抽出的 display-format）。
 */
import assert from 'node:assert/strict'
import { register } from 'node:module'
import { pathToFileURL } from 'node:url'

register('./ts-resolve-hook.mjs', pathToFileURL('./scripts/'))

const {
  noPassByName,
  clearStrComma,
  goodsFormatPrice,
  serviceStatusList,
  orderStatusList,
  formatGoodsSpecs,
  goodsDisplayPrice,
} = await import('../utils/display-format.ts')

let failed = 0
function check(title, fn) {
  try {
    fn()
  } catch (e) {
    failed++
    console.error(`  ✗ ${title}: ${e.message}`)
  }
}

check('noPassByName 按长度脱敏', () => {
  assert.equal(noPassByName(null), '')
  assert.equal(noPassByName('张三'), '*三') // len<=3
  assert.equal(noPassByName('王小明'), '*小明') // len=3 仍走 <=3
  assert.equal(noPassByName('王小明明'), '**明明') // 3<len<=6
  assert.equal(noPassByName('欧阳修仙者啊哈'), '欧阳****哈') // len>6
})

check('clearStrComma / goodsFormatPrice', () => {
  assert.equal(clearStrComma('1,234.56'), '1234.56')
  assert.deepEqual(goodsFormatPrice(1999), ['1999', '00'])
  assert.equal(goodsFormatPrice(undefined), undefined)
})

check('状态文案映射', () => {
  assert.equal(serviceStatusList('APPLY'), '申请售后')
  assert.equal(serviceStatusList('COMPLETE'), '完成售后')
  assert.equal(serviceStatusList('NOPE'), undefined)
  assert.equal(orderStatusList('UNPAID'), '未付款')
  assert.equal(orderStatusList('PARTS_DELIVERED'), '部分发货')
  assert.equal(orderStatusList('COMPLETE'), '已完成')
})

check('formatGoodsSpecs JSON / 纯文本 / 空', () => {
  assert.equal(formatGoodsSpecs(null), '默认')
  assert.equal(formatGoodsSpecs('红 M'), '红 M')
  assert.equal(formatGoodsSpecs('{"颜色":"红","尺码":"M","images":"x.png"}'), '红 M')
  assert.equal(formatGoodsSpecs('{bad'), '默认')
})

check('goodsDisplayPrice 单品立减用活动价', () => {
  assert.equal(
    goodsDisplayPrice({
      price: 100,
      promotionPrice: 80,
      promotionMap: { 'SINGLE_REDUCTION-1': {} },
    }),
    80
  )
  assert.equal(goodsDisplayPrice({ price: 100, promotionPrice: 0, promotionMap: {} }), 100)
  assert.equal(goodsDisplayPrice({ price: 50 }), 50)
})

if (failed) {
  console.error(`display-format: ${failed} failed`)
  process.exit(1)
}
console.log('display-format: ok')
