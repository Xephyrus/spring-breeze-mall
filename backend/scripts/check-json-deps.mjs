#!/usr/bin/env node
/**
 * JSON 依赖守门：业务 JSON 走 Jackson；支付宝 SDK 的 fastjson 只能以 Fastjson2 兼容层存在，
 * 并且只能由 alipay-sdk-bridge 引入。
 *
 * 规则：
 *   1. 任何模块禁止 com.alibaba:fastjson:1.x
 *   2. alipay-sdk-bridge 必须带 com.alibaba:fastjson:2.x（兼容层，optional + shade）
 *   3. framework / *-api：
 *      - pom 不得直接声明 com.alibaba:fastjson / com.alibaba.fastjson2 / com.alipay.sdk:alipay-sdk-java
 *      - dependency:tree 里若出现 fastjson / fastjson2，必须挂在 alipay-sdk-bridge 之下
 *      - alipay-sdk-java 允许作为 bridge 的传递依赖（业务编译需要）
 *
 * 用法：
 *   node backend/scripts/check-json-deps.mjs
 *   node backend/scripts/check-json-deps.mjs --module framework
 */
import { execSync } from 'node:child_process'
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const here = path.dirname(fileURLToPath(import.meta.url))
const backendDir = path.resolve(here, '..')
const moduleArg = process.argv.indexOf('--module')
const isWin = process.platform === 'win32'
const mvnw = path.join(backendDir, isWin ? 'mvnw.cmd' : 'mvnw')

const BUSINESS_MODULES = ['framework', 'manager-api', 'buyer-api', 'im-api']
const modulesToCheck =
  moduleArg > -1 ? [process.argv[moduleArg + 1]] : ['alipay-sdk-bridge', ...BUSINESS_MODULES]

const FORBIDDEN_DIRECT = [
  'com.alibaba:fastjson',
  'com.alibaba.fastjson2:fastjson2',
  'com.alibaba.fastjson2:fastjson2-extension',
  'com.alipay.sdk:alipay-sdk-java',
]

function dependencyTree(moduleName) {
  const args = ['-B', '-pl', moduleName, 'dependency:tree']
  const output = execSync(`"${mvnw}" ${args.join(' ')}`, {
    cwd: backendDir,
    encoding: 'utf8',
    maxBuffer: 32 * 1024 * 1024,
  })
  // dependency:tree 在 POM 缺失时可能仍以 0 退出，只是省略整棵子树。
  // 这种“不完整但成功”的输出不能让后面的 fastjson 扫描误判为通过。
  const incomplete = output
    .split(/\r?\n/)
    .find((line) =>
      /The POM for .+ is missing|Could not resolve dependencies|Non-resolvable/.test(line),
    )
  if (incomplete) {
    throw new Error(`依赖树不完整（${moduleName}）：${incomplete.trim()}`)
  }
  return output
}

function readPom(moduleName) {
  return fs.readFileSync(path.join(backendDir, moduleName, 'pom.xml'), 'utf8')
}

function isFastjson1(version) {
  const numeric = version.replace(/_noneautotype$/, '').split('.').map(Number)
  return numeric.length >= 2 && numeric[0] === 1
}

function isFastjson2Compat(version) {
  const numeric = version.replace(/_noneautotype$/, '').split('.').map(Number)
  return numeric.length >= 2 && numeric[0] >= 2
}

/**
 * 解析 dependency:tree 文本：找出坐标是否出现在 alipay-sdk-bridge 子树内。
 * 依据缩进前缀（|  / +- / \\-）判断父子关系。
 */
function analyzeTree(tree) {
  const lines = tree
    .split(/\r?\n/)
    .map((line) => line.replace(/^\[INFO\]\s?/, ''))
    .filter((line) => /[\\+|\\]-\s/.test(line) || line.includes('cn.breeze:'))

  const stack = [] // { depth, ga }
  const findings = []

  for (const line of lines) {
    const match = line.match(/^([\s|\\+\-\\]*)(?:[\+\`\\]\\- |\\- )([^:\s]+):([^:\s]+):jar:([^:\s]+)/)
    // Maven tree uses "+- " or "\- " after a prefix of "|  " / "   "
    const m =
      line.match(/^(.*?)([+]--|\\--) ([^:]+):([^:]+):jar:([^:]+)/) ||
      line.match(/^(.*?)([+]-\s|\\-\s)([^:]+):([^:]+):jar:([^:\s]+)/)
    if (!m) continue
    const prefix = m[1] || ''
    // depth ≈ number of indent units; "|  " or "   " are 3 chars each roughly
    const depth = Math.floor(prefix.replace(/\+/g, '').length / 3)
    const ga = `${m[3]}:${m[4]}`
    const version = m[5]
    while (stack.length && stack[stack.length - 1].depth >= depth) stack.pop()
    const ancestors = stack.map((x) => x.ga)
    stack.push({ depth, ga })
    findings.push({ ga, version, ancestors, underBridge: ancestors.includes('cn.breeze:alipay-sdk-bridge') })
  }
  return findings
}

const problems = []
const summaries = []

// 先 install bridge：shade 后的 dependency-reduced-pom + optional 依赖。
// 同时 install framework：API 模块单独跑 dependency:tree 时，framework 必须已进本地仓库，
// 否则 Maven 只警告“POM missing”并省略 framework 子树，门禁会假通过。
const needsFramework = modulesToCheck.some((moduleName) => BUSINESS_MODULES.includes(moduleName))
const installModules = needsFramework ? ['alipay-sdk-bridge', 'framework'] : ['alipay-sdk-bridge']
try {
  execSync(`"${mvnw}" -B -pl ${installModules.join(',')} -am install -DskipTests`, {
    cwd: backendDir,
    encoding: 'utf8',
    stdio: ['ignore', 'pipe', 'pipe'],
    maxBuffer: 32 * 1024 * 1024,
  })
} catch (error) {
  console.error('✗ 无法 install alipay-sdk-bridge，JSON 依赖检查中止：')
  console.error(error.stderr || error.message)
  process.exit(1)
}

for (const moduleName of modulesToCheck) {
  let tree
  try {
    tree = dependencyTree(moduleName)
  } catch (error) {
    console.error(`✗ 无法完整解析 ${moduleName} 的依赖树：`)
    console.error(error.stdout || error.message)
    process.exit(1)
  }
  const findings = analyzeTree(tree)
  const fastjson = findings.filter((f) => f.ga === 'com.alibaba:fastjson')
  const fastjson2 = findings.filter(
    (f) => f.ga === 'com.alibaba.fastjson2:fastjson2' || f.ga === 'com.alibaba.fastjson2:fastjson2-extension',
  )

  if (BUSINESS_MODULES.includes(moduleName)) {
    const pom = readPom(moduleName)
    for (const coord of FORBIDDEN_DIRECT) {
      const [g, a] = coord.split(':')
      // 粗检：dependencies 段里同时出现 groupId/artifactId（忽略 dependencyManagement 由父 POM 管理）
      const direct =
        pom.includes(`<artifactId>${a}</artifactId>`) &&
        pom.includes(`<groupId>${g}</groupId>`) &&
        !pom.includes(`<!-- ${coord} allowed`)
      if (direct && moduleName !== 'alipay-sdk-bridge') {
        // framework 等不应直接声明；允许在注释里提到
        const depsBlock = pom.split('<dependencies>')[1]?.split('</dependencies>')[0] || ''
        if (depsBlock.includes(`<artifactId>${a}</artifactId>`) && depsBlock.includes(`<groupId>${g}</groupId>`)) {
          problems.push(`${moduleName}/pom.xml 直接声明了 ${coord} —— 只能依赖 cn.breeze:alipay-sdk-bridge`)
        }
      }
    }
  }

  for (const item of fastjson) {
    if (isFastjson1(item.version)) {
      problems.push(`${moduleName}: 解析到 fastjson 1.x (${item.version})，必须使用 2.x 兼容层`)
    }
  }

  if (moduleName === 'alipay-sdk-bridge') {
    if (fastjson.length === 0) {
      problems.push(`${moduleName}: 缺少 com.alibaba:fastjson:2.x 兼容层`)
    }
    for (const item of fastjson) {
      if (!isFastjson2Compat(item.version)) {
        problems.push(`${moduleName}: fastjson 版本无法识别为 2.x 兼容层：${item.version}`)
      }
    }
    summaries.push(
      `${moduleName}: fastjson=${fastjson.map((f) => f.version).join(',') || '-'}；` +
        `engine=${fastjson2.map((f) => `${f.ga}@${f.version}`).join(',') || '-'}`,
    )
    continue
  }

  for (const item of [...fastjson, ...fastjson2]) {
    if (!item.underBridge) {
      problems.push(
        `${moduleName}: ${item.ga}:${item.version} 未挂在 alipay-sdk-bridge 下（ancestors=${item.ancestors.join(' > ') || '-'}）`,
      )
    }
  }

  summaries.push(
    `${moduleName}: fastjson/fastjson2 仅经 bridge` +
      (fastjson.length || fastjson2.length
        ? `（${[...fastjson, ...fastjson2].map((f) => `${f.ga}:${f.version}`).join(', ')}）`
        : '（当前树中未展开或已 shade 收敛）'),
  )
}

if (problems.length > 0) {
  console.error('✗ JSON 依赖检查未通过：')
  for (const problem of problems) console.error(`  · ${problem}`)
  process.exit(1)
}

console.log('✓ JSON 依赖检查通过：')
for (const line of summaries) console.log(`  · ${line}`)
