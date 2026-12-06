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

addMethods('backend/framework/src/main/java/cn/lili/modules/appointment/convert/AppointmentConvertMapper.java', 'toServiceStaffVO', `
    /**
     * 服务人员 → 视图。
     *
     * @param staff 服务人员
     * @return 视图
     */
    AppointmentServiceStaffVO toServiceStaffVO(AppointmentServiceStaff staff);
`, ['cn.lili.modules.appointment.entity.dos.AppointmentServiceStaff', 'cn.lili.modules.appointment.entity.vo.AppointmentServiceStaffVO'])

addMethods('backend/framework/src/main/java/cn/lili/modules/wallet/convert/WalletConvertMapper.java', 'toWalletLogVO', `
    /**
     * 钱包流水 → 视图。
     *
     * @param log 流水
     * @return 视图
     */
    WalletLogVO toWalletLogVO(WalletLog log);
`, ['cn.lili.modules.wallet.entity.dos.WalletLog', 'cn.lili.modules.wallet.entity.vo.WalletLogVO'])

addMethods('backend/framework/src/main/java/cn/lili/modules/distribution/convert/DistributionConvertMapper.java', 'toDistributionWalletLogVO', `
    /**
     * 分销钱包流水 → 视图。
     *
     * @param log 流水
     * @return 视图
     */
    DistributionWalletLogVO toDistributionWalletLogVO(DistributionWalletLog log);
`, ['cn.lili.modules.distribution.entity.dos.DistributionWalletLog', 'cn.lili.modules.distribution.entity.vos.DistributionWalletLogVO'])
