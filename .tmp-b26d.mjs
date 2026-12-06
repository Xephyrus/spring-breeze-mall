import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/SeckillManagerController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(`        IPage<SeckillApply> seckillApply = seckillApplyService.getSeckillApplyPage(param, pageVo);
        return ResultUtil.data(seckillApply);`,
`        IPage<SeckillApply> seckillApply = seckillApplyService.getSeckillApplyPage(param, pageVo);
        return ResultUtil.data(
                seckillApply.convert(PromotionConvertMapper.INSTANCE::toSeckillApplyVO));`)
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 分页转换')
