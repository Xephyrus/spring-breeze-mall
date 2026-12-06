import fs from 'node:fs'
// 简化 SeckillManagerController：直接用 mapper 的 toSeckillApplyVO（补一个返回型方法）
const m = 'backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
if (!t.includes('toSeckillApplyVO')) {
  t = t.replace('    SeckillApply toSeckillApply(SeckillApplyVO vo);',
`    SeckillApply toSeckillApply(SeckillApplyVO vo);

    /**
     * 秒杀申请实体 → 视图。
     *
     * @param apply 申请实体
     * @return 申请视图
     */
    SeckillApplyVO toSeckillApplyVO(SeckillApply apply);

    /**
     * 秒杀申请覆盖复制（保留 id）。
     *
     * @param apply  申请实体
     * @param target 目标视图
     */
    void copySeckillApply(SeckillApply apply, @org.mapstruct.MappingTarget SeckillApplyVO target);`)
  fs.writeFileSync(m, t, 'utf8')
  console.log('  ✓ mapper 补 toSeckillApplyVO/copySeckillApply')
}
