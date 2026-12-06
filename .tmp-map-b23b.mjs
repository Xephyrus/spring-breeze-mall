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

addMethods('backend/framework/src/main/java/cn/lili/modules/permission/convert/PermissionConvertMapper.java', 'toDepartmentVO(Department', `
    /**
     * 部门实体 → 视图。
     *
     * @param department 部门实体
     * @return 部门视图
     */
    DepartmentVO toDepartmentVO(Department department);
`, [])

addMethods('backend/framework/src/main/java/cn/lili/modules/member/convert/MemberConvertMapper.java', 'toStoreMenuVO', `
    /**
     * 店铺菜单实体 → 视图。
     *
     * @param menu 菜单实体
     * @return 菜单视图
     */
    StoreMenuVO toStoreMenuVO(StoreMenu menu);
`, ['cn.lili.modules.member.entity.dos.StoreMenu'])
