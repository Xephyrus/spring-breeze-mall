import fs from 'node:fs'
const files = [
  'BrandVO','GoodsParamsVO','GoodsSkuDTO','CategoryVO','CommodityVO','GoodsParamsDTO','GoodsSkuVO','StudioVO','LiveRoomDetailVO','LiveRoomVO','NoticeMessageDetailDTO','CustomWordsVO','ArticleCategoryVO',
]
const roots = ['backend/framework/src/main/java', 'backend/manager-api/src/main/java', 'backend/buyer-api/src/main/java', 'backend/im-api/src/main/java']
const all = []
const walk = (d) => { for (const e of fs.readdirSync(d, { withFileTypes: true })) { const f = d + '/' + e.name; if (e.isDirectory()) walk(f); else if (e.name.endsWith('.java')) all.push(f) } }
roots.forEach(walk)
for (const name of files) {
  const f = all.find((p) => p.endsWith('/' + name + '.java'))
  if (!f) continue
  let t = fs.readFileSync(f, 'utf8')
  t = t.replace('@EqualsAndHashCode(callSuper = true)', '@EqualsAndHashCode(callSuper = false)')
  fs.writeFileSync(f, t, 'utf8')
}
console.log('  ✓ callSuper 已修正')
