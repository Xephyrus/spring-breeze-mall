#!/usr/bin/env node
/**
 * 依赖降级检查：Maven 的 dependencyManagement / 传递依赖冲突，
 * 最终都可能选中一个**比上游库要求更低**的版本。
 *
 * 这类问题编译期完全看不出来，运行期才炸成 NoSuchMethodError —— 本轮就踩过一次：
 * poi 5.4.0 要求 commons-io 2.18.0，但版本锁定把它压到 2.14.0，
 * 于是 Excel 导入全部报 `BoundedInputStream.builder()` 找不到。
 *
 * 检查两条路径（都来自 `dependency:tree -Dverbose`）：
 *   1. `(version managed from X)`：实际选中 Y，库要求 X ⇒ Y < X 即降级；
 *   2. `(... omitted for conflict with Y)`：被丢弃的版本 X 高于胜出的 Y ⇒ 降级。
 *
 * 退出码：发现降级返回 1（CI 里直接失败），否则 0。
 *
 * 用法：
 *   node backend/scripts/check-dependency-downgrades.mjs            # 检查 framework
 *   node backend/scripts/check-dependency-downgrades.mjs --module manager-api
 */
import { execFileSync } from 'node:child_process'
import fs from 'node:fs'
import os from 'node:os'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const here = path.dirname(fileURLToPath(import.meta.url))
const backendDir = path.resolve(here, '..')
const moduleArgIndex = process.argv.indexOf('--module')
const moduleName = moduleArgIndex > -1 ? process.argv[moduleArgIndex + 1] : 'framework'

/**
 * 版本号比较：支持 4.2.17.Final、33.7.2-jre、1.1.10.9 这类写法。
 * 数段按数值比，非数段按字典序，缺省段视为 0。
 */
export function compareVersions(a, b) {
  const split = (v) => String(v).split(/[.\-_+]/).filter((s) => s !== '')
  const pa = split(a)
  const pb = split(b)
  const len = Math.max(pa.length, pb.length)
  for (let i = 0; i < len; i++) {
    const x = pa[i]
    const y = pb[i]
    if (x === undefined) return y === undefined ? 0 : compareVersions('0', y)
    if (y === undefined) return compareVersions(x, '0')
    const nx = /^\d+$/.test(x)
    const ny = /^\d+$/.test(y)
    if (nx && ny) {
      const diff = Number(x) - Number(y)
      if (diff !== 0) return diff > 0 ? 1 : -1
    } else if (nx !== ny) {
      // 纯数字段优先于限定符（1.0 > 1.0-rc1）
      return nx ? 1 : -1
    } else if (x !== y) {
      return x > y ? 1 : -1
    }
  }
  return 0
}

/** 解析 dependency:tree -Dverbose 的文本，返回降级项 */
export function findDowngrades(text) {
  const findings = []
  for (const rawLine of text.split(/\r?\n/)) {
    const line = rawLine.trim()
    if (!line.startsWith('|') && !line.startsWith('+-') && !line.startsWith('\\-')) continue

    // 情形 1： (version managed from X) —— 行首显示的版本是最终选中版本
    const managedFrom = line.match(/\(version managed from ([^\s;)]+)/)
    if (managedFrom) {
      const requested = managedFrom[1]
      const selected = line.match(/:jar:([^\s:)]+)/)
      if (selected && compareVersions(selected[1], requested) < 0) {
        findings.push({
          kind: 'managed 降级',
          artifact: artifactOf(line),
          selected: selected[1],
          requested,
          detail: line,
        })
      }
    }

    // 情形 2： (... omitted for conflict with Y) —— 被丢弃的版本 X 高于选中 Y
    const omitted = line.match(/omitted for conflict with ([^\s)]+)/)
    if (omitted) {
      const winner = omitted[1]
      const dropped = line.match(/:jar:([^\s:)]+)/)
      if (dropped && compareVersions(dropped[1], winner) > 0) {
        findings.push({
          kind: '冲突降级',
          artifact: artifactOf(line),
          selected: winner,
          requested: dropped[1],
          detail: line,
        })
      }
    }
  }
  return findings
}

function artifactOf(line) {
  const m = line.match(/([\w.\-]+):([\w.\-]+):jar:/)
  return m ? `${m[1]}:${m[2]}` : line
}

function main() {
  const treeFile = path.join(os.tmpdir(), `dep-tree-${moduleName}-${Date.now()}.txt`)
  const mvnArgs = ['-B', '-q', '-pl', moduleName, 'dependency:tree', '-Dverbose', `-DoutputFile=${treeFile}`]
  // Windows 上 mvnw 是 .cmd，必须经 cmd.exe 调；不要用 shell:true + args（Node 会告警参数未转义）
  const isWindows = process.platform === 'win32'
  const cmd = isWindows ? process.env.ComSpec ?? 'cmd.exe' : './mvnw'
  const args = isWindows ? ['/d', '/c', 'mvnw.cmd', ...mvnArgs] : mvnArgs

  console.log(`检查模块 ${moduleName} 的依赖降级（dependency:tree -Dverbose）…`)
  try {
    execFileSync(cmd, args, { cwd: backendDir, stdio: 'inherit' })
  } catch {
    // dependency:tree 偶尔会把 "omitted" 细节打到 stderr 且返回非 0，这里只在没产物时失败
    if (!fs.existsSync(treeFile)) {
      console.error('dependency:tree 执行失败，无法检查依赖降级')
      process.exit(1)
    }
  }

  const text = fs.readFileSync(treeFile, 'utf8')
  fs.rmSync(treeFile, { force: true })

  const findings = findDowngrades(text)
  if (!findings.length) {
    console.log(`OK：${moduleName} 没有被强制降级的依赖（版本管理与冲突仲裁都取的是较高版本）`)
    return
  }

  console.error(`发现 ${findings.length} 处依赖降级：`)
  for (const f of findings) {
    console.error(`  [${f.kind}] ${f.artifact}: 选中 ${f.selected} < 要求 ${f.requested}`)
  }
  console.error('\n修法：把版本锁定抬到「要求的最低版本」及以上，或排除不需要的传递依赖。')
  process.exit(1)
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  main()
}
