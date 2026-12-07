import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/seller/permission/StoreDepartmentRoleController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('PermissionConvertMapper.INSTANCE::toDepartmentRoleVO', 'PermissionConvertMapper.INSTANCE::toStoreDepartmentRoleVO')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 控制器用 Store 版本映射')
