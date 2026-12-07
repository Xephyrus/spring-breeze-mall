import fs from 'node:fs'

function patch(file, rules, imports) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = []
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss.push(from.slice(0, 45)); continue }
    t = t.split(from).join(to)
  }
  for (const imp of imports) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss.length ? '（未匹配：' + miss.join(' | ') + '）' : ''))
}

const SE = 'cn.lili.modules.search.convert.SearchConvertMapper'
const GIVO = 'cn.lili.modules.search.entity.vo.GoodsIndexVO'

patch('backend/buyer-api/src/main/java/cn/lili/controller/goods/GoodsBuyerController.java', [
  ['public ResultMessage<Page<GoodsIndex>> searchGoods(GoodsSearchDTO goodsSearchParams, PageVO pageVO) {', 'public ResultMessage<Page<GoodsIndexVO>> searchGoods(GoodsSearchDTO goodsSearchParams, PageVO pageVO) {'],
  ['return ResultUtil.data(goodsSearchService.searchGoodsByPage(goodsSearchParams, pageVO));',
   'return ResultUtil.data(goodsSearchService\n                  .searchGoodsByPage(goodsSearchParams, pageVO)\n                  .convert(SearchConvertMapper.INSTANCE::toGoodsIndexVO));'],
], [SE, GIVO])

for (const f of [
  'backend/buyer-api/src/main/java/cn/lili/controller/member/FootprintController.java',
  'backend/manager-api/src/main/java/cn/lili/controller/seller/member/FootprintStoreController.java',
]) {
  patch(f, [
    ['public ResultMessage<IPage<GoodsIndex>> getByPage(FootPrintQueryParams params) {', 'public ResultMessage<IPage<GoodsIndexVO>> getByPage(FootPrintQueryParams params) {'],
    ['public ResultMessage<IPage<GoodsIndex>> getMemberHistory(FootPrintQueryParams params) {', 'public ResultMessage<IPage<GoodsIndexVO>> getMemberHistory(FootPrintQueryParams params) {'],
    ['return ResultUtil.data(footprintService.footPrintPage(params));',
     'return ResultUtil.data(footprintService\n                  .footPrintPage(params)\n                  .convert(SearchConvertMapper.INSTANCE::toGoodsIndexVO));'],
  ], [SE, GIVO])
}
