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

addMethods('backend/framework/src/main/java/cn/lili/modules/system/convert/SystemConvertMapper.java', 'toAppVersionVO', `
    /**
     * APP 版本 → 视图。
     *
     * @param entity 版本实体
     * @return 视图
     */
    AppVersionVO toAppVersionVO(AppVersion entity);
`, ['cn.lili.modules.system.entity.dos.AppVersion', 'cn.lili.modules.system.entity.vo.AppVersionVO'])

addMethods('backend/framework/src/main/java/cn/lili/modules/page/convert/PageConvertMapper.java', 'toFeedbackVO', `
    /**
     * 意见反馈 → 视图。
     *
     * @param entity 反馈实体
     * @return 视图
     */
    FeedbackVO toFeedbackVO(Feedback entity);
`, ['cn.lili.modules.page.entity.dos.Feedback', 'cn.lili.modules.page.entity.vos.FeedbackVO'])

addMethods('backend/framework/src/main/java/cn/lili/modules/store/convert/StoreConvertMapper.java', 'toBillVO', `
    /**
     * 结算单 → 视图。
     *
     * @param bill 结算单实体
     * @return 视图
     */
    BillVO toBillVO(Bill bill);
`, ['cn.lili.modules.store.entity.dos.Bill', 'cn.lili.modules.store.entity.vos.BillVO'])

addMethods('backend/framework/src/main/java/cn/lili/modules/goods/convert/GoodsConvertMapper.java', 'toGoodsGroupVO', `
    /**
     * 商品分组 → 视图。
     *
     * @param group 分组实体
     * @return 视图
     */
    GoodsGroupVO toGoodsGroupVO(GoodsGroup group);
`, ['cn.lili.modules.goods.entity.dos.GoodsGroup', 'cn.lili.modules.goods.entity.vos.GoodsGroupVO'])
