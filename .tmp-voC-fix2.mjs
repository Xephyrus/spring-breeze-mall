import fs from 'node:fs'
// initChild: 用 mapper 从 VO 反向取实体再构树，避免依赖继承
const s = 'backend/framework/src/main/java/cn/lili/modules/member/serviceimpl/StoreDepartmentServiceImpl.java'
let t = fs.readFileSync(s, 'utf8')
t = t.replace(
  'StoreDepartmentVO childTree = new StoreDepartmentVO(child);',
  'StoreDepartmentVO childTree =\n                              new StoreDepartmentVO(MemberConvertMapper.INSTANCE.toStoreDepartment(child));',
)
if (!t.includes('import cn.lili.modules.member.convert.MemberConvertMapper;')) {
  t = t.replace(/^import /m, 'import cn.lili.modules.member.convert.MemberConvertMapper;\nimport ')
}
fs.writeFileSync(s, t, 'utf8')
console.log('  ✓ StoreDepartmentServiceImpl')

// mapper: VO -> 实体
const m = 'backend/framework/src/main/java/cn/lili/modules/member/convert/MemberConvertMapper.java'
let mt = fs.readFileSync(m, 'utf8')
if (!mt.includes('toStoreDepartment(')) {
  const add = `
    /**
     * 部门视图 → 部门实体（构建树时复用原有构造器）。
     *
     * @param vo 部门视图
     * @return 部门实体
     */
    StoreDepartment toStoreDepartment(StoreDepartmentVO vo);
`
  const lines = mt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  mt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  fs.writeFileSync(m, mt, 'utf8')
  console.log('  ✓ MemberConvertMapper.toStoreDepartment')
}
