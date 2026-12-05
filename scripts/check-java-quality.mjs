#!/usr/bin/env node
/**
 * Java 质量预算门禁：读 PMD / SpotBugs / JaCoCo 报告，和基线比较。
 *
 * 为什么是「预算」而不是「fail on violation」
 *   存量的 PMD/SpotBugs 违规成千上万，一次性 fail 会让所有人无法提交。
 *   这里沿用前端 ts-nocheck 预算、迁移守门的老办法：记录基线，只拦增量；
 *   修掉存量后 `--update` 收窄基线，数字只允许往下走。
 *
 * 依赖：
 *   backend/.quality/baseline.json     基线（本脚本生成/更新）
 *   backend/*\/target/pmd.xml            PMD 报告
 *   backend/*\/target/spotbugsXml.xml    SpotBugs 报告
 *   backend/*\/target/site/jacoco/jacoco.xml  覆盖率报告
 *   产出方式：mvn -Pquality test（在 backend/ 下）
 *
 * 用法：
 *   node scripts/check-java-quality.mjs            校验（CI 用）
 *   node scripts/check-java-quality.mjs --update   重新生成基线（修完存量后）
 */
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')
const backendDir = path.join(repoRoot, 'backend')
const baselineFile = path.join(backendDir, '.quality', 'baseline.json')

/** 覆盖率允许的波动（百分点）：只允许持平或上升 */
const COVERAGE_TOLERANCE = 0.5

const MODULES = ['framework', 'manager-api', 'buyer-api', 'im-api']

function readIfExists(file) {
  return fs.existsSync(file) ? fs.readFileSync(file, 'utf8') : null
}

/** 统计某个 XML 报告里的匹配次数（轻量正则，避免为两个报告引入 XML 解析依赖） */
function countMatches(text, pattern) {
  return (text.match(pattern) ?? []).length
}

function readPmd(module) {
  const file = path.join(backendDir, module, 'target', 'pmd.xml')
  const text = readIfExists(file)
  if (text === null) return null
  return countMatches(text, /<violation\b/g)
}

function readSpotbugs(module) {
  const file = path.join(backendDir, module, 'target', 'spotbugsXml.xml')
  const text = readIfExists(file)
  if (text === null) return null
  return countMatches(text, /<BugInstance\b/g)
}

/** 汇总 JaCoCo 行覆盖率：按 missed/covered 行数加权，而不是简单平均各模块 */
function readCoverage(module) {
  const file = path.join(backendDir, module, 'target', 'site', 'jacoco', 'jacoco.xml')
  const text = readIfExists(file)
  if (text === null) return null
  // jacoco.xml 里 class/package/report 三层都有 LINE counter，只有**最后一个**是整份报告的汇总
  // （根级 counter 顺序：INSTRUCTION / BRANCH / LINE / COMPLEXITY / METHOD / CLASS，
  //   前面的 package 级 LINE 都在它之前）。取第一个会得到某个小类的局部数字。
  const matches = [...text.matchAll(/<counter type="LINE" missed="(\d+)" covered="(\d+)"\/>/g)]
  if (matches.length === 0) return { missed: 0, covered: 0 }
  const root = matches[matches.length - 1]
  return { missed: Number(root[1]), covered: Number(root[2]) }
}

function collect() {
  const pmd = {}
  const spotbugs = {}
  const coverage = {}
  let pmdTotal = 0
  let spotbugsTotal = 0
  let missed = 0
  let covered = 0
  const missing = []

  for (const module of MODULES) {
    const p = readPmd(module)
    const s = readSpotbugs(module)
    const c = readCoverage(module)
    if (p === null || s === null || c === null) missing.push(module)
    pmd[module] = p
    spotbugs[module] = s
    coverage[module] = c
    pmdTotal += p ?? 0
    spotbugsTotal += s ?? 0
    if (c) {
      missed += c.missed
      covered += c.covered
    }
  }

  const linePct = missed + covered === 0 ? 0 : (covered / (missed + covered)) * 100
  return { pmd, spotbugs, coverage, pmdTotal, spotbugsTotal, missed, covered, linePct, missing }
}

function main() {
  const update = process.argv.includes('--update')
  const current = collect()

  if (current.missing.length > 0) {
    console.error(`✗ 缺少报告：${current.missing.join(', ')}`)
    console.error('  先在 backend/ 下执行：./mvnw -B -Pquality test')
    process.exit(1)
  }

  const summary = {
    pmd: current.pmdTotal,
    spotbugs: current.spotbugsTotal,
    coverage: Number(current.linePct.toFixed(2)),
    modules: current.coverage,
  }

  if (update || !fs.existsSync(baselineFile)) {
    fs.mkdirSync(path.dirname(baselineFile), { recursive: true })
    fs.writeFileSync(baselineFile, `${JSON.stringify(summary, null, 2)}\n`, 'utf8')
    console.log(`✓ 已更新质量基线：${path.relative(repoRoot, baselineFile)}`)
    console.log(`  PMD ${summary.pmd} 条，SpotBugs ${summary.spotbugs} 条，行覆盖率 ${summary.coverage}%`)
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
  if (summary.coverage + COVERAGE_TOLERANCE < baseline.coverage) {
    problems.push(
      `行覆盖率下降：${baseline.coverage}% → ${summary.coverage}%（允许波动 ${COVERAGE_TOLERANCE}pp）`,
    )
  }

  console.log(
    `  当前 PMD ${summary.pmd}（基线 ${baseline.pmd}），` +
      `SpotBugs ${summary.spotbugs}（基线 ${baseline.spotbugs}），` +
      `行覆盖率 ${summary.coverage}%（基线 ${baseline.coverage}%）`,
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
