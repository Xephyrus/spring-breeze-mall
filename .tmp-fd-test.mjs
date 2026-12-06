import fs from 'node:fs'
const p = 'backend/framework/src/test/java/cn/lili/modules/promotion/serviceimpl/FullDiscountServiceImplGiftValidationTest.java'
let t = fs.readFileSync(p, 'utf8')
// 该测试针对服务校验逻辑，用实体（实体已带 ruleList 临时字段）
t = t.split('FullDiscountVO').join('FullDiscount')
t = t.replace('import cn.lili.modules.order.cart.entity.vo.FullDiscount;', 'import cn.lili.modules.promotion.entity.dos.FullDiscount;')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 测试改用实体')
