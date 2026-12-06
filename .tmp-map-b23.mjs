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

addMethods('backend/framework/src/main/java/cn/lili/modules/order/convert/OrderConvertMapper.java', 'toOrderLogVO', `
    /**
     * 订单日志 → 视图。
     *
     * @param orderLog 订单日志
     * @return 日志视图
     */
    OrderLogVO toOrderLogVO(OrderLog orderLog);
`, ['cn.lili.modules.order.trade.entity.dos.OrderLog', 'cn.lili.modules.order.trade.entity.vo.OrderLogVO'])

addMethods('backend/framework/src/main/java/cn/lili/modules/permission/convert/PermissionConvertMapper.java', 'toDepartmentRoleVO', `
    /**
     * 部门角色关联 → 视图。
     *
     * @param departmentRole 关联
     * @return 视图
     */
    DepartmentRoleVO toDepartmentRoleVO(DepartmentRole departmentRole);
`, ['cn.lili.modules.permission.entity.dos.DepartmentRole', 'cn.lili.modules.permission.entity.vo.DepartmentRoleVO'])
