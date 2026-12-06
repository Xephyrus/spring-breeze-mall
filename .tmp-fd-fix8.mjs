import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/seller/promotion/FullDiscountStoreController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(`        IPage<FullDiscount> fullDiscountByPage = fullDiscountService.pageFindAll(searchParams, page);
        return ResultUtil.data(fullDiscountByPage);`,
`        IPage<FullDiscount> fullDiscountByPage = fullDiscountService.pageFindAll(searchParams, page);
        return ResultUtil.data(fullDiscountByPage.convert(FullDiscountVO::new));`)
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 分页转换')
