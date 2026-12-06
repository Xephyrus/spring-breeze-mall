import fs from 'node:fs'
const c = 'backend/buyer-api/src/main/java/cn/lili/controller/promotion/PointsGoodsBuyerController.java'
let t = fs.readFileSync(c, 'utf8')
t = t.replace('public ResultMessage<IPage<PointsGoodsCategory>> page(String name, PageVO page) {', 'public ResultMessage<IPage<PointsGoodsCategoryVO>> page(String name, PageVO page) {')
fs.writeFileSync(c, t, 'utf8')
console.log('  ✓ buyer controller')
