#!/usr/bin/env node
/**
 * 数据库迁移守门：把「迁移文件怎么改」的约定从文档搬到 CI。
 *
 * 背景：Flyway 迁移一旦被某个环境执行过，文件就不能再改（校验和会失败），
 * 所以能提前拦住的错误必须在提交时拦住。这份脚本检查 6 条：
 *
 *   1. 文件名必须是 `V<整数>__<snake_case>.sql`，版本号唯一
 *   2. 禁止破坏性语句（DROP TABLE / DROP DATABASE / TRUNCATE）——
 *      V1 当年就是因为 dump 里的 DROP 会导致「有数据的库一跑就全没」而手工去掉的
 *   3. `SIGNAL ... SET MESSAGE_TEXT` 的字符串预算不能超过 128 字符
 *      （MySQL 上限；超了会报 Data too long for condition item 'MESSAGE_TEXT'，
 *       错误信息完全看不出真正原因，2026-12-05 实际踩过一次）
 *   4. V13 起：`ADD INDEX` / `ADD UNIQUE INDEX` / `ADD COLUMN` 必须自己查 information_schema，
 *      否则在已有索引/列的库上重放会报 Duplicate（迁移必须幂等）
 *   5. V13 起：新建的表必须带 `UNIQUE KEY`（业务唯一键是并发问题的根因防线）
 *   6. 迁移文件必须是非空 UTF-8，且以换行结尾
 *
 * 为什么 V13 起才算：V1–V12 是历史档案，已经执行过、不允许再改；规则只对新增迁移生效。
 *
 * 用法：node backend/scripts/check-db-migrations.mjs
 */
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const here = path.dirname(fileURLToPath(import.meta.url))
const backendDir = path.resolve(here, '..')
const migrationDir = path.join(backendDir, 'framework', 'src', 'main', 'resources', 'db', 'migration')

/** 从此版本号开始执行「幂等」「新表唯一键」规则（此前的迁移只做通用检查） */
const STRICT_FROM_VERSION = 13

/** MySQL SIGNAL MESSAGE_TEXT 的硬上限 */
const MESSAGE_TEXT_LIMIT = 128

/** 给变量部分预留的字符数（表名、索引名、数字等） */
const MESSAGE_VARIABLE_BUDGET = 40

const FILE_PATTERN = /^V(\d+)__([a-z0-9]+(?:_[a-z0-9]+)*)\.sql$/

/** 去掉 `--` 行注释与 /* *\/ 块注释，避免注释里的示例触发误报 */
function stripComments(sql) {
  return sql
    .replace(/\/\*[\s\S]*?\*\//g, ' ')
    .replace(/--[^\n\r]*/g, ' ')
}

/** 统计字符串字面量长度之和（MESSAGE_TEXT 的实际长度 ≈ 字面量之和 + 变量部分） */
function literalChars(text) {
  const matches = text.match(/'([^']|'')*'/g) || []
  return matches.reduce((sum, literal) => sum + literal.length - 2, 0)
}

function main() {
  if (!fs.existsSync(migrationDir)) {
    console.error(`✗ 迁移目录不存在：${migrationDir}`)
    process.exit(1)
  }

  const problems = []
  const files = fs
    .readdirSync(migrationDir)
    .filter((name) => name.endsWith('.sql'))
    .sort((a, b) => a.localeCompare(b))

  if (files.length === 0) {
    console.error('✗ 迁移目录里没有 .sql 文件')
    process.exit(1)
  }

  const versions = new Map()
  const createdTables = []

  for (const name of files) {
    const full = path.join(migrationDir, name)
    const raw = fs.readFileSync(full, 'utf8')
    const sql = stripComments(raw)

    // 1. 命名与版本
    const match = FILE_PATTERN.exec(name)
    if (!match) {
      problems.push(`${name}: 文件名不符合 V<整数>__<snake_case>.sql`)
      continue
    }
    const version = Number(match[1])
    if (versions.has(version)) {
      problems.push(`${name}: 版本号 ${version} 与 ${versions.get(version)} 重复`)
    } else {
      versions.set(version, name)
    }

    // 2. 破坏性语句
    const destructive = [
      { pattern: /(?:^|;)\s*DROP\s+TABLE\b/i, reason: '禁止 DROP TABLE（有数据的库会整表丢失）' },
      { pattern: /(?:^|;)\s*DROP\s+DATABASE\b/i, reason: '禁止 DROP DATABASE' },
      { pattern: /(?:^|;)\s*TRUNCATE\s+TABLE\b/i, reason: '禁止 TRUNCATE TABLE' },
    ]
    for (const rule of destructive) {
      if (rule.pattern.test(sql)) problems.push(`${name}: ${rule.reason}`)
    }

    // 3. SIGNAL MESSAGE_TEXT 长度
    const signalPattern = /SIGNAL\s+SQLSTATE\s+'[0-9A-Z]{5}'\s+SET\s+MESSAGE_TEXT\s*=\s*([^;]+);/gi
    let signal
    while ((signal = signalPattern.exec(sql)) !== null) {
      const expression = signal[1]
      const budget = literalChars(expression) + MESSAGE_VARIABLE_BUDGET
      if (budget > MESSAGE_TEXT_LIMIT) {
        problems.push(
          `${name}: SIGNAL MESSAGE_TEXT 静态字面量约 ${budget} 字符（上限 ${MESSAGE_TEXT_LIMIT}），` +
            `超长会报 Data too long for condition item 'MESSAGE_TEXT'`,
        )
      }
    }

    // 4/5. 只对新增迁移生效
    if (version >= STRICT_FROM_VERSION) {
      const altersSchema = /\bADD\s+(?:UNIQUE\s+)?(?:INDEX|COLUMN|KEY)\b/i.test(sql)
      if (altersSchema && !/information_schema/i.test(sql)) {
        problems.push(
          `${name}: 修改索引/列的迁移必须查 information_schema 做存在性判断（重复执行会 Duplicate）`,
        )
      }

      const createPattern = /CREATE\s+TABLE\s+(?:IF\s+NOT\s+EXISTS\s+)?`?([A-Za-z0-9_]+)`?\s*\(([\s\S]*?)\)\s*ENGINE/gi
      let create
      while ((create = createPattern.exec(sql)) !== null) {
        const [, table, body] = create
        createdTables.push(table)
        if (!/UNIQUE\s+(?:KEY|INDEX)\b/i.test(body)) {
          problems.push(`${name}: 新建表 ${table} 没有 UNIQUE KEY（业务唯一键是并发问题的根防线）`)
        }
      }
    }

    // 6. 文件本身
    if (raw.trim().length === 0) problems.push(`${name}: 文件为空`)
    if (!raw.endsWith('\n')) problems.push(`${name}: 文件末尾缺少换行`)
  }

  if (problems.length > 0) {
    console.error('✗ 数据库迁移检查未通过：')
    for (const problem of problems) console.error(`  · ${problem}`)
    process.exit(1)
  }

  const latest = Math.max(...versions.keys())
  console.log(
    `✓ 数据库迁移检查通过：${files.length} 个迁移，最新版本 V${latest}` +
      (createdTables.length > 0 ? `（严格检查范围内新建表 ${createdTables.length} 张）` : ''),
  )
}

main()
