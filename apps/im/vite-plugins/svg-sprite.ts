/**
 * 极简 SVG 雪碧图插件（替代 `vite-plugin-svg-icons`）。
 *
 * ## 为什么要自己写
 *
 * `vite-plugin-svg-icons@2.0.1`（最新版）依赖 `svg-baker@1.7.0`，而 svg-baker 又拖进：
 * `postcss@5.2.18`、`braces@2.3.2`、`micromatch@3.1.0`、`decode-uri-component@0.2.2`
 * —— 这四个包合计 10 条 CVE 公告，且上游都没有可用的新版（svg-baker 已停更）。
 * 我们的用法很简单（6 个 svg，按文件名生成 `#icon-xxx` 符号），没必要为一个雪碧图
 * 背一条 2017 年的构建链。
 *
 * ## 行为
 *
 * - 构建/dev 时扫描 `iconDirs` 下的 `.svg`，提取 `viewBox` 与内部内容；
 * - 通过 `transformIndexHtml` 把 `<svg><symbol id="icon-<文件名>">…</symbol></svg>`
 *   注入到 index.html（dev 与 build 都生效，组件里的 `<use xlink:href="#icon-xxx">` 直接可用）；
 * - 图标名取文件名，与原来的 `symbolId: 'icon-[name]'` 保持一致。
 *
 * 与旧插件的差异：不再生成 `virtual:svg-icons-register` 模块，
 * 因此 `main.ts` 里那行 import 需要一并删除（雪碧图已由 index.html 注入）。
 */
import fs from 'node:fs'
import path from 'node:path'
import type { Plugin } from 'vite'

export interface SvgSpriteOptions {
  /** svg 所在目录（绝对路径） */
  iconDirs: string[]
  /** 生成 symbol id 的模板，默认 `icon-[name]` */
  symbolId?: string
}

/** 读取目录下所有 svg（递归，保持稳定排序，避免构建产物抖动） */
function collectSvgFiles(dirs: string[]): string[] {
  const files: string[] = []
  const walk = (dir: string) => {
    if (!fs.existsSync(dir)) return
    const entries = fs.readdirSync(dir, { withFileTypes: true }).sort((a, b) => a.name.localeCompare(b.name))
    for (const entry of entries) {
      const full = path.join(dir, entry.name)
      if (entry.isDirectory()) walk(full)
      else if (entry.name.endsWith('.svg')) files.push(full)
    }
  }
  for (const dir of dirs) walk(dir)
  return files
}

/** 把一个 svg 文件转成 <symbol> 片段；解析失败的文件跳过并告警 */
function toSymbol(file: string, symbolId: string): string | null {
  const raw = fs.readFileSync(file, 'utf8')
  const name = path.basename(file, '.svg')

  const viewBox = raw.match(/viewBox\s*=\s*["']([^"']+)["']/i)?.[1]
  const inner = raw.match(/<svg[^>]*>([\s\S]*)<\/svg>/i)?.[1]
  if (!inner) {
    console.warn(`[svg-sprite] 跳过无法解析的 svg: ${file}`)
    return null
  }

  // 去掉外部引用与脚本，避免把 svg 里的 <script>/on* 带进页面
  const safeInner = inner
    .replace(/<script[\s\S]*?<\/script>/gi, '')
    .replace(/\son\w+\s*=\s*"[^"]*"/gi, '')
    .replace(/\son\w+\s*=\s*'[^']*'/gi, '')
    .trim()

  const id = symbolId.replace('[name]', name)
  const viewBoxAttr = viewBox ? ` viewBox="${viewBox}"` : ''
  return `<symbol id="${id}"${viewBoxAttr}>${safeInner}</symbol>`
}

export default function svgSprite(options: SvgSpriteOptions): Plugin {
  const { iconDirs, symbolId = 'icon-[name]' } = options

  const buildSprite = () => {
    const symbols = collectSvgFiles(iconDirs)
      .map((file) => toSymbol(file, symbolId))
      .filter((s): s is string => Boolean(s))
    return `<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" style="position:absolute;width:0;height:0;overflow:hidden" aria-hidden="true">${symbols.join('')}</svg>`
  }

  return {
    name: 'svg-sprite',
    // dev 与 build 都走 transformIndexHtml；这里按需重新扫描，改动 svg 后刷新即可生效
    transformIndexHtml() {
      // Vite 只认 head / body / head-prepend / body-prepend；
      // 误写 body-start 会落到 head，从而刷屏 “[div] can not be used inside the <head>”。
      return [
        {
          tag: 'div',
          attrs: { id: '__svg_sprite__', style: 'display:none' },
          children: buildSprite(),
          injectTo: 'body-prepend',
        },
      ]
    },
  }
}
