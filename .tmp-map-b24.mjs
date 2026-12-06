import fs from 'node:fs'
const m = 'backend/framework/src/main/java/cn/lili/modules/distribution/convert/DistributionConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
if (!t.includes('toDistributionVO')) {
  const add = `
    /**
     * 分销员 → 视图。
     *
     * @param distribution 分销员
     * @return 视图
     */
    DistributionVO toDistributionVO(Distribution distribution);

    /**
     * 分销订单 → 视图。
     *
     * @param order 分销订单
     * @return 视图
     */
    DistributionOrderVO toDistributionOrderVO(DistributionOrder order);

    /**
     * 分销商品 → 视图。
     *
     * @param goods 分销商品
     * @return 视图
     */
    DistributionGoodsVO toDistributionGoodsVO(DistributionGoods goods);
`
  const lines = t.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  t = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const imp of ['cn.lili.modules.distribution.entity.dos.Distribution', 'cn.lili.modules.distribution.entity.dos.DistributionOrder', 'cn.lili.modules.distribution.entity.dos.DistributionGoods', 'cn.lili.modules.distribution.entity.vos.DistributionVO', 'cn.lili.modules.distribution.entity.vos.DistributionOrderVO', 'cn.lili.modules.distribution.entity.vos.DistributionGoodsVO']) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(m, t, 'utf8')
  console.log('  ✓ DistributionConvertMapper')
}
