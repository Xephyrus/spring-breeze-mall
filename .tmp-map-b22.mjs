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

addMethods('backend/framework/src/main/java/cn/lili/modules/procurement/convert/ProcurementConvertMapper.java', 'toStockReasonVO', `
    /**
     * 库存原因 → 视图。
     *
     * @param reason 库存原因
     * @return 视图
     */
    StockReasonVO toStockReasonVO(StockReason reason);
`, ['cn.lili.modules.procurement.entity.vos.StockReasonVO'])

addMethods('backend/framework/src/main/java/cn/lili/modules/store/convert/StoreConvertMapper.java', 'toStoreFlowVO', `
    /**
     * 商家流水 → 视图。
     *
     * @param flow 流水
     * @return 流水视图
     */
    StoreFlowVO toStoreFlowVO(StoreFlow flow);
`, ['cn.lili.modules.store.entity.dos.StoreFlow', 'cn.lili.modules.store.entity.vos.StoreFlowVO'])

addMethods('backend/framework/src/main/java/cn/lili/modules/system/convert/SystemConvertMapper.java', 'toStoreLogisticsDetailVO', `
    /**
     * 店铺物流设置 → 详情视图（不含电子面单密码）。
     *
     * @param storeLogistics 店铺物流设置
     * @return 详情视图
     */
    StoreLogisticsDetailVO toStoreLogisticsDetailVO(StoreLogistics storeLogistics);
`, ['cn.lili.modules.system.entity.dos.StoreLogistics', 'cn.lili.modules.system.entity.vo.StoreLogisticsDetailVO'])

addMethods('backend/framework/src/main/java/cn/lili/modules/member/convert/MemberConvertMapper.java', 'toStoreDepartmentVOResult', `
    /**
     * 部门实体 → 部门视图。
     *
     * @param department 部门实体
     * @return 部门视图
     */
    StoreDepartmentVO toStoreDepartmentVO(StoreDepartment department);
`, [])
