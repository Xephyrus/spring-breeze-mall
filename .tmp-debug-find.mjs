import fs from 'node:fs'
import path from 'node:path'
const roots = ['backend/framework/src/main/java', 'backend/manager-api/src/main/java', 'backend/buyer-api/src/main/java', 'backend/im-api/src/main/java']
const files = []
const walk = (d) => { for (const e of fs.readdirSync(d, { withFileTypes: true })) { const f = path.join(d, e.name); if (e.isDirectory()) { if (e.name !== 'target') walk(f) } else if (e.name.endsWith('.java')) files.push(f) } }
roots.forEach(walk)
for (const n of ['DepartmentVO.java', 'MenuVO.java', 'UserMenuVO.java']) {
  const matches = files.filter((f) => f.endsWith(n))
  console.log(n, '->', matches.length, 'matches')
  matches.forEach((m) => console.log('   ', m))
}
