#!/usr/bin/env node
/**
 * 鉴权面静态巡检（人工复核用，不接入 CI）。
 *
 * 做什么：扫 `manager-api` 的 `/store/**` 控制器与 `buyer-api` 的 `/buyer/**` 控制器，
 * 找出「接收 id/sn 之类参数、方法体里却看不到归属校验」的方法，按文件:行输出。
 *
 * 为什么只做提示不做结论：
 * - 这个项目常见「服务层校验归属」的写法，控制器不写检查也可能是安全的；
 * - 反过来，控制器写了检查也可能被后续重构成漏洞。
 * 所以脚本只负责把候选缩小到个位数，最终由人读代码确认。
 *
 * 用法：
 *   node backend/scripts/audit-authz.mjs            # 同时扫 store + buyer
 *   node backend/scripts/audit-authz.mjs store      # 只扫商家端 /store/**
 *   node backend/scripts/audit-authz.mjs buyer      # 只扫买家端 /buyer/**
 *
 * 已确认安全的写法（脚本视为「有归属校验」）：
 * - `OperationalJudgment.judgment(entity)`（按 memberId/storeId 判定，MANAGER 放行）
 * - `UserContext.getCurrentUser().getStoreId()/getId()` 取当前主体
 * - `memberId()` 之类的 Controller 私有方法
 * - `checkStoreAuthority` / `checkAuthority` 等显式校验
 */
import fs from 'node:fs'
import path from 'node:path'

const SCOPE = process.argv[2] || 'all'
const SKIP_DIRS = new Set(['target', 'node_modules', '.git'])

const SCOPING =
  /(UserContext|getStoreId|getMemberId|memberId\(\)|OperationalJudgment|judgment\(|checkStoreAuthority|checkAuthority|MemberSecuritySupport|assertOwn)/

const ID_PARAM =
  /\b(?:String|Long|long|int|Integer|List<String>)\s+(id|ids|sn|orderSn|order_sn|code|key|memberId|storeId|goodsId|skuId|receiptId|afterSaleSn)\b/

const RISKY_CALL = /(\.getById|\.removeById|\.updateById|\.getBySn|\.get\(|\.remove\(|\.delete\(|\.update\(|\.detail\()/

function walk(dir, out = []) {
  if (!fs.existsSync(dir)) return out
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name)
    if (entry.isDirectory()) {
      if (SKIP_DIRS.has(entry.name)) continue
      walk(full, out)
    } else if (entry.name.endsWith('.java')) {
      out.push(full)
    }
  }
  return out
}

/** 粗粒度切方法：修饰符行 + 签名（可跨行）+ 花括号配平的方法体 */
function methodsOf(file) {
  const lines = fs.readFileSync(file, 'utf8').split(/\r?\n/)
  const out = []
  for (let i = 0; i < lines.length; i++) {
    if (!/^\s{4}(public|protected)\s/.test(lines[i]) || !lines[i].includes('(')) continue

    let sig = lines[i]
    let j = i
    while (!sig.includes('{') && j + 1 < lines.length && j - i < 10) {
      j++
      sig += ' ' + lines[j].trim()
    }
    const nameMatch = /(public|protected)\s+[\w<>[\],.\s?]+\s+(\w+)\s*\(/.exec(sig)
    if (!nameMatch) continue

    let depth = 0
    let started = false
    let body = ''
    for (let k = j; k < lines.length && k < j + 200; k++) {
      for (const ch of lines[k]) {
        if (ch === '{') {
          depth++
          started = true
        } else if (ch === '}') {
          depth--
        }
      }
      body += lines[k] + '\n'
      if (started && depth === 0) break
    }

    out.push({ name: nameMatch[2], line: i + 1, sig, body })
    i = j
  }
  return out
}

const TARGETS = [
  {
    key: 'store',
    root: 'backend/manager-api/src/main/java',
    prefix: /@RequestMapping\("\/store/,
    label: '商家端 /store/**',
  },
  {
    key: 'buyer',
    root: 'backend/buyer-api/src/main/java',
    prefix: /@RequestMapping\("\/buyer/,
    label: '买家端 /buyer/**',
  },
].filter((t) => SCOPE === 'all' || SCOPE === t.key)

let total = 0
for (const target of TARGETS) {
  const hits = []
  for (const file of walk(target.root)) {
    if (!target.prefix.test(fs.readFileSync(file, 'utf8'))) continue
    for (const method of methodsOf(file)) {
      const params = method.sig.slice(method.sig.indexOf('('), method.sig.indexOf(')') + 1)
      if (!ID_PARAM.test(params)) continue
      if (!RISKY_CALL.test(method.body)) continue
      if (SCOPING.test(method.body)) continue
      hits.push({
        file: file.split(path.sep).join('/').replace(`${target.root}/cn/breeze/controller/`, ''),
        line: method.line,
        name: method.name,
        params: params.replace(/\s+/g, ' ').slice(0, 100),
      })
    }
  }

  console.log(`\n[${target.label}] 疑似缺少归属校验：${hits.length} 处`)
  for (const hit of hits) console.log(`  ${hit.file}:${hit.line}  ${hit.name}${hit.params}`)
  total += hits.length
}

console.log(
  `\n合计 ${total} 处候选。逐条确认：控制器是否已校验归属，或服务层是否按当前主体过滤；` +
    '确认安全的不必改动，有问题的按 OperationalJudgment / 当前主体条件修复。'
)
