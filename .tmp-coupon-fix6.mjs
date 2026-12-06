import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/manager/promotion/CouponManagerController.java'
const lines = fs.readFileSync(p, 'utf8').split(/\r?\n/)
let idx = lines.findIndex((l) => l.includes('public ResultMessage<CouponVO> updateCoupon('))
if (idx < 0) { console.log('  ! 未找到 updateCoupon'); process.exit(1) }
for (let i = idx; i < idx + 8; i++) {
  if (lines[i].includes('Coupon coupon = couponService.getById(couponVO.getId());')) {
    lines[i] = '' // 删除中间变量
  } else if (lines[i].trim() === 'return ResultUtil.data(coupon);') {
    lines[i] = lines[i].replace('data(coupon)', 'data(couponVO)')
  }
}
fs.writeFileSync(p, lines.join('\n'), 'utf8')
console.log('  ✓ 行级修正')
