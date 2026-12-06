import fs from 'node:fs'
const names = ['AppointmentGoodsExtVO','StoreDepartmentVO','StoreMenuVO','StoreUserMenuVO','DepartmentVO','MenuVO','RoleVO','UserMenuVO','ProcurementOrderVO','StockOutboundVO','FreightTemplateChildDTO','FreightTemplateVO','StoreManagementCategoryVO','RegionVO']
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
console.log('  ✓ callSuper 修正 ' + n)
