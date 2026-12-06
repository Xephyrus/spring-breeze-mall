import fs from 'node:fs'

// 1) BrandManagerController
const b = 'backend/manager-api/src/main/java/cn/lili/controller/manager/goods/BrandManagerController.java'
let bt = fs.readFileSync(b, 'utf8')
bt = bt.replace('public ResultMessage<Brand> get(@NotNull @PathVariable String id) {', 'public ResultMessage<BrandVO> get(@NotNull @PathVariable String id) {')
bt = bt.replace('return ResultUtil.data(brandService.getById(id));', 'return ResultUtil.data(GoodsConvertMapper.INSTANCE.toBrandVO(brandService.getById(id)));')
bt = bt.replace('public ResultMessage<IPage<Brand>> getByPage(BrandPageDTO page) {', 'public ResultMessage<IPage<BrandVO>> getByPage(BrandPageDTO page) {')
bt = bt.replace('return ResultUtil.data(brandService.getBrandsByPage(page));',
  'return ResultUtil.data(brandService.getBrandsByPage(page).convert(GoodsConvertMapper.INSTANCE::toBrandVO));')
if (!bt.includes('import cn.lili.modules.goods.convert.GoodsConvertMapper;')) bt = bt.replace(/^import /m, 'import cn.lili.modules.goods.convert.GoodsConvertMapper;\nimport ')
fs.writeFileSync(b, bt, 'utf8')
console.log('  ✓ BrandManagerController')

// 2) SeckillManagerController.getSeckillApply
const m = 'backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/SeckillManagerController.java'
let mt = fs.readFileSync(m, 'utf8')
mt = mt.replace('public ResultMessage<IPage<SeckillApply>> getSeckillApply(SeckillSearchParams param, PageVO pageVo) {',
  'public ResultMessage<IPage<SeckillApplyVO>> getSeckillApply(SeckillSearchParams param, PageVO pageVo) {')
mt = mt.replace('IPage<SeckillApply> seckillApply = seckillApplyService.getSeckillApplyPage(param, pageVo);\n          return ResultUtil.data(seckillApply);',
  'IPage<SeckillApply> seckillApply = seckillApplyService.getSeckillApplyPage(param, pageVo);\n          return ResultUtil.data(seckillApply.convert(this::toApplyVO));')
if (!mt.includes('import cn.lili.modules.promotion.entity.vos.SeckillApplyVO;')) mt = mt.replace(/^import /m, 'import cn.lili.modules.promotion.entity.vos.SeckillApplyVO;\nimport ')
// 增加私有转换（避免新增 mapper 方法）
mt = mt.replace(/\}\s*$/, `
    private SeckillApplyVO toApplyVO(cn.lili.modules.promotion.entity.dos.SeckillApply apply) {
        SeckillApplyVO vo = new SeckillApplyVO();
        cn.lili.modules.promotion.convert.PromotionConvertMapper.INSTANCE.copySeckillApply(apply, vo);
        return vo;
    }
}
`)
fs.writeFileSync(m, mt, 'utf8')
console.log('  ✓ SeckillManagerController（待补 copySeckillApply）')
