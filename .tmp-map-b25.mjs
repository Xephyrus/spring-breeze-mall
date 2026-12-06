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

addMethods('backend/framework/src/main/java/cn/lili/modules/member/convert/MemberConvertMapper.java', 'toStoreRoleVO', `
    /**
     * 店铺角色实体 → 视图。
     *
     * @param role 角色实体
     * @return 角色视图
     */
    StoreRoleVO toStoreRoleVO(StoreRole role);
`, ['cn.lili.modules.member.entity.dos.StoreRole', 'cn.lili.modules.member.entity.vo.StoreRoleVO'])
