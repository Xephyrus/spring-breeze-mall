import fs from 'node:fs'
for (const f of [
  'backend/framework/src/main/java/cn/lili/modules/permission/entity/vo/DepartmentVO.java',
  'backend/framework/src/main/java/cn/lili/modules/permission/entity/vo/MenuVO.java',
  'backend/framework/src/main/java/cn/lili/modules/permission/entity/vo/UserMenuVO.java',
]) {
  const t = fs.readFileSync(f, 'utf8')
  const m = t.match(/public\s+(?:abstract\s+)?class\s+(\w+)\s+extends\s+([\w.]+)/)
  console.log(f.split('/').pop(), '=>', m ? m[1] + ' extends ' + m[2] : 'NO MATCH')
}
