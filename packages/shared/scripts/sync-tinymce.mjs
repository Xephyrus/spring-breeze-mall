/**
 * 把共享的 TinyMCE 静态资源同步到各应用的 public 目录。
 *
 * 背景：manager 和 seller 各存了一份 TinyMCE（6.9 MB / 7.0 MB，142 / 154 个文件），
 * 重叠部分逐字节相同 —— 仓库里白放了两份 7 MB 的第三方产物。
 * 现在只保留 `packages/shared/static/tinymce` 一份（取两份的并集：seller 多 4 个插件），
 * 由本脚本在 dev / build 前复制到 `<app>/public/tinymce`，两个目录都进 .gitignore。
 *
 * 用法：
 *   node packages/shared/scripts/sync-tinymce.mjs manager
 *   node packages/shared/scripts/sync-tinymce.mjs seller
 *
 * 幂等：已经在位且文件数一致就跳过；版本变化（文件数不同）时整目录重建。
 */
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const here = path.dirname(fileURLToPath(import.meta.url))
const repoRoot = path.resolve(here, '../../..')
const source = path.join(repoRoot, 'packages/shared/static/tinymce')
const app = process.argv[2]

if (!app) {
  console.error('用法: node packages/shared/scripts/sync-tinymce.mjs <app>  例如 manager / seller')
  process.exit(1)
}

const target = path.join(repoRoot, 'apps', app, 'public/tinymce')

function countFiles(dir) {
  let n = 0
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    if (e.isDirectory()) n += countFiles(path.join(dir, e.name))
    else n++
  }
  return n
}

if (!fs.existsSync(source)) {
  console.error(`找不到共享资源目录: ${source}`)
  process.exit(1)
}

const sourceCount = countFiles(source)
if (fs.existsSync(target) && countFiles(target) === sourceCount) {
  console.log(`tinymce 已是最新（${sourceCount} 个文件）→ apps/${app}/public/tinymce`)
  process.exit(0)
}

// 重建目标目录，避免旧版本残留文件
fs.rmSync(target, { recursive: true, force: true })
fs.mkdirSync(path.dirname(target), { recursive: true })
fs.cpSync(source, target, { recursive: true })
console.log(`已同步 tinymce（${sourceCount} 个文件）→ apps/${app}/public/tinymce`)
