import fs from 'node:fs'
// 1) 服务签名改为接收 CategoryVO（内部转实体）
const svc = 'backend/framework/src/main/java/cn/lili/modules/goods/service/CategoryService.java'
let s = fs.readFileSync(svc, 'utf8')
s = s.replace('void updateCategory(Category category);', 'void updateCategory(CategoryVO category);')
if (!s.includes('import cn.lili.modules.goods.entity.vos.CategoryVO;')) {
  s = s.replace(/^import /m, 'import cn.lili.modules.goods.entity.vos.CategoryVO;\nimport ')
}
fs.writeFileSync(svc, s, 'utf8')
console.log('  ✓ CategoryService')

const impl = 'backend/framework/src/main/java/cn/lili/modules/goods/serviceimpl/CategoryServiceImpl.java'
let t = fs.readFileSync(impl, 'utf8')
t = t.replace('public void updateCategory(Category category) {', 'public void updateCategory(CategoryVO category) {')
// 方法体里把 category 当实体用的地方转实体
t = t.replace(/(public void updateCategory\(CategoryVO category\) \{[\s\S]{0,400}?)this\.updateById\(category\);/, '$1this.updateById(GoodsConvertMapper.INSTANCE.toCategory(category));')
fs.writeFileSync(impl, t, 'utf8')
console.log('  ✓ CategoryServiceImpl')

// 2) mapper: CategoryVO -> Category
const gm = 'backend/framework/src/main/java/cn/lili/modules/goods/convert/GoodsConvertMapper.java'
let g = fs.readFileSync(gm, 'utf8')
if (!g.includes('toCategory(')) {
  const add = `
    /**
     * 分类视图 → 分类实体（更新场景）。
     *
     * @param vo 分类视图
     * @return 分类实体
     */
    Category toCategory(CategoryVO vo);
`
  const lines = g.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  g = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  fs.writeFileSync(gm, g, 'utf8')
  console.log('  ✓ GoodsConvertMapper.toCategory')
}
