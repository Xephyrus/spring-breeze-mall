import fs from 'node:fs'
const p = 'backend/manager-api/src/main/java/cn/lili/controller/seller/promotion/FullDiscountStoreController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(`          if (!fullDiscountService.savePromotions(PromotionConvertMapper.INSTANCE.toFullDiscount(fullDiscountVO))) {
              return ResultUtil.error(ResultCode.GROUP_BUY_ADD_ERROR);
          }
          return ResultUtil.data(fullDiscountVO);`,
`          // 服务端会同步阶梯规则等冗余字段到实体，返回时用实体重建 VO，保证响应与库内一致
          FullDiscount saved =
                  PromotionConvertMapper.INSTANCE.toFullDiscount(fullDiscountVO);
          if (!fullDiscountService.savePromotions(saved)) {
              return ResultUtil.error(ResultCode.GROUP_BUY_ADD_ERROR);
          }
          return ResultUtil.data(new FullDiscountVO(saved));`)
if (!t.includes('import cn.lili.modules.promotion.entity.dos.FullDiscount;')) {
  t = t.replace(/^import /m, 'import cn.lili.modules.promotion.entity.dos.FullDiscount;\nimport ')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ addFullDiscount 返回实体重建的 VO')
