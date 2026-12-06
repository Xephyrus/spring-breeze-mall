import fs from 'node:fs'
const s1 = 'backend/framework/src/main/java/cn/lili/modules/member/serviceimpl/StoreDepartmentServiceImpl.java'
let a = fs.readFileSync(s1, 'utf8')
a = a.replace('StoreDepartmentVO childTree = new StoreDepartmentVO(child);', 'StoreDepartmentVO childTree = new StoreDepartmentVO(child);')
fs.writeFileSync(s1, a, 'utf8')
const s2 = 'backend/framework/src/main/java/cn/lili/modules/member/serviceimpl/StoreMenuServiceImpl.java'
let b = fs.readFileSync(s2, 'utf8')
b = b.replace('tree.sort(Comparator.comparing(StoreMenu::getSortOrder));', 'tree.sort(Comparator.comparing(StoreMenuVO::getSortOrder));')
fs.writeFileSync(s2, b, 'utf8')
console.log('  ✓ 方法引用修正')
