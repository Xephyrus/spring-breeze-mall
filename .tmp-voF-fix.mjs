import fs from 'node:fs'
const m = 'backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toSeckill(')) {
  const add = `
    /**
     * 秒杀活动视图 → 实体。
     *
     * @param vo 秒杀视图
     * @return 秒杀实体
     */
    Seckill toSeckill(SeckillVO vo);

    /**
     * 秒杀活动实体 → 视图。
     *
     * @param entity 秒杀实体
     * @return 秒杀视图
     */
    SeckillVO toSeckillVO(Seckill entity);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  if (!mt.includes('import cn.lili.modules.promotion.entity.vos.SeckillVO;')) {
    mt = mt.replace(/^import /m, 'import cn.lili.modules.promotion.entity.vos.SeckillVO;\nimport ')
  }
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ mapper')
}

const c = 'backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/SeckillManagerController.java'
let ct = fs.readFileSync(c, 'utf8')
ct = ct.replace('public ResultMessage<Seckill> updateSeckill(@RequestBody SeckillVO seckillVO) {', 'public ResultMessage<SeckillVO> updateSeckill(@RequestBody SeckillVO seckillVO) {')
ct = ct.replace('seckillService.updatePromotions(seckillVO);', 'seckillService.updatePromotions(PromotionConvertMapper.INSTANCE.toSeckill(seckillVO));')
ct = ct.replace('public ResultMessage<Seckill> get(@PathVariable String id) {', 'public ResultMessage<SeckillVO> get(@PathVariable String id) {')
ct = ct.replace('Seckill seckill = seckillService.getById(id);\n          return ResultUtil.data(seckill);',
  'Seckill seckill = seckillService.getById(id);\n          return ResultUtil.data(PromotionConvertMapper.INSTANCE.toSeckillVO(seckill));')
if (!ct.includes('import cn.lili.modules.promotion.convert.PromotionConvertMapper;')) {
  ct = ct.replace(/^import /m, 'import cn.lili.modules.promotion.convert.PromotionConvertMapper;\nimport ')
}
fs.writeFileSync(c, ct, 'utf8')
console.log('  ✓ controller')
