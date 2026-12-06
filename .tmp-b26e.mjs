import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/seller/promotion/SeckillStoreController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('public ResultMessage<IPage<SeckillApply>> getSeckillApplyPage(SeckillSearchParams queryParam, PageVO pageVo) {',
  'public ResultMessage<IPage<SeckillApplyVO>> getSeckillApplyPage(\n              SeckillSearchParams queryParam, PageVO pageVo) {')
t = t.replace('        return ResultUtil.data(seckillPage);',
  '        return ResultUtil.data(\n                seckillPage.convert(PromotionConvertMapper.INSTANCE::toSeckillApplyVO));')
t = t.replace('public ResultMessage<SeckillApply> getSeckillApply(@PathVariable String seckillApplyId) {',
  'public ResultMessage<SeckillApplyVO> getSeckillApply(@PathVariable String seckillApplyId) {')
t = t.replace('        return ResultUtil.data(seckillApply);',
  '        return ResultUtil.data(PromotionConvertMapper.INSTANCE.toSeckillApplyVO(seckillApply));')
if (!t.includes('import cn.lili.modules.promotion.entity.vos.SeckillApplyVO;')) {
  t = t.replace(/^import /m, 'import cn.lili.modules.promotion.entity.vos.SeckillApplyVO;\nimport ')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ SeckillStoreController')
