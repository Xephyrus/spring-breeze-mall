import fs from 'node:fs'
const m = 'backend/framework/src/main/java/cn/lili/modules/goods/convert/GoodsConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toCategoryVO(')) {
  const add = `
    /**
     * 商品分类实体 → 分类视图。
     *
     * @param category 分类实体
     * @return 分类视图
     */
    CategoryVO toCategoryVO(Category category);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ toCategoryVO')
}
