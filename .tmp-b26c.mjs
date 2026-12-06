import fs from 'node:fs'

// 1) GoodsConvertMapper 补 toBrandVO
const g = 'backend/framework/src/main/java/cn/lili/modules/goods/convert/GoodsConvertMapper.java'
let gt = fs.readFileSync(g, 'utf8')
if (!gt.includes('toBrandVO')) {
  gt = gt.replace('    Brand toBrand(BrandVO vo);',
`    Brand toBrand(BrandVO vo);

    /**
     * 品牌实体 → 视图。
     *
     * @param brand 品牌实体
     * @return 品牌视图
     */
    BrandVO toBrandVO(Brand brand);`)
  fs.writeFileSync(g, gt, 'utf8')
  console.log('  ✓ toBrandVO')
}

// 2) SeckillManagerController：直接用 mapper 转换（替换 this::toApplyVO 与私有方法）
const m = 'backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/SeckillManagerController.java'
let mt = fs.readFileSync(m, 'utf8')
mt = mt.replace('return ResultUtil.data(seckillApply.convert(this::toApplyVO));',
  'return ResultUtil.data(\n                  seckillApply.convert(PromotionConvertMapper.INSTANCE::toSeckillApplyVO));')
mt = mt.replace(`
    private SeckillApplyVO toApplyVO(cn.lili.modules.promotion.entity.dos.SeckillApply apply) {
        SeckillApplyVO vo = new SeckillApplyVO();
        cn.lili.modules.promotion.convert.PromotionConvertMapper.INSTANCE.copySeckillApply(apply, vo);
        return vo;
    }
`, '')
if (!mt.includes('import cn.lili.modules.promotion.convert.PromotionConvertMapper;')) {
  mt = mt.replace(/^import /m, 'import cn.lili.modules.promotion.convert.PromotionConvertMapper;\nimport ')
}
fs.writeFileSync(m, mt, 'utf8')
console.log('  ✓ SeckillManagerController 用 mapper')
