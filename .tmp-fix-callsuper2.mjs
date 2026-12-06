import fs from 'node:fs'
const names = ['FullDiscountVO','OrderComplaintCommunicationVO','BargainActivityDTO','BargainActivityGoodsDTO','CouponActivityDTO','PromotionGoodsDTO','CouponActivityItemVO','CouponActivityVO','CouponVO','GiftCardCashActivityVO','GiftCardCashCreateBatchVO','GiftCardCashIssueBatchVO','GroupBuyVO','PointsGoodsCategoryVO','PointsGoodsVO','SeckillApplyVO','SeckillVO','BargainActivityVO']
const roots = ['backend/framework/src/main/java', 'backend/manager-api/src/main/java', 'backend/buyer-api/src/main/java', 'backend/im-api/src/main/java']
const all = []
const walk = (d) => { for (const e of fs.readdirSync(d, { withFileTypes: true })) { const f = d + '/' + e.name; if (e.isDirectory()) walk(f); else if (e.name.endsWith('.java')) all.push(f) } }
roots.forEach(walk)
let n = 0
for (const name of names) {
  const f = all.find((p) => p.endsWith('/' + name + '.java'))
  if (!f) continue
  let t = fs.readFileSync(f, 'utf8')
  const before = t
  t = t.replace('@EqualsAndHashCode(callSuper = true)', '@EqualsAndHashCode(callSuper = false)')
  if (t !== before) { fs.writeFileSync(f, t, 'utf8'); n++ }
}
console.log('  ✓ 修正 ' + n + ' 个 callSuper')
