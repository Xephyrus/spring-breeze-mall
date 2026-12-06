import fs from 'node:fs'
// 店铺商品分类：4 个方法
const m = 'backend/framework/src/main/java/cn/lili/modules/goods/convert/GoodsConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toStoreGoodsLabelVO(')) {
  const add = `
    /**
     * 店铺商品分类实体 → 视图。
     *
     * @param label 店铺商品分类
     * @return 分类视图
     */
    StoreGoodsLabelVO toStoreGoodsLabelVO(StoreGoodsLabel label);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const imp of ['cn.lili.modules.goods.entity.dos.StoreGoodsLabel', 'cn.lili.modules.goods.entity.vos.StoreGoodsLabelVO']) {
    if (!mt.includes('import ' + imp + ';')) mt = mt.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ mapper')
}

const p = 'backend/manager-api/src/main/java/cn/lili/controller/seller/goods/GoodsLabelStoreController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('public ResultMessage<StoreGoodsLabel> getStoreGoodsLabel(@PathVariable String id) {', 'public ResultMessage<StoreGoodsLabelVO> getStoreGoodsLabel(@PathVariable String id) {')
t = t.replace(/return ResultUtil\.data\(\s*OperationalJudgment\.judgment\(storeGoodsLabelService\.getById\(id\), o -> null, o -> o\.getStoreId\(\)\)\);/,
  'return ResultUtil.data(GoodsConvertMapper.INSTANCE.toStoreGoodsLabelVO(\n                  OperationalJudgment.judgment(storeGoodsLabelService.getById(id), o -> null, o -> o.getStoreId())));')
t = t.replace('public ResultMessage<StoreGoodsLabel> add(@Validated StoreGoodsLabel storeGoodsLabel) {', 'public ResultMessage<StoreGoodsLabelVO> add(@Validated StoreGoodsLabel storeGoodsLabel) {')
t = t.replace('return ResultUtil.data(storeGoodsLabelService.addStoreGoodsLabel(storeGoodsLabel));',
  'return ResultUtil.data(GoodsConvertMapper.INSTANCE.toStoreGoodsLabelVO(\n                  storeGoodsLabelService.addStoreGoodsLabel(storeGoodsLabel)));')
t = t.replace('public ResultMessage<StoreGoodsLabel> edit(@Validated StoreGoodsLabel storeGoodsLabel) {', 'public ResultMessage<StoreGoodsLabelVO> edit(@Validated StoreGoodsLabel storeGoodsLabel) {')
t = t.replace('return ResultUtil.data(storeGoodsLabelService.editStoreGoodsLabel(storeGoodsLabel));',
  'return ResultUtil.data(GoodsConvertMapper.INSTANCE.toStoreGoodsLabelVO(\n                  storeGoodsLabelService.editStoreGoodsLabel(storeGoodsLabel)));')
t = t.replace('public ResultMessage<StoreGoodsLabel> delete(@PathVariable String id) {', 'public ResultMessage<Object> delete(@PathVariable String id) {')
if (!t.includes('import cn.lili.modules.goods.convert.GoodsConvertMapper;')) t = t.replace('import cn.lili.modules.goods.entity.dos.StoreGoodsLabel;', 'import cn.lili.modules.goods.convert.GoodsConvertMapper;\nimport cn.lili.modules.goods.entity.dos.StoreGoodsLabel;')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ GoodsLabelStoreController')
