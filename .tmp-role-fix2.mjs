import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/manager/permission/RoleManagerController.java'
let t = fs.readFileSync(p, 'utf8')
for (const imp of ['cn.lili.modules.permission.convert.PermissionConvertMapper', 'cn.lili.modules.permission.entity.vo.RoleVO', 'com.baomidou.mybatisplus.core.metadata.IPage']) {
  if (!t.includes('import ' + imp + ';')) t = t.replace('import cn.lili.modules.permission.entity.dos.Role;', 'import cn.lili.modules.permission.entity.dos.Role;\nimport ' + imp + ';')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ imports')
