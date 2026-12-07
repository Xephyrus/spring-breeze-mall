import fs from 'node:fs'
const m = 'backend/framework/src/main/java/cn/lili/modules/search/convert/SearchConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
if (!t.includes('toGoodsIndexVO')) {
  const lines = t.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  t = [...lines.slice(0, last),
    '    /**',
    '     * 商品索引 → 视图。',
    '     *',
    '     * @param index 索引文档',
    '     * @return 视图',
    '     */',
    '    GoodsIndexVO toGoodsIndexVO(GoodsIndex index);',
    ...lines.slice(last)].join('\r\n')
  for (const imp of ['cn.lili.modules.search.entity.dos.GoodsIndex', 'cn.lili.modules.search.entity.vo.GoodsIndexVO']) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(m, t, 'utf8')
  console.log('  ✓ mapper.toGoodsIndexVO')
}
