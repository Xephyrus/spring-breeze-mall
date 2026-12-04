#!/usr/bin/env node
/**
 * JSON 依赖守门：保证「业务代码不用 fastjson、支付宝带进来的是加固版」这两条不会被悄悄破坏。
 *
 * 背景：这轮把业务代码里的 fastjson2 全部换成了 Jackson（`JsonUtil`），并发现我们自己
 * 的 `dependencyManagement` 把支付宝 SDK 声明的 `fastjson:1.2.83_noneautotype`
 * 覆盖成了启用 autoType 的 `1.2.83` —— 相当于亲手把加固版换回普通版。
 *
 * 检查两件事：
 *   1. 依赖树里不能再出现 `com.alibaba.fastjson2`
 *   2. `com.alibaba:fastjson` 如果出现，必须是 `_noneautotype` 变体
 *
 * 用法：node backend/scripts/check-json-deps.mjs [--module framework]
 */
import { execSync } from 'node:child_process'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const here = path.dirname(fileURLToPath(import.meta.url))
const backendDir = path.resolve(here, '..')
const moduleArg = process.argv.indexOf('--module')
const moduleName = moduleArg > -1 ? process.argv[moduleArg + 1] : 'framework'
const isWin = process.platform === 'win32'
const mvnw = path.join(backendDir, isWin ? 'mvnw.cmd' : 'mvnw')

/** 跑 dependency:tree（不加 -q，否则拿不到树），返回整段输出 */
function dependencyTree() {
  const args = ['-B', '-pl', moduleName, 'dependency:tree']
  // 用 execSync + 字符串命令：避免「args 数组 + shell」的 DEP0190，也避开 .cmd 的引号转义问题
  return execSync(`"${mvnw}" ${args.join(' ')}`, {
    cwd: backendDir,
    encoding: 'utf8',
    maxBuffer: 32 * 1024 * 1024,
  })
}
const tree = dependencyTree()
const problems = []

if (/com\.alibaba\.fastjson2:fastjson2/.test(tree)) {
  problems.push('依赖树里仍有 com.alibaba.fastjson2:fastjson2 —— 业务代码应统一用 JsonUtil（Jackson）')
}

const fastjsonVersions = [...tree.matchAll(/com\.alibaba:fastjson:jar:([^\s:]+)/g)].map((m) => m[1])
for (const version of fastjsonVersions) {
  if (!version.endsWith('_noneautotype')) {
    problems.push(
      `com.alibaba:fastjson:${version} 不是 _noneautotype 变体 —— ` +
        '检查 backend/pom.xml 是否又加回了 fastjson 版本锁定（会覆盖支付宝 SDK 自带的加固版）',
    )
  }
}

if (problems.length > 0) {
  console.error(`✗ JSON 依赖检查未通过（module=${moduleName}）：`)
  for (const problem of problems) console.error(`  · ${problem}`)
  process.exit(1)
}

const detail = fastjsonVersions.length > 0 ? `；fastjson 仅剩 ${fastjsonVersions.join(', ')}（支付宝 SDK 带入）` : ''
console.log(`✓ JSON 依赖检查通过（module=${moduleName}）：无 fastjson2${detail}`)
