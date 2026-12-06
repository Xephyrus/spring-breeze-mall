import fs from 'node:fs'
const p = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/SeckillApplyServiceImpl.java'
const lines = fs.readFileSync(p, 'utf8').split(/\r?\n/)
let changed = 0
for (let i = 0; i < lines.length; i++) {
  if (lines[i].includes('seckillApplyList.stream().map(SeckillApply::getSkuId)')) {
    lines[i] = lines[i].replace('SeckillApply::getSkuId', 'SeckillApplyVO::getSkuId')
    changed++
  }
  if (lines[i].trim() === 'for (SeckillApplyVO seckillApply : seckillApplyList) {') {
    const indent = lines[i].match(/^\s*/)[0]
    lines[i] = `${indent}for (SeckillApplyVO seckillApplyVO : seckillApplyList) {\n${indent}    // 视图 → 实体（入参与持久化都用实体，避免实体外泄）\n${indent}    SeckillApply seckillApply =\n${indent}            PromotionConvertMapper.INSTANCE.toSeckillApply(seckillApplyVO);`
    changed++
  }
}
fs.writeFileSync(p, lines.join('\n'), 'utf8')
console.log('  ✓ 行级修正 ' + changed)
