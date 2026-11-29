/**
 * regexp 的回归测试（Node 24 直接跑 TS，无需构建）。
 *
 * 重点锁住三件事：
 * 1. positiveInteger / nonNegativeInteger 的语义差异（0、前导 0）；
 * 2. integerRule 的锚点（历史上 INTEGER 少了分组，1.5 / 1abc / abc0 都能过）；
 * 3. 其它常用正则的基本命中与拒绝。
 *
 * 运行：node --experimental-strip-types packages/shared/test/regexp.test.mjs
 */
import assert from 'node:assert/strict'
import {
  positiveInteger,
  nonNegativeInteger,
  integerRule,
  numberRule,
  mobile,
  email,
  password,
  money,
  IDCard,
  TINumber,
  licenseNum,
  TEL,
} from '../src/regexp.ts'

let passed = 0
const failures = []

function check(name, fn) {
  try {
    fn()
    passed++
  } catch (e) {
    failures.push(`${name}: ${e.message}`)
  }
}

function expectMatch(re, value) {
  assert.equal(re.test(value), true, `期望 ${JSON.stringify(value)} 通过`)
}

function expectReject(re, value) {
  assert.equal(re.test(value), false, `期望 ${JSON.stringify(value)} 不通过`)
}

check('positiveInteger 接受正整数', () => {
  for (const v of ['1', '2', '10', '999']) expectMatch(positiveInteger, v)
})

check('positiveInteger 拒绝 0 / 前导 0 / 小数 / 负数 / 空串', () => {
  for (const v of ['0', '01', '007', '1.5', '-1', '', 'abc', '1abc']) expectReject(positiveInteger, v)
})

check('nonNegativeInteger 接受 0 与正整数', () => {
  for (const v of ['0', '1', '10']) expectMatch(nonNegativeInteger, v)
})

check('nonNegativeInteger 沿用旧行为：允许前导 0', () => {
  for (const v of ['007', '01']) expectMatch(nonNegativeInteger, v)
})

check('nonNegativeInteger 拒绝小数 / 负数 / 空串', () => {
  for (const v of ['1.5', '-1', '', 'abc']) expectReject(nonNegativeInteger, v)
})

check('integerRule 接受 0 与最多 11 位整数', () => {
  for (const v of ['0', '1', '10', '12345678901']) expectMatch(integerRule.pattern, v)
})

check('integerRule 拒绝前导 0 / 超长 / 小数 / 混入字母（原 INTEGER 的漏网输入）', () => {
  for (const v of ['01', '007', '123456789012', '1.5', '1abc', 'abc0', '-1', '']) {
    expectReject(integerRule.pattern, v)
  }
})

check('integerRule 带提示文案', () => {
  assert.equal(integerRule.message, '请输入正整数')
})

check('numberRule 允许正负号与空整数部分', () => {
  for (const v of ['1', '-1', '+1', '']) expectMatch(numberRule.pattern, v)
  for (const v of ['1.5', 'abc', '1a']) expectReject(numberRule.pattern, v)
})

check('mobile', () => {
  for (const v of ['13800138000', '19912345678']) expectMatch(mobile, v)
  for (const v of ['1234', '23800138000', '1380013800']) expectReject(mobile, v)
})

check('email', () => {
  expectMatch(email, 'a.b+c@example.com')
  for (const v of ['a@', '@example.com', 'a b@example.com']) expectReject(email, v)
})

check('password 6-20 位且允许的字符集', () => {
  expectMatch(password, 'abc123')
  for (const v of ['abc12', 'a'.repeat(21), 'abc 123', '中文密码123']) expectReject(password, v)
})

check('money', () => {
  for (const v of ['0', '1', '12.5', '0.5']) expectMatch(money, v)
  for (const v of ['01', '1.234', '-1', 'abc']) expectReject(money, v)
})

check('IDCard 15 / 18 位', () => {
  for (const v of ['110101199003071234', '110101900307123', '11010119900307123X', '11010119900307123x']) {
    expectMatch(IDCard, v)
  }
  for (const v of ['11010119900307123', 'abc']) expectReject(IDCard, v)
})

check('TINumber 15 位 / 18-20 位', () => {
  expectMatch(TINumber, '123456123456789')
  for (const v of ['12345', 'abcdefghijklmnopq']) expectReject(TINumber, v)
})

check('licenseNum 15 位或 18 位统一社会信用代码', () => {
  for (const v of ['91350100M000100Y43', '123456789012345']) expectMatch(licenseNum, v)
  for (const v of ['91350100M000100Y4', 'abc']) expectReject(licenseNum, v)
})

check('TEL 固定电话', () => {
  expectMatch(TEL, '010-12345678')
  expectReject(TEL, '01012345678')
})

if (failures.length) {
  console.error(`\nregexp 测试失败 ${failures.length} 项：`)
  for (const f of failures) console.error(`  ${f}`)
  process.exit(1)
}
console.log(`regexp: ${passed} 组用例通过（正/负样本各含边界值）`)
