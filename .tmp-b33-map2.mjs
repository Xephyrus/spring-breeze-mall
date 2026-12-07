import fs from 'node:fs'
const m = 'backend/framework/src/main/java/cn/lili/modules/permission/convert/PermissionConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
if (!t.includes('StoreDepartmentRole')) {
  const lines = t.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  t = [...lines.slice(0, last),
    '    /**',
    '     * 店铺部门角色关联 → 视图。',
    '     *',
    '     * @param role 店铺部门角色',
    '     * @return 视图',
    '     */',
    '    DepartmentRoleVO toStoreDepartmentRoleVO(cn.lili.modules.member.entity.dos.StoreDepartmentRole role);',
    ...lines.slice(last)].join('\r\n')
  fs.writeFileSync(m, t, 'utf8')
  console.log('  ✓ toStoreDepartmentRoleVO')
}
