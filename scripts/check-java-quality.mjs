#!/usr/bin/env node
/**
 * Java 质量预算门禁：读 PMD / SpotBugs / JaCoCo 报告，和基线比较。
 *
 * 为什么是「预算」而不是「fail on violation」
 *   存量的 PMD/SpotBugs 违规上千条，一次性 fail 会让所有人无法提交。
 *   这里沿用前端 ts-nocheck 预算、迁移守门的老办法：记录基线，只拦增量；
 *   修掉存量后 `--update` 收窄基线，数字只允许往下走。
 *
 * 报告新鲜度
 *   报告是构建产物，可能过期、也可能由另一套配置生成（例如临时改了排除文件）。
 *   所以先比对时间戳：报告必须比「模块源码」和「.quality 配置 / pom」都新，
 *   否则直接失败并要求重跑 `./mvnw -B -Pquality test`——避免拿旧报告骗过门禁。
 *
 * 依赖：
 *   backend/.quality/baseline.json              基线（本脚本生成/更新）
 *   backend/<module>/target/pmd.xml               PMD 报告
 *   backend/<module>/target/spotbugsXml.xml       SpotBugs 报告
 *   backend/<module>/target/site/jacoco/jacoco.xml  覆盖率报告
 *   产出方式：在 backend/ 下跑 mvn -Pquality test
 *
 * 用法：
 *   node scripts/check-java-quality.mjs            校验（CI 用）
 *   node scripts/check-java-quality.mjs --update   重新生成基线（修完存量后，PR 里说明）
 */
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')
const backendDir = path.join(repoRoot, 'backend')
const baselineFile = path.join(backendDir, '.quality', 'baseline.json')

/** 覆盖率允许的波动（百分点）：只允许持平或上升 */
const COVERAGE_TOLERANCE = 0.5

/** 参与门禁的模块（architecture-tests 只跑规则，不计入） */
const MODULES = ['framework', 'manager-api', 'buyer-api', 'im-api']

function readIfExists(file) {
  return fs.existsSync(file) ? fs.readFileSync(file, 'utf8') : null
}

function countMatches(text, pattern) {
  return (text.match(pattern) ?? []).length
}

/** 递归找目录下指定后缀的最新修改时间（毫秒），不存在返回 0 */
function newestMtime(dir, extension) {
  let newest = 0
  if (!fs.existsSync(dir)) return newest
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name)
    if (entry.isDirectory()) newest = Math.max(newest, newestMtime(full, extension))
    else if (entry.name.endsWith(extension)) newest = Math.max(newest, fs.statSync(full).mtimeMs)
  }
  return newest
}

/** pom / PMD 规则集 / SpotBugs 排除文件里最新的修改时间：配置变了旧报告就不能再用 */
function newestQualityConfigMtime() {
  return [
    path.join(backendDir, 'pom.xml'),
    path.join(backendDir, '.quality', 'pmd-ruleset.xml'),
    path.join(backendDir, '.quality', 'spotbugs-exclude.xml'),
  ].reduce((max, file) => (fs.existsSync(file) ? Math.max(max, fs.statSync(file).mtimeMs) : max), 0)
}

function readPmd(module) {
  const file = path.join(backendDir, module, 'target', 'pmd.xml')
  const text = readIfExists(file)
  if (text === null) return null
  return {
    violations: countMatches(text, /<violation\b/g),
    // PMD 处理错误（解析不了文件）在报告里是 <error>，不能当成 0 违规静默通过
    errors: countMatches(text, /<error\b/g),
    mtime: fs.statSync(file).mtimeMs,
  }
}

function readSpotbugs(module) {
  const file = path.join(backendDir, module, 'target', 'spotbugsXml.xml')
  const text = readIfExists(file)
  if (text === null) return null
  return {
    bugs: countMatches(text, /<BugInstance\b/g),
    mtime: fs.statSync(file).mtimeMs,
  }
}

/**
 * 汇总 JaCoCo 行覆盖率：按 missed/covered 行数加权，而不是简单平均各模块。
 *
 * jacoco.xml 里 class/package/report 三层都有 LINE counter，只有**最后一个**是整份报告的汇总
 * （根级 counter 顺序：INSTRUCTION / BRANCH / LINE / COMPLEXITY / METHOD / CLASS）。
 */
function readCoverage(module) {
  const file = path.join(backendDir, module, 'target', 'site', 'jacoco', 'jacoco.xml')
  const text = readIfExists(file)
  if (text === null) return null
  const matches = [...text.matchAll(/<counter type="LINE" missed="(\d+)" covered="(\d+)"\/>/g)]
  if (matches.length === 0) return { missed: 0, covered: 0, mtime: fs.statSync(file).mtimeMs }
  const root = matches[matches.length - 1]
  return {
    missed: Number(root[1]),
    covered: Number(root[2]),
    mtime: fs.statSync(file).mtimeMs,
  }
}

function collect() {
  const pmd = {}
  const spotbugs = {}
  const coverage = {}
  const missing = []
  const stale = []
  let pmdTotal = 0
  let pmdErrors = 0
  let spotbugsTotal = 0
  let missed = 0
  let covered = 0

  const configMtime = newestQualityConfigMtime()

  for (const module of MODULES) {
    const p = readPmd(module)
    const s = readSpotbugs(module)
    const c = readCoverage(module)
    if (p === null || s === null || c === null) {
      missing.push(module)
      continue
    }
    pmd[module] = p.violations
    spotbugs[module] = s.bugs
    coverage[module] = { missed: c.missed, covered: c.covered }
    pmdTotal += p.violations
    pmdErrors += p.errors
    spotbugsTotal += s.bugs
    missed += c.missed
    covered += c.covered

    // 报告必须比源码和配置都新，否则是过期报告（或换了配置没重跑）
    const sourceMtime = newestMtime(path.join(backendDir, module, 'src', 'main', 'java'), '.java')
    const newestReport = Math.max(p.mtime, s.mtime, c.mtime)
    const oldestReport = Math.min(p.mtime, s.mtime, c.mtime)
    const required = Math.max(sourceMtime, configMtime)
    if (oldestReport < required) {
      stale.push(module)
    }
    void newestReport
  }

  const linePct = missed + covered === 0 ? 0 : (covered / (missed + covered)) * 100
  return { pmd, spotbugs, coverage, pmdTotal, pmdErrors, spotbugsTotal, missed, covered, linePct, missing, stale }
}

/** 扫描主代码里的空 catch（含 catch (Exception e) { } 与 catch (Exception e) {}） */
/** 扫描「日志只打异常消息」的写法：log.error("..." + e.getMessage()) 或 log.error(e.getMessage()) */
/**
 * 统计宽泛捕获 `catch (Exception|Throwable)` 的数量。
 *
 * 宽捕获本身不是错——外部调用边界（支付/微信/短信/物流）必须兜底；
 * 但它容易被顺手用到业务逻辑里，把可恢复错误一起吞掉。
 * 因此只做「预算」：存量 384 处冻结，新增必须显式改基线并说明理由。
 */
function countBroadCatches() {
  const roots = ['backend/framework/src/main/java', 'backend/manager-api/src/main/java', 'backend/buyer-api/src/main/java', 'backend/im-api/src/main/java']
  let total = 0
  const walk = (dir) => {
    for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
      const full = path.join(dir, entry.name)
      if (entry.isDirectory()) {
        if (entry.name !== 'target') walk(full)
      } else if (entry.name.endsWith('.java')) {
        const text = fs.readFileSync(full, 'utf8')
        total += (text.match(/catch\s*\(\s*(?:Exception|Throwable)\s+\w+\s*\)/g) || []).length
      }
    }
  }
  for (const root of roots) {
    const dir = path.join(repoRoot, root)
    if (fs.existsSync(dir)) walk(dir)
  }
  return total
}

function findMessageOnlyLogs() {
  const roots = ['backend/framework/src/main/java', 'backend/manager-api/src/main/java', 'backend/buyer-api/src/main/java', 'backend/im-api/src/main/java']
  const hits = []
  const patterns = [
    /log\.(?:error|warn)\(\s*\w+\.getMessage\(\)\s*\)/g,
    /log\.(?:error|warn)\(\s*"[^"]*"\s*\+\s*\w+\.getMessage\(\)\s*\)/g,
  ]
  const walk = (dir) => {
    for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
      const full = path.join(dir, entry.name)
      if (entry.isDirectory()) {
        if (entry.name !== 'target') walk(full)
      } else if (entry.name.endsWith('.java')) {
        const text = fs.readFileSync(full, 'utf8')
        for (const pattern of patterns) {
          let match
          while ((match = pattern.exec(text)) !== null) {
            const line = text.slice(0, match.index).split('\n').length
            hits.push(`${path.relative(repoRoot, full)}:${line}`)
          }
        }
      }
    }
  }
  for (const root of roots) {
    const dir = path.join(repoRoot, root)
    if (fs.existsSync(dir)) walk(dir)
  }
  return hits
}

function findEmptyCatches() {
  const roots = ['backend/framework/src/main/java', 'backend/manager-api/src/main/java', 'backend/buyer-api/src/main/java', 'backend/im-api/src/main/java']
  const hits = []
  const walk = (dir) => {
    for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
      const full = path.join(dir, entry.name)
      if (entry.isDirectory()) {
        if (entry.name !== 'target') walk(full)
      } else if (entry.name.endsWith('.java')) {
        const text = fs.readFileSync(full, 'utf8')
        const pattern = /catch\s*\(\s*(?:Exception|Throwable)\s+\w+\s*\)\s*\{\s*\}/g
        let match
        while ((match = pattern.exec(text)) !== null) {
          const line = text.slice(0, match.index).split('\n').length
          hits.push(`${path.relative(repoRoot, full)}:${line}`)
        }
      }
    }
  }
  for (const root of roots) {
    const dir = path.join(repoRoot, root)
    if (fs.existsSync(dir)) walk(dir)
  }
  return hits
}

function main() {
  const update = process.argv.includes('--update')
  const current = collect()

  if (current.missing.length > 0) {
    console.error(`✗ 缺少报告：${current.missing.join(', ')}`)
    console.error('  先在 backend/ 下执行：./mvnw -B -Pquality test')
    process.exit(1)
  }

  if (current.stale.length > 0) {
    console.error(`✗ 报告已过期或与当前配置不一致：${current.stale.join(', ')}`)
    console.error('  报告比源码/配置旧（或改过排除文件没重跑），先在 backend/ 下执行：')
    console.error('    ./mvnw -B -Pquality test')
    process.exit(1)
  }

  if (current.pmdErrors > 0) {
    console.error(`✗ PMD 有 ${current.pmdErrors} 处处理错误（报告里有 <error>），结果不完整`)
    console.error('  看 backend/*/target/pmd.xml 里的 <error>，修掉或在 pmd 配置里显式排除')
    process.exit(1)
  }

  // 空 catch（catch (Exception e) { }）是「静默吞异常」：出了问题日志里什么都没有。
  // 有意忽略的写法必须留注释说明原因，这样 grep 得到的是「为什么忽略」而不是「没人管」。
  // 日志里只打 e.getMessage() 会丢掉堆栈：线上只能看到"某某失败"而不知道在哪一行、被谁调用。
  // 允许的写法：log.error("...", e)（把异常作为最后一个参数）。
  const messageOnlyLogs = findMessageOnlyLogs()
  if (messageOnlyLogs.length > 0) {
    console.error(`✗ 发现 ${messageOnlyLogs.length} 处日志只打异常消息（丢堆栈）：`)
    for (const hit of messageOnlyLogs.slice(0, 10)) console.error(`  · ${hit}`)
    console.error('  改成 log.error("…", e)，把异常对象作为最后一个参数传入')
    process.exit(1)
  }

  const emptyCatches = findEmptyCatches()
  if (emptyCatches.length > 0) {
    console.error(`✗ 发现 ${emptyCatches.length} 处空 catch（静默吞异常）：`)
    for (const hit of emptyCatches.slice(0, 10)) console.error(`  · ${hit}`)
    console.error("  有意忽略请写成：catch (Exception e) { // 有意忽略：<原因> }")
    process.exit(1)
  }

  const summary = {
    pmd: current.pmdTotal,
    spotbugs: current.spotbugsTotal,
    coverage: Number(current.linePct.toFixed(2)),
    modules: current.coverage,
    broadCatches: countBroadCatches(),
  }

  if (update || !fs.existsSync(baselineFile)) {
    const previous = fs.existsSync(baselineFile)
      ? JSON.parse(fs.readFileSync(baselineFile, 'utf8'))
      : null
    fs.mkdirSync(path.dirname(baselineFile), { recursive: true })
    fs.writeFileSync(baselineFile, `${JSON.stringify(summary, null, 2)}\n`, 'utf8')
    console.log(`✓ 已更新质量基线：${path.relative(repoRoot, baselineFile)}`)
    if (previous) {
      // 打印变化，避免 --update 变成「悄悄把数字调大」的通道
      console.log(
        `  PMD ${previous.pmd} → ${summary.pmd}，` +
          `SpotBugs ${previous.spotbugs} → ${summary.spotbugs}，` +
          `行覆盖率 ${previous.coverage}% → ${summary.coverage}%`,
      )
    } else {
      console.log(
        `  PMD ${summary.pmd} 条，SpotBugs ${summary.spotbugs} 条，行覆盖率 ${summary.coverage}%`,
      )
    }
    return
  }

  const baseline = JSON.parse(fs.readFileSync(baselineFile, 'utf8'))
  const problems = []

  if (summary.pmd > baseline.pmd) {
    problems.push(`PMD 违规增加：${baseline.pmd} → ${summary.pmd}`)
  }
  if (summary.spotbugs > baseline.spotbugs) {
    problems.push(`SpotBugs 违规增加：${baseline.spotbugs} → ${summary.spotbugs}`)
  }
  // 覆盖率只允许小幅波动（合并代码会摊薄覆盖率），明显下降视为回退
  if (typeof baseline.broadCatches === 'number' && summary.broadCatches > baseline.broadCatches) {
    problems.push(`宽泛 catch(Exception/Throwable) 增加：${baseline.broadCatches} → ${summary.broadCatches}`)
  }
  if (summary.coverage + COVERAGE_TOLERANCE < baseline.coverage) {
    problems.push(
      `行覆盖率下降：${baseline.coverage}% → ${summary.coverage}%（允许波动 ${COVERAGE_TOLERANCE}pp）`,
    )
  }

  console.log(
    `  当前 PMD ${summary.pmd}（基线 ${baseline.pmd}），` +
      `SpotBugs ${summary.spotbugs}（基线 ${baseline.spotbugs}），` +
      `行覆盖率 ${summary.coverage}%（基线 ${baseline.coverage}%），` + `宽捕获 ${summary.broadCatches}（基线 ${baseline.broadCatches ?? summary.broadCatches}）`,
  )

  if (problems.length > 0) {
    console.error('✗ Java 质量预算未通过：')
    for (const problem of problems) console.error(`  · ${problem}`)
    console.error('  修掉问题；如果是合理的存量变化，用 --update 重新冻结基线（需在 PR 里说明）')
    process.exit(1)
  }

  console.log('✓ Java 质量预算通过（只拦增量）')
}

main()
