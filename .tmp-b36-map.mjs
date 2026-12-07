import fs from 'node:fs'

function addMethods(file, marker, methods, imports) {
  let t = fs.readFileSync(file, 'utf8')
  if (t.includes(marker)) { console.log('  · 已存在 ' + file.split('/').pop()); return }
  const lines = t.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  t = [...lines.slice(0, last), ...methods.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const imp of imports) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop())
}

addMethods('backend/framework/src/main/java/cn/lili/modules/permission/convert/PermissionConvertMapper.java', 'toRoleMenuVO', `
    /**
     * 角色菜单关联 → 视图。
     *
     * @param rm 关联
     * @return 视图
     */
    RoleMenuVO toRoleMenuVO(RoleMenu rm);

    /**
     * 用户角色关联 → 视图。
     *
     * @param ur 关联
     * @return 视图
     */
    UserRoleVO toUserRoleVO(UserRole ur);
`, ['cn.lili.modules.permission.entity.dos.RoleMenu', 'cn.lili.modules.permission.entity.dos.UserRole', 'cn.lili.modules.permission.entity.vo.RoleMenuVO', 'cn.lili.modules.permission.entity.vo.UserRoleVO'])

addMethods('backend/framework/src/main/java/cn/lili/modules/member/convert/MemberConvertMapper.java', 'toStoreMenuRoleVO', `
    /**
     * 店铺角色菜单关联 → 视图。
     *
     * @param smr 关联
     * @return 视图
     */
    StoreMenuRoleVO toStoreMenuRoleVO(StoreMenuRole smr);
`, ['cn.lili.modules.member.entity.vo.StoreMenuRoleVO'])
