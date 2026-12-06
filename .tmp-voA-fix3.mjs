import fs from 'node:fs'

// CategoryManagerController：返回 VO
const c = 'backend/manager-api/src/main/java/cn/lili/controller/manager/goods/CategoryManagerController.java'
let ct = fs.readFileSync(c, 'utf8')
ct = ct.replace('public ResultMessage<Category> updateCategory(@Valid CategoryVO category) {', 'public ResultMessage<CategoryVO> updateCategory(@Valid CategoryVO category) {')
fs.writeFileSync(c, ct, 'utf8')
console.log('  ✓ CategoryManagerController')

// ParameterManagerController：出入参都用 DTO/VO
const p = 'backend/manager-api/src/main/java/cn/lili/controller/manager/goods/ParameterManagerController.java'
let pt = fs.readFileSync(p, 'utf8')
pt = pt.replace('public ResultMessage<IPage<Parameters>> page(GoodsParamsSearchDTO goodsParamsSearchDTO) {',
  'public ResultMessage<IPage<GoodsParamsVO>> page(GoodsParamsSearchDTO goodsParamsSearchDTO) {')
pt = pt.replace('return ResultUtil.data(parametersService.parametersPage(goodsParamsSearchDTO));',
  'return ResultUtil.data(parametersService\n                .parametersPage(goodsParamsSearchDTO)\n                .convert(GoodsConvertMapper.INSTANCE::toGoodsParamsVO));')
pt = pt.replace('public ResultMessage<Parameters> save(@Valid GoodsParamsDTO parameters) {', 'public ResultMessage<GoodsParamsDTO> save(@Valid GoodsParamsDTO parameters) {')
pt = pt.replace('public ResultMessage<Parameters> update(@Valid GoodsParamsDTO parameters) {', 'public ResultMessage<GoodsParamsDTO> update(@Valid GoodsParamsDTO parameters) {')
for (const imp of ['cn.lili.modules.goods.convert.GoodsConvertMapper', 'cn.lili.modules.goods.entity.vos.GoodsParamsVO']) {
  if (!pt.includes('import ' + imp + ';')) pt = pt.replace(/^import /m, 'import ' + imp + ';\nimport ')
}
fs.writeFileSync(p, pt, 'utf8')
console.log('  ✓ ParameterManagerController')

// GoodsConvertMapper 增加 Parameters → GoodsParamsVO
const gm = 'backend/framework/src/main/java/cn/lili/modules/goods/convert/GoodsConvertMapper.java'
let g = fs.readFileSync(gm, 'utf8')
if (!g.includes('toGoodsParamsVO')) {
  const add = `
    /**
     * 参数实体 → 商品参数视图。
     *
     * @param parameters 参数实体
     * @return 参数视图
     */
    GoodsParamsVO toGoodsParamsVO(Parameters parameters);
`
  const lines = g.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  g = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  if (!g.includes('import cn.lili.modules.goods.entity.vos.GoodsParamsVO;')) {
    g = g.replace(/^import /m, 'import cn.lili.modules.goods.entity.vos.GoodsParamsVO;\nimport ')
  }
  fs.writeFileSync(gm, g, 'utf8')
  console.log('  ✓ GoodsConvertMapper.toGoodsParamsVO')
}
