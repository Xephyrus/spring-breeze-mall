/**
 * 给 seller 的 api 层补显式泛型（对齐 manager 的 A 阶段做法）。
 *
 * 规则（保守，只标「形状确定」的）：
 * 1. 动作型 post / put / delete / *WithNoForm → `<null>`（后端只返回确认，调用方不读 result）
 * 2. uploadFileRequest → `<string>`（返回文件访问地址）
 * 3. 文件名以 `Blob` 结尾的导出函数 → `<Blob>`（responseType: blob）
 * 4. URL 含 `getByPage` 的分页查询 → `<PageRows>`
 *
 * 其余 getRequest 保持原样（manager 也只标到 66%，剩下的需要后端 VO 才能准确标）。
 * 已带泛型的一律跳过，脚本可重复执行。
 */
import fs from 'node:fs'
import path from 'node:path'

const API_DIR = 'apps/seller/src/api'

/** 动作型方法：返回体不被消费，统一 <null> */
const ACTION_METHODS = ['postRequest', 'putRequest', 'deleteRequest', 'postRequestWithNoForm', 'putRequestWithNoForm']

let stats = { action: 0, upload: 0, blob: 0, page: 0, skipped: 0 }
const files = fs.readdirSync(API_DIR).filter((f) => f.endsWith('.ts'))

for (const file of files) {
  const full = path.join(API_DIR, file)
  let text = fs.readFileSync(full, 'utf8').replace(/\r\n/g, '\n')
  const before = text

  // 1) 动作型
  for (const m of ACTION_METHODS) {
    // 只替换「没有泛型」的调用：method( 后紧跟 ( 而不是 <
    const re = new RegExp(`\\b${m}\\(`, 'g')
    text = text.replace(re, (whole) => {
      stats.action++
      return `${m}<null>(`
    })
  }

  // 2) 上传
  text = text.replace(/\buploadFileRequest\(/g, () => {
    stats.upload++
    return 'uploadFileRequest<string>('
  })

  // 3) 导出（函数名以 Blob 结尾，内部 getRequest 带 'blob'）
  text = text.replace(/(\breturn\s+getRequest)(\((?:[^()]|\n)*?,\s*["']blob["']\s*\))/g, (whole, head, tail) => {
    stats.blob++
    return `${head}<Blob>${tail}`
  })

  // 4) 分页
  text = text.replace(/\bgetRequest\((`[^`]*getByPage[^`]*`|"[^"]*getByPage[^"]*")/g, (whole, url) => {
    stats.page++
    return `getRequest<PageRows>(${url}`
  })

  if (text !== before) {
    fs.writeFileSync(full, text, 'utf8')
  }
}

console.log(
  `动作型 ${stats.action}、上传 ${stats.upload}、blob ${stats.blob}、分页 ${stats.page}`,
)
