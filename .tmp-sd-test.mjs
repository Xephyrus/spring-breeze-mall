import fs from 'node:fs'
const p = 'backend/manager-api/src/test/java/cn/lili/controller/seller/permission/StoreDepartmentSecurityTest.java'
let t = fs.readFileSync(p, 'utf8')
t = t.split('ResultMessage<StoreDepartment> result = controller.get(DEPARTMENT_ID);')
  .join('ResultMessage<cn.lili.modules.member.entity.vo.StoreDepartmentVO> result =\n                      controller.get(DEPARTMENT_ID);')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 测试类型修正')
