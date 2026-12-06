import fs from 'node:fs'
const p = 'backend/framework/src/main/java/cn/lili/modules/promotion/serviceimpl/BargainActivityGoodsServiceImpl.java'
let t = fs.readFileSync(p, 'utf8')

// saveBatch 需要实体列表
t = t.replace(`              bargainActivityGoodsList.add(bargainActivityGoodsDTO);
          }
          boolean result = this.saveBatch(bargainActivityGoodsList);`,
`              bargainActivityGoodsList.add(
                      PromotionConvertMapper.INSTANCE.toBargainActivityGoods(bargainActivityGoodsDTO));
          }
          boolean result = this.saveBatch(bargainActivityGoodsList);`)

// dbBargainActivityGoods 是 DTO（getBargainGoodsDetail 返回 DTO），但需要实体的 getPromotionStatus
t = t.replace('BargainActivityGoods dbBargainActivityGoods = this.getBargainGoodsDetail(bargainActivityGoodsDTO.getId());',
  'BargainActivityGoods dbBargainActivityGoods = this.getById(bargainActivityGoodsDTO.getId());')

fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 两处类型修正')
