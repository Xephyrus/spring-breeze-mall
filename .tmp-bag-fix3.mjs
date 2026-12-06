import fs from 'node:fs'
const p = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/BargainActivityGoodsServiceImpl.java'
const lines = fs.readFileSync(p, 'utf8').split(/\r?\n/)
let hit = 0
for (let i = 0; i < lines.length; i++) {
  if (lines[i].trim() === 'bargainActivityGoodsList.add(bargainActivityGoodsDTO);') {
    const indent = lines[i].match(/^\s*/)[0]
    lines[i] = `${indent}bargainActivityGoodsList.add(\n${indent}        PromotionConvertMapper.INSTANCE.toBargainActivityGoods(bargainActivityGoodsDTO));`
    hit++
  }
}
fs.writeFileSync(p, lines.join('\n'), 'utf8')
console.log('  ✓ 行级修正 ' + hit)
