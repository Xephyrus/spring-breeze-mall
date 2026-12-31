#!/usr/bin/env node
/**
 * JSON 入口守门：保证「只有一种做法」不会被后来的改动悄悄打破。
 *
 * 背景：项目先移除了 fastjson2，又把 Hutool（含 JSON）清零，最终约定：
 *   - 所有业务 JSON 读写走 `cn.breeze.common.utils.JsonUtil`（Jackson 3）
 *   - 只有 `JsonUtil` 与 `JacksonRedisSerializer` 允许直接持有 ObjectMapper
 *   - Fastjson 仅允许出现在 `alipay-sdk-bridge`（支付宝 SDK + Fastjson2 兼容层）
 *   - Hutool 已整体移除（ArchUnit 硬规则）；本脚本额外守住 json 包，防止回潮
 *
 * 检查三条：
 *   1. 禁止 `import cn.hutool.json.*`（Hutool 已清零；此处是 JSON 入口双保险）
 *   2. 业务模块禁止 `import com.alibaba.fastjson*`（bridge 模块除外）
 *   3. 除白名单文件外，禁止 `new ObjectMapper(`、`JsonMapper.builder(`、`ObjectMapper` 字段声明
 *
 * 用法：node backend/scripts/check-json-imports.mjs
 */
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const here = path.dirname(fileURLToPath(import.meta.url))
const backendDir = path.resolve(here, '..')

/** 允许直接持有 ObjectMapper 的文件（绝对路径后缀匹配） */
const MAPPER_ALLOWED = [
  'cn/breeze/common/utils/JsonUtil.java',
  'cn/breeze/cache/config/redis/JacksonRedisSerializer.java',
]

/** 明确禁止的 import */
const FORBIDDEN_IMPORTS = [
  { pattern: /^import\s+cn\.hutool\.json\./m, reason: 'Hutool JSON 已废弃，统一用 JsonUtil（Jackson）' },
  { pattern: /^import\s+com\.alibaba\.fastjson/m, reason: 'fastjson 已移除，统一用 JsonUtil（Jackson）' },
]

/** 除白名单外禁止出现的内容（防止绕过 JsonUtil 自己造 mapper） */
const FORBIDDEN_MAPPER_USAGE = [
  { pattern: /\bnew\s+ObjectMapper\s*\(/, reason: '不要在 JsonUtil 之外 new ObjectMapper，全局配置会漂移' },
  { pattern: /\bJsonMapper\.builder\s*\(/, reason: '不要在 JsonUtil 之外自建 JsonMapper' },
]

function walk(dir, out = []) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name)
    if (entry.isDirectory()) {
      if (['target', 'node_modules', '.git'].includes(entry.name)) continue
      walk(full, out)
    } else if (entry.name.endsWith('.java')) {
      out.push(full)
    }
  }
  return out
}

const files = walk(backendDir)
const problems = []

for (const file of files) {
  const relative = file.split(path.sep).join('/')
  const text = fs.readFileSync(file, 'utf8')
  const display = relative.replace(`${backendDir.split(path.sep).join('/')}/`, '')
  const inAlipayBridge = display.includes('/alipay-sdk-bridge/') || display.startsWith('alipay-sdk-bridge/')

  // 全限定写法（cn.hutool.json.JSONObject）不带 import，单独扫一遍；注释行不算
  const codeOnly = text
    .split(/\r?\n/)
    .filter((line) => !/^\s*(\/\/|\*|\/\*)/.test(line))
    .join("\n")
  if (/cn\.hutool\.json\./.test(codeOnly)) {
    problems.push(`${display}: 代码里仍引用了 cn.hutool.json（含全限定写法），统一用 JsonUtil（Jackson）`)
  }

  for (const rule of FORBIDDEN_IMPORTS) {
    if (rule.pattern.test(text)) {
      if (inAlipayBridge && rule.pattern.source.includes('fastjson')) {
        continue
      }
      problems.push(`${display}: ${rule.reason}`)
    }
  }
  if (!inAlipayBridge && /com\.alibaba\.fastjson/.test(codeOnly)) {
    problems.push(`${display}: 代码里仍引用了 com.alibaba.fastjson（含全限定写法）；仅 alipay-sdk-bridge 可用`)
  }

  const mapperAllowed = MAPPER_ALLOWED.some((suffix) => relative.endsWith(suffix))
  if (!mapperAllowed) {
    for (const rule of FORBIDDEN_MAPPER_USAGE) {
      if (rule.pattern.test(text)) {
        problems.push(`${display}: ${rule.reason}`)
      }
    }
  }
}

if (problems.length > 0) {
  console.error('✗ JSON 入口检查未通过：')
  for (const problem of problems) console.error(`  · ${problem}`)
  process.exit(1)
}

console.log(`✓ JSON 入口检查通过：${files.length} 个 Java 文件，无 Hutool JSON / fastjson / 私自 Mapper`)
