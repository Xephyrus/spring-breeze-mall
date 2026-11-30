/**
 * `utils/foundation.ts` 的银行卡号校验（Luhn）回归测试。
 *
 * 背景：这个函数刚把 `var` 全部收敛成 const/let，并补了输入合法性校验
 * （原来空串会因 `'' == 0` 的宽松比较被判为合法）。测试锁住两件事：
 *  1. 合法卡号（Luhn 校验通过）返回 true；
 *  2. 非法输入（改错一位、位数不足、含非数字、空串）返回 false。
 *
 * 合法样本用 Luhn 算法现算，避免手抄卡号出错。
 */
import assert from 'node:assert/strict'
import { register } from 'node:module'
import { pathToFileURL } from 'node:url'

register('./ts-resolve-hook.mjs', pathToFileURL('./scripts/'))

const { checkBankNo } = await import('../utils/foundation.ts')

/** 标准 Luhn 校验（与 checkBankNo 相互独立，用来生成/验证样本） */
function luhnValid(card) {
  let sum = 0
  let double = false
  for (let i = card.length - 1; i >= 0; i--) {
    let d = Number(card[i])
    if (double) {
      d *= 2
      if (d > 9) d -= 9
    }
    sum += d
    double = !double
  }
  return sum % 10 === 0
}

/** 用给定前缀 + 序号生成一张 Luhn 合法的卡（16/19 位各取几张） */
function makeCard(prefix, length, seed) {
  const bodyLen = length - 1
  let body = prefix + String(seed).padStart(bodyLen - prefix.length, '0')
  body = body.slice(0, bodyLen)
  for (let d = 0; d <= 9; d++) {
    const candidate = body + d
    if (luhnValid(candidate)) return candidate
  }
  throw new Error(`无法生成合法卡号: ${prefix}/${length}`)
}

const valid = [
  makeCard('622202', 19, 1),
  makeCard('622848', 19, 2),
  makeCard('622588', 16, 3),
  makeCard('622202', 16, 4),
  makeCard('402791', 15, 5), // 15 位的 American Express 风格
]

/** 把一个合法卡号改坏（末位 +1，模 10 后必然 Luhn 失败） */
const broken = (card) => card.slice(0, -1) + ((Number(card.slice(-1)) + 1) % 10)

const invalid = [
  broken(valid[0]),
  broken(valid[1]),
  '1234', // 位数不足
  'abcd2020200112233445', // 含非数字
  '', // 空串（修复前会误判为合法）
  '   ', // 空白
]

let failed = 0
for (const card of valid) {
  try {
    assert.equal(checkBankNo(card), true, `应判定为合法：${card}`)
  } catch (e) {
    failed++
    console.error(`  ✗ ${e.message}`)
  }
}
for (const card of invalid) {
  try {
    assert.equal(checkBankNo(card), false, `应判定为非法：${JSON.stringify(card)}`)
  } catch (e) {
    failed++
    console.error(`  ✗ ${e.message}`)
  }
}

if (failed) {
  console.error(`checkBankNo: ${failed} 个用例失败`)
  process.exit(1)
}
console.log(
  `checkBankNo: ${valid.length + invalid.length} 个用例通过（合法 ${valid.length} / 非法 ${invalid.length}）`
)
