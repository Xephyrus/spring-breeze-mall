import fs from 'node:fs'

function patch(file, rules, imports) {
  let t = fs.readFileSync(file, 'utf8')
  let miss = []
  for (const [from, to] of rules) {
    if (!t.includes(from)) { miss.push(from.slice(0, 50)); continue }
    t = t.split(from).join(to)
  }
  for (const imp of imports) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop() + (miss.length ? '（未匹配：' + miss.join(' | ') + '）' : ''))
}

const PM = 'cn.lili.modules.promotion.convert.PromotionConvertMapper'
const PGD = 'cn.lili.modules.promotion.entity.dto.PromotionGoodsDTO'
const MM = 'cn.lili.modules.member.convert.MemberConvertMapper'
const MEVO = 'cn.lili.modules.member.entity.vo.MemberEvaluationVO'
const AM = 'cn.lili.modules.order.aftersale.convert.AfterSaleConvertMapper'
const ASVO = 'cn.lili.modules.order.aftersale.entity.vo.AfterSaleVO'

// 会员评价
patch('backend/buyer-api/src/main/java/cn/lili/controller/member/MemberEvaluationBuyerController.java', [
  ['public ResultMessage<IPage<MemberEvaluation>> queryMineEvaluation(EvaluationQueryParams evaluationQueryParams) {', 'public ResultMessage<IPage<MemberEvaluationVO>> queryMineEvaluation(\n              EvaluationQueryParams evaluationQueryParams) {'],
  ['return ResultUtil.data(memberEvaluationService.managerQuery(evaluationQueryParams));',
   'return ResultUtil.data(memberEvaluationService\n                  .managerQuery(evaluationQueryParams)\n                  .convert(MemberConvertMapper.INSTANCE::toMemberEvaluationVO));'],
  ['public ResultMessage<IPage<MemberEvaluation>> queryGoodsEvaluation(', 'public ResultMessage<IPage<MemberEvaluationVO>> queryGoodsEvaluation('],
], [MM, MEVO])

// 售后导出
for (const f of [
  'backend/manager-api/src/main/java/cn/lili/controller/manager/order/AfterSaleManagerController.java',
  'backend/manager-api/src/main/java/cn/lili/controller/seller/order/AfterSaleStoreController.java',
]) {
  patch(f, [
    ['public ResultMessage<List<AfterSale>> exportAfterSaleOrder(AfterSaleSearchParams searchParams) {', 'public ResultMessage<List<AfterSaleVO>> exportAfterSaleOrder(AfterSaleSearchParams searchParams) {'],
    ['return ResultUtil.data(afterSaleService.exportAfterSaleOrder(searchParams));',
     'return ResultUtil.data(afterSaleService\n                  .exportAfterSaleOrder(searchParams)\n                  .stream()\n                  .map(AfterSaleConvertMapper.INSTANCE::toVO)\n                  .collect(java.util.stream.Collectors.toList()));'],
  ], [AM, ASVO])
}

// 促销商品
patch('backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/PromotionManagerController.java', [
  ['public ResultMessage<Map<String, List<PromotionGoods>>> getCurrentPromotion() {', 'public ResultMessage<Map<String, List<PromotionGoodsDTO>>> getCurrentPromotion() {'],
  ['Map<String, List<PromotionGoods>> currentPromotion = promotionService.getCurrentPromotion();',
   'Map<String, List<PromotionGoodsDTO>> currentPromotion = promotionService.getCurrentPromotion()\n                  .entrySet()\n                  .stream()\n                  .collect(java.util.stream.Collectors.toMap(\n                          Map.Entry::getKey,\n                          e -> e.getValue().stream()\n                                  .map(PromotionConvertMapper.INSTANCE::toPromotionGoodsDTO)\n                                  .collect(java.util.stream.Collectors.toList())));'],
  ['public ResultMessage<IPage<PromotionGoods>> getPromotionGoods(', 'public ResultMessage<IPage<PromotionGoodsDTO>> getPromotionGoods('],
  ['return ResultUtil.data(promotionGoods);',
   'return ResultUtil.data(promotionGoods.convert(PromotionConvertMapper.INSTANCE::toPromotionGoodsDTO));'],
], [PM, PGD])

// 拼团商品
for (const f of [
  'backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/GroupBuyManagerController.java',
  'backend/manager-api/src/main/java/cn/lili/controller/seller/promotion/GroupBuyStoreController.java',
]) {
  patch(f, [
    ['public ResultMessage<IPage<PromotionGoods>> getGroupBuyGoodsByPage(@PathVariable String groupBuyId, PageVO pageVo) {', 'public ResultMessage<IPage<PromotionGoodsDTO>> getGroupBuyGoodsByPage(\n              @PathVariable String groupBuyId, PageVO pageVo) {'],
    ['return ResultUtil.data(promotionGoodsService.pageFindAll(searchParams, pageVo));',
     'return ResultUtil.data(\n                  promotionGoodsService\n                          .pageFindAll(searchParams, pageVo)\n                          .convert(PromotionConvertMapper.INSTANCE::toPromotionGoodsDTO));'],
    ['return ResultUtil.data(page);',
     'return ResultUtil.data(page.convert(PromotionConvertMapper.INSTANCE::toPromotionGoodsDTO));'],
  ], [PM, PGD])
}

// 拼团分类（买家端）
patch('backend/buyer-api/src/main/java/cn/lili/controller/promotion/GroupBuyBuyerController.java', [
  ['public ResultMessage<IPage<PromotionGoods>> getGroupBuyCategory(', 'public ResultMessage<IPage<PromotionGoodsDTO>> getGroupBuyCategory('],
  ['return ResultUtil.data(promotionGoodsService.pageFindAll(searchParams, pageVo));',
   'return ResultUtil.data(\n                  promotionGoodsService\n                          .pageFindAll(searchParams, pageVo)\n                          .convert(PromotionConvertMapper.INSTANCE::toPromotionGoodsDTO));'],
], [PM, PGD])
