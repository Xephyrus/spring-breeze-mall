/**
 * 比较两份 OpenAPI 快照，区分「破坏性变更」与「新增」。
 *
 * 用法：
 *   node scripts/check-openapi-diff.mjs --base <旧快照目录> [--head docs/openapi] [--allow-breaking]
 *
 * 判定口径（站在调用方视角）：
 *   破坏性：删了接口 / 删了参数 / 新增必填参数 / 请求体从可选变必填 /
 *           响应里少字段 / 响应字段类型变了
 *   新增：加接口 / 加可选参数 / 响应里多字段 / 新 schema（不阻断）
 *
 * 只看「响应可达」的 schema：请求 schema 少字段不算破坏（Jackson 默认忽略未知属性），
 * 响应 schema 少字段一定算（前端拿不到数据）。
 */

import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const args = process.argv.slice(2);

function argValue(name) {
  const index = args.findIndex((arg) => arg === `--${name}` || arg.startsWith(`--${name}=`));
  if (index < 0) return null;
  const raw = args[index];
  if (raw.includes("=")) return raw.split("=").slice(1).join("=");
  return args[index + 1] ?? null;
}

const baseDir = argValue("base");
const headDir = argValue("head") ?? path.join(repoRoot, "docs", "openapi");
const allowBreaking = args.includes("--allow-breaking");

const METHODS = ["get", "post", "put", "delete", "patch", "head", "options", "trace"];

if (!baseDir) {
  console.error("  ✗ 需要 --base <旧快照目录>");
  process.exit(2);
}

function readSpecs(dir) {
  const specs = new Map();
  if (!fs.existsSync(dir)) return specs;
  for (const file of fs.readdirSync(dir)) {
    if (!file.endsWith(".json")) continue;
    const full = path.join(dir, file);
    try {
      specs.set(file, JSON.parse(fs.readFileSync(full, "utf8")));
    } catch (error) {
      console.error(`  ✗ ${file} 不是合法 JSON：${error.message}`);
      process.exit(2);
    }
  }
  return specs;
}

/** 收集某个响应 schema 引用到的组件 schema 名（递归） */
function collectRefs(node, spec, out) {
  if (!node || typeof node !== "object") return;
  if (Array.isArray(node)) {
    for (const item of node) collectRefs(item, spec, out);
    return;
  }
  const ref = node.$ref;
  if (typeof ref === "string" && ref.startsWith("#/components/schemas/")) {
    const name = ref.slice("#/components/schemas/".length);
    if (out.has(name)) return;
    out.add(name);
    const schema = spec.components?.schemas?.[name];
    if (schema) collectRefs(schema, spec, out);
  }
  for (const value of Object.values(node)) collectRefs(value, spec, out);
}

function responseSchemaNames(spec) {
  const names = new Set();
  for (const item of Object.values(spec.paths ?? {})) {
    for (const method of METHODS) {
      const operation = item?.[method];
      if (!operation) continue;
      for (const response of Object.values(operation.responses ?? {})) {
        collectRefs(response?.content, spec, names);
      }
    }
  }
  return names;
}

function schemaType(schema) {
  if (!schema) return "unknown";
  if (schema.type) {
    if (schema.type === "array") return `array<${schemaType(schema.items)}>`;
    return schema.type;
  }
  if (schema.$ref) return schema.$ref;
  if (schema.allOf) return "allOf";
  if (schema.oneOf) return "oneOf";
  if (schema.anyOf) return "anyOf";
  return "object";
}

function operationMap(spec) {
  const map = new Map();
  for (const [route, item] of Object.entries(spec.paths ?? {})) {
    for (const method of METHODS) {
      const operation = item?.[method];
      if (!operation) continue;
      map.set(`${method.toUpperCase()} ${route}`, operation);
    }
  }
  return map;
}

function parametersOf(operation) {
  const map = new Map();
  for (const parameter of operation.parameters ?? []) {
    if (!parameter || !parameter.name) continue;
    map.set(`${parameter.in}:${parameter.name}`, parameter);
  }
  return map;
}

function main() {
  const base = readSpecs(baseDir);
  const head = readSpecs(headDir);

  const breaking = [];
  const additive = [];

  for (const file of new Set([...base.keys(), ...head.keys()])) {
    if (!base.has(file)) {
      additive.push(
        `${file}：新增文档（${Object.keys(head.get(file).paths ?? {}).length} 个路径）`,
      );
      continue;
    }
    if (!head.has(file)) {
      breaking.push(`${file}：整份文档被删除`);
      continue;
    }

    const oldSpec = base.get(file);
    const newSpec = head.get(file);
    const oldOps = operationMap(oldSpec);
    const newOps = operationMap(newSpec);

    for (const key of oldOps.keys()) {
      if (!newOps.has(key)) breaking.push(`${file}｜${key}：接口被删除`);
    }
    for (const key of newOps.keys()) {
      if (!oldOps.has(key)) additive.push(`${file}｜${key}：新增接口`);
    }

    for (const [key, oldOp] of oldOps) {
      const newOp = newOps.get(key);
      if (!newOp) continue;

      const oldParams = parametersOf(oldOp);
      const newParams = parametersOf(newOp);

      for (const [paramKey, oldParam] of oldParams) {
        const newParam = newParams.get(paramKey);
        if (!newParam) {
          breaking.push(`${file}｜${key}：参数被删除 ${paramKey}`);
          continue;
        }
        if (oldParam.required !== true && newParam.required === true) {
          breaking.push(`${file}｜${key}：参数从可选变必填 ${paramKey}`);
        }
      }
      for (const [paramKey, newParam] of newParams) {
        if (oldParams.has(paramKey)) continue;
        if (newParam.required === true) {
          breaking.push(`${file}｜${key}：新增必填参数 ${paramKey}`);
        } else {
          additive.push(`${file}｜${key}：新增可选参数 ${paramKey}`);
        }
      }

      const oldRequired = oldOp.requestBody?.required === true;
      const newRequired = newOp.requestBody?.required === true;
      if (!oldRequired && newRequired) {
        breaking.push(`${file}｜${key}：请求体从可选变必填`);
      }
    }

    // 响应可达 schema：少字段 / 类型变化 = 破坏；多字段 = 新增
    const reachable = responseSchemaNames(newSpec);
    for (const name of reachable) {
      const oldSchema = oldSpec.components?.schemas?.[name];
      const newSchema = newSpec.components?.schemas?.[name];
      if (!oldSchema || !newSchema) continue;

      const oldProps = oldSchema.properties ?? {};
      const newProps = newSchema.properties ?? {};

      for (const prop of Object.keys(oldProps)) {
        if (!(prop in newProps)) {
          breaking.push(`${file}｜schema ${name}：响应字段被删除 ${prop}`);
          continue;
        }
        const oldType = schemaType(oldProps[prop]);
        const newType = schemaType(newProps[prop]);
        if (oldType !== newType) {
          breaking.push(`${file}｜schema ${name}.${prop}：类型变化 ${oldType} → ${newType}`);
        }
      }
      for (const prop of Object.keys(newProps)) {
        if (!(prop in oldProps)) additive.push(`${file}｜schema ${name}：新增响应字段 ${prop}`);
      }
    }
  }

  for (const line of additive) console.log(`  + ${line}`);
  for (const line of breaking) console.log(`  ! ${line}`);

  if (breaking.length === 0) {
    console.log(
      `\n  ✓ OpenAPI 无破坏性变更（新增 ${additive.length} 项，对比 ${baseDir} → ${headDir}）`,
    );
    return 0;
  }

  console.log(`\n  ✗ 检测到 ${breaking.length} 项破坏性变更（新增 ${additive.length} 项）`);
  if (allowBreaking) {
    console.log("  · 已指定 --allow-breaking，视为通过（请在提交说明里写清兼容策略）");
    return 0;
  }
  console.log("  · 如果确实需要破坏兼容，改用 --allow-breaking 并在 PR 说明迁移方案");
  return 1;
}

process.exit(main());
