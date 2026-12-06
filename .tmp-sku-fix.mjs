import fs from 'node:fs'

// mapper: toGoodsSkuVO
const m = 'backend/framework/src/main/java/cn/lili/modules/goods/convert/GoodsConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toGoodsSkuVO(')) {
  const add = `
    /**
     * 商品 SKU 实体 → SKU 视图。
     *
     * @param goodsSku SKU 实体
     * @return SKU 视图
     */
    GoodsSkuVO toGoodsSkuVO(GoodsSku goodsSku);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ mapper')
}

function patch(file, rules) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = 0
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss++; continue }
    t = t.split(from).join(to)
  }
  if (!t.includes('import cn.lili.modules.goods.convert.GoodsConvertMapper;')) t = t.replace(/^import /m, 'import cn.lili.modules.goods.convert.GoodsConvertMapper;\nimport ')
  if (!t.includes('import cn.lili.modules.goods.entity.vos.GoodsSkuVO;')) t = t.replace(/^import /m, 'import cn.lili.modules.goods.entity.vos.GoodsSkuVO;\nimport ')
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss ? '（未匹配 ' + miss + '）' : ''))
}

patch('backend/buyer-api/src/main/java/cn/lili/controller/goods/GoodsBuyerController.java', [
  ['public ResultMessage<List<GoodsSku>> getSkuByPage(GoodsSearchParams goodsSearchParams) {', 'public ResultMessage<List<GoodsSkuVO>> getSkuByPage(GoodsSearchParams goodsSearchParams) {'],
  ['return ResultUtil.data(goodsSkuService.getGoodsSkuByList(goodsSearchParams));',
   'return ResultUtil.data(goodsSkuService.getGoodsSkuByList(goodsSearchParams).stream()\n                  .map(GoodsConvertMapper.INSTANCE::toGoodsSkuVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/goods/GoodsManagerController.java', [
  ['public ResultMessage<IPage<GoodsSku>> getSkuByPage(GoodsSearchParams goodsSearchParams) {', 'public ResultMessage<IPage<GoodsSkuVO>> getSkuByPage(GoodsSearchParams goodsSearchParams) {'],
  ['return ResultUtil.data(goodsSkuService.getGoodsSkuByPage(goodsSearchParams));',
   'return ResultUtil.data(goodsSkuService\n                  .getGoodsSkuByPage(goodsSearchParams)\n                  .convert(GoodsConvertMapper.INSTANCE::toGoodsSkuVO));'],
])

patch('backend/manager-api/src/main/java/cn/lili/controller/seller/goods/GoodsStoreController.java', [
  ['public ResultMessage<IPage<GoodsSku>> getSkuByPage(GoodsSearchParams goodsSearchParams) {', 'public ResultMessage<IPage<GoodsSkuVO>> getSkuByPage(GoodsSearchParams goodsSearchParams) {'],
  ['public ResultMessage<IPage<GoodsSku>> getWarningStockByPage(GoodsSearchParams goodsSearchParams) {', 'public ResultMessage<IPage<GoodsSkuVO>> getWarningStockByPage(GoodsSearchParams goodsSearchParams) {'],
  ['return ResultUtil.data(goodsSkuService.getGoodsSkuByPage(goodsSearchParams));',
   'return ResultUtil.data(goodsSkuService\n                  .getGoodsSkuByPage(goodsSearchParams)\n                  .convert(GoodsConvertMapper.INSTANCE::toGoodsSkuVO));'],
])
