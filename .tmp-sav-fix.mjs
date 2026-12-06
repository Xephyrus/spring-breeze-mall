import fs from 'node:fs'
const p = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/SeckillApplyServiceImpl.java'
let t = fs.readFileSync(p, 'utf8')

// 循环内先转实体
t = t.replace(`          for (SeckillApplyVO seckillApply : seckillApplyList) {
              // 获取参与活动的商品信息
              GoodsSku goodsSku = skuReads.getGoodsSkuByIdFromCache(seckillApply.getSkuId());`,
`          for (SeckillApplyVO seckillApplyVO : seckillApplyList) {
              // 视图 → 实体（出参/持久化都用实体，避免实体外泄）
              SeckillApply seckillApply = PromotionConvertMapper.INSTANCE.toSeckillApply(seckillApplyVO);
              // 获取参与活动的商品信息
              GoodsSku goodsSku = skuReads.getGoodsSkuByIdFromCache(seckillApply.getSkuId());`)

// checkSeckillGoodsSku 参数类型改实体
t = t.replace('private void checkSeckillGoodsSku(Seckill seckill, SeckillApplyVO seckillApply, GoodsSku goodsSku, Date startTime)',
  'private void checkSeckillGoodsSku(Seckill seckill, SeckillApply seckillApply, GoodsSku goodsSku, Date startTime)')

if (!t.includes('import cn.lili.modules.promotion.convert.PromotionConvertMapper;')) {
  t = t.replace(/^import /m, 'import cn.lili.modules.promotion.convert.PromotionConvertMapper;\nimport ')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ SeckillApplyServiceImpl')
