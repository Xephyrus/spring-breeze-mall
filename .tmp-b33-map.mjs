import fs from 'node:fs'

function addMethods(file, marker, methods, imports) {
  let t = fs.readFileSync(file, 'utf8')
  if (t.includes(marker)) { console.log('  · 已存在 ' + file.split('/').pop()); return }
  const lines = t.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  t = [...lines.slice(0, last), ...methods.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const imp of imports) {
    if (!t.includes('import ' + imp + ';')) t = t.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(file, t, 'utf8')
  console.log('  ✓ ' + file.split('/').pop())
}

addMethods('backend/framework/src/main/java/cn/lili/modules/procurement/convert/ProcurementConvertMapper.java', 'toProcurementOrderVO', `
    /**
     * 采购单实体 → 视图。
     *
     * @param order 采购单
     * @return 视图
     */
    ProcurementOrderVO toProcurementOrderVO(ProcurementOrder order);
`, [])

addMethods('backend/framework/src/main/java/cn/lili/modules/stock/convert/StockConvertMapper.java', 'toStockOutboundVO', `
    /**
     * 出库单实体 → 视图。
     *
     * @param outbound 出库单
     * @return 视图
     */
    StockOutboundVO toStockOutboundVO(StockOutbound outbound);
`, [])

addMethods('backend/framework/src/main/java/cn/lili/modules/search/convert/SearchConvertMapper.java', 'toCustomWordsVO', `
    /**
     * 自定义词实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    CustomWordsVO toCustomWordsVO(CustomWords entity);
`, [])

addMethods('backend/framework/src/main/java/cn/lili/modules/member/convert/MemberConvertMapper.java', 'toClerkVO', `
    /**
     * 店员实体 → 视图。
     *
     * @param clerk 店员
     * @return 视图
     */
    ClerkVO toClerkVO(Clerk clerk);
`, [])

addMethods('backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java', 'toPointsGoodsVO', `
    /**
     * 积分商品实体 → 视图。
     *
     * @param goods 积分商品
     * @return 视图
     */
    PointsGoodsVO toPointsGoodsVO(PointsGoods goods);
`, [])
