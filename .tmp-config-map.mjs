import fs from 'node:fs'

// 1) SystemConvertMapper: Logistics/ServiceNotice/SensitiveWords → VO
const sm = 'backend/framework/src/main/java/cn/lili/modules/system/convert/SystemConvertMapper.java'
let s = fs.readFileSync(sm, 'utf8')
if (!s.includes('toLogisticsVO')) {
  const add = `
    /**
     * 物流公司实体 → 视图。
     *
     * @param logistics 物流公司
     * @return 物流公司视图
     */
    LogisticsVO toLogisticsVO(Logistics logistics);

    /**
     * 服务通知实体 → 视图。
     *
     * @param serviceNotice 服务通知
     * @return 服务通知视图
     */
    ServiceNoticeVO toServiceNoticeVO(ServiceNotice serviceNotice);

    /**
     * 敏感词实体 → 视图。
     *
     * @param sensitiveWords 敏感词
     * @return 敏感词视图
     */
    SensitiveWordsVO toSensitiveWordsVO(SensitiveWords sensitiveWords);
`
  const lines = s.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  s = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const imp of ['cn.lili.modules.system.entity.vo.LogisticsVO', 'cn.lili.modules.system.entity.vo.ServiceNoticeVO', 'cn.lili.modules.system.entity.vo.SensitiveWordsVO']) {
    if (!s.includes('import ' + imp + ';')) s = s.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(sm, s, 'utf8')
  console.log('  ✓ SystemConvertMapper')
}

// 2) AfterSaleConvertMapper: AfterSaleReason → VO
const am = 'backend/framework/src/main/java/cn/lili/modules/order/aftersale/convert/AfterSaleConvertMapper.java'
let a = fs.readFileSync(am, 'utf8')
if (!a.includes('toAfterSaleReasonVO')) {
  const add = `
    /**
     * 售后原因实体 → 视图。
     *
     * @param reason 售后原因
     * @return 售后原因视图
     */
    AfterSaleReasonVO toAfterSaleReasonVO(AfterSaleReason reason);
`
  const lines = a.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  a = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const imp of ['cn.lili.modules.order.aftersale.entity.dos.AfterSaleReason', 'cn.lili.modules.order.aftersale.entity.vo.AfterSaleReasonVO']) {
    if (!a.includes('import ' + imp + ';')) a = a.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(am, a, 'utf8')
  console.log('  ✓ AfterSaleConvertMapper')
}
