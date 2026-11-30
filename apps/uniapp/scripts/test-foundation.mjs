/**
 * foundation 通用工具回归：价格、手机打码、时间戳、倒计时、商品图解析。
 */
import assert from 'node:assert/strict'
import { register } from 'node:module'
import { pathToFileURL } from 'node:url'

register('./ts-resolve-hook.mjs', pathToFileURL('./scripts/'))

const {
  formatPrice,
  secrecyMobile,
  unixToDate,
  dateToUnix,
  countTimeDown,
  parseGoodsImageUrl,
  randomString,
} = await import('../utils/foundation.ts')

let failed = 0
function check(title, fn) {
  try {
    fn()
  } catch (e) {
    failed++
    console.error(`  ✗ ${title}: ${e.message}`)
  }
}

check('formatPrice：数字千分位两位小数；非法 → 0.00（shared）', () => {
  assert.equal(formatPrice(1234.5), '1,234.50')
  assert.equal(formatPrice(0), '0.00')
  assert.equal(formatPrice('x'), '0.00')
  assert.equal(formatPrice(null), '0.00')
})

check('secrecyMobile：11 位打码，其它原样', () => {
  assert.equal(secrecyMobile('13800138000'), '138****8000')
  assert.equal(secrecyMobile('010-12345678'), '010-12345678')
  assert.equal(secrecyMobile(''), '')
})

check('unixToDate / dateToUnix', () => {
  // foundation.unixToDate 吃的是毫秒 Date 构造：new Date(unix)
  // 传入秒级会错；这里用毫秒时间戳对齐实现
  const ms = Date.UTC(2026, 0, 2, 3, 4, 5)
  const formatted = unixToDate(ms, 'yyyy-MM-dd')
  assert.match(formatted, /^2026-01-0[12]$/) // 时区可能导致日期差一天
  const sec = dateToUnix('2026-01-02 00:00:00')
  assert.equal(typeof sec, 'number')
  assert.ok(sec > 0)
})

check('countTimeDown 拆天时分秒并补零', () => {
  assert.deepEqual(countTimeDown(90061), {
    day: '01',
    hours: '01',
    minutes: '01',
    seconds: '01',
  })
  assert.deepEqual(countTimeDown(5), {
    day: '00',
    hours: '00',
    minutes: '00',
    seconds: '05',
  })
})

check('parseGoodsImageUrl：纯 URL / JSON / 非法', () => {
  assert.equal(parseGoodsImageUrl('https://cdn.example/a.jpg'), 'https://cdn.example/a.jpg')
  assert.equal(
    parseGoodsImageUrl('{"url":"https://cdn.example/b.jpg","name":"b.jpg"}'),
    'https://cdn.example/b.jpg'
  )
  assert.equal(parseGoodsImageUrl(null), '')
  assert.equal(parseGoodsImageUrl('not-a-url'), '')
  assert.equal(parseGoodsImageUrl(123), '')
})

check('randomString 长度', () => {
  assert.equal(randomString(8).length, 8)
  assert.equal(randomString().length, 32)
})

if (failed) {
  console.error(`foundation: ${failed} failed`)
  process.exit(1)
}
console.log('foundation: ok')
