import fs from 'node:fs'
// 1) DepartmentServiceImpl
const d = 'backend/framework/src/main/java/cn/lili/modules/permission/serviceimpl/DepartmentServiceImpl.java'
let dt = fs.readFileSync(d, 'utf8')
dt = dt.replace('DepartmentVO childTree = new DepartmentVO(child);',
  'DepartmentVO childTree =\n                              new DepartmentVO(PermissionConvertMapper.INSTANCE.toDepartment(child));')
if (!dt.includes('import cn.lili.modules.permission.convert.PermissionConvertMapper;')) {
  dt = dt.replace(/^import /m, 'import cn.lili.modules.permission.convert.PermissionConvertMapper;\nimport ')
}
fs.writeFileSync(d, dt, 'utf8')
console.log('  ✓ DepartmentServiceImpl')

// 2) MenuServiceImpl 方法引用
const m = 'backend/framework/src/main/java/cn/lili/modules/permission/serviceimpl/MenuServiceImpl.java'
let mt = fs.readFileSync(m, 'utf8')
mt = mt.replace('tree.sort(Comparator.comparing(Menu::getSortOrder));', 'tree.sort(Comparator.comparing(MenuVO::getSortOrder));')
fs.writeFileSync(m, mt, 'utf8')
console.log('  ✓ MenuServiceImpl')

// 3) mapper
const c = 'backend/framework/src/main/java/cn/lili/modules/permission/convert/PermissionConvertMapper.java'
let ct = fs.readFileSync(c, 'utf8')
if (!ct.includes('toDepartment(')) {
  const add = `
    /**
     * 部门视图 → 部门实体（构建树时复用原有构造器）。
     *
     * @param vo 部门视图
     * @return 部门实体
     */
    Department toDepartment(DepartmentVO vo);
`
  const lines = ct.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  ct = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  fs.writeFileSync(c, ct, 'utf8')
  console.log('  ✓ PermissionConvertMapper.toDepartment')
}
