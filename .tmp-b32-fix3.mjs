import fs from 'node:fs'
const p = 'backend/buyer-api/src/main/java/cn/lili/controller/promotion/BargainGoodsActivityBuyerController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace(`        BargainActivityLog bargainActivityLog = bargainActivityService.helpBargain(bargainActivityId);
        return ResultUtil.data(bargainActivityLog);`,
`        BargainActivityLog bargainActivityLog = bargainActivityService.helpBargain(bargainActivityId);
        return ResultUtil.data(PromotionConvertMapper.INSTANCE.toBargainActivityLogVO(bargainActivityLog));`)
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ helpBargain 转换')
