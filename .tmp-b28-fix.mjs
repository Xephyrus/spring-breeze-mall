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
  console.log('  ✓ ' + (file.split('/').pop()) + (miss.length ? '（未匹配：' + miss.join(' | ') + '）' : ''))
}

const PM = 'cn.lili.modules.promotion.convert.PromotionConvertMapper'

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/BargainActivityGoodsManagerController.java', [
  ['public ResultMessage<IPage<BargainActivityGoods>> getBargainActivityPage(', 'public ResultMessage<IPage<BargainActivityGoodsDTO>> getBargainActivityPage('],
  ['return ResultUtil.data(bargainActivityGoodsService.pageFindAll(bargainParams, page));',
   'return ResultUtil.data(bargainActivityGoodsService\n                  .pageFindAll(bargainParams, page)\n                  .convert(PromotionConvertMapper.INSTANCE::toBargainActivityGoodsDTO));'],
], [PM, 'cn.lili.modules.promotion.entity.dto.BargainActivityGoodsDTO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/CouponActivityManagerController.java', [
  ['public ResultMessage<IPage<CouponActivity>> getCouponActivityPage(PageVO page, CouponActivity couponActivity) {', 'public ResultMessage<IPage<CouponActivityVO>> getCouponActivityPage(PageVO page, CouponActivity couponActivity) {'],
  ['return ResultUtil.data(couponActivityService.getByPage(page, couponActivity));',
   'return ResultUtil.data(couponActivityService\n                  .getByPage(page, couponActivity)\n                  .convert(PromotionConvertMapper.INSTANCE::toCouponActivityVO));'],
], [PM, 'cn.lili.modules.promotion.entity.vos.CouponActivityVO'])

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/FullDiscountManagerController.java', [
  ['public ResultMessage<IPage<FullDiscount>> getCouponList(FullDiscountSearchParams searchParams, PageVO page) {', 'public ResultMessage<IPage<FullDiscountVO>> getCouponList(\n              FullDiscountSearchParams searchParams, PageVO page) {'],
  ['return ResultUtil.data(fullDiscountService.pageFindAll(searchParams, page));',
   'return ResultUtil.data(fullDiscountService\n                  .pageFindAll(searchParams, page)\n                  .convert(FullDiscountVO::new));'],
], ['cn.lili.modules.order.cart.entity.vo.FullDiscountVO'])

for (const f of [
  'backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/GroupBuyManagerController.java',
  'backend/manager-api/src/main/java/cn/lili/controller/seller/promotion/GroupBuyStoreController.java',
]) {
  patch(f, [
    ['public ResultMessage<IPage<GroupBuy>> getGroupBuyByPage(GroupBuySearchParams queryParam, PageVO pageVo) {', 'public ResultMessage<IPage<GroupBuyVO>> getGroupBuyByPage(GroupBuySearchParams queryParam, PageVO pageVo) {'],
    ['return ResultUtil.data(groupBuyIPage);', 'return ResultUtil.data(groupBuyIPage.convert(PromotionConvertMapper.INSTANCE::toGroupBuyVO));'],
    ['return ResultUtil.data(groupBuyService.pageFindAll(queryParam, pageVo));',
     'return ResultUtil.data(\n                  groupBuyService\n                          .pageFindAll(queryParam, pageVo)\n                          .convert(PromotionConvertMapper.INSTANCE::toGroupBuyVO));'],
  ], [PM, 'cn.lili.modules.promotion.entity.vos.GroupBuyVO'])
}

patch('backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/SeckillManagerController.java', [
  ['public ResultMessage<IPage<Seckill>> getAll(SeckillSearchParams param, PageVO pageVo) {', 'public ResultMessage<IPage<SeckillVO>> getAll(SeckillSearchParams param, PageVO pageVo) {'],
  ['return ResultUtil.data(seckillService.pageFindAll(param, pageVo));',
   'return ResultUtil.data(\n                  seckillService\n                          .pageFindAll(param, pageVo)\n                          .convert(PromotionConvertMapper.INSTANCE::toSeckillVO));'],
], [PM, 'cn.lili.modules.promotion.entity.vos.SeckillVO'])

patch('backend/buyer-api/src/main/java/cn/lili/controller/promotion/BargainGoodsActivityBuyerController.java', [
  ['public ResultMessage<IPage<BargainActivity>> getPointsGoodsPage(', 'public ResultMessage<IPage<BargainActivityVO>> getPointsGoodsPage('],
  ['return ResultUtil.data(bargainActivity);',
   'return ResultUtil.data(bargainActivity.convert(PromotionConvertMapper.INSTANCE::toBargainActivityVO));'],
], [PM, 'cn.lili.modules.promotion.entity.vos.bargain.BargainActivityVO'])
