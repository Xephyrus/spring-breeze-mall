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

addMethods('backend/framework/src/main/java/cn/lili/modules/system/convert/SystemConvertMapper.java', 'toNoticeMessageVO', `
    /**
     * 通知模板 → 视图。
     *
     * @param noticeMessage 通知模板
     * @return 通知模板视图
     */
    NoticeMessageVO toNoticeMessageVO(NoticeMessage noticeMessage);
`, ['cn.lili.modules.system.entity.vo.NoticeMessageVO'])

addMethods('backend/framework/src/main/java/cn/lili/modules/appointment/convert/AppointmentConvertMapper.java', 'toAppointmentSystemFormVO', `
    /**
     * 预约系统表单 → 视图。
     *
     * @param form 表单
     * @return 表单视图
     */
    AppointmentSystemFormVO toAppointmentSystemFormVO(AppointmentSystemForm form);
`, ['cn.lili.modules.appointment.entity.dos.AppointmentSystemForm', 'cn.lili.modules.appointment.entity.vo.AppointmentSystemFormVO'])

addMethods('backend/framework/src/main/java/cn/lili/modules/live/convert/LiveConvertMapper.java', 'toLiveMessageVO', `
    /**
     * 直播消息 → 视图。
     *
     * @param message 消息
     * @return 消息视图
     */
    LiveMessageVO toLiveMessageVO(LiveMessage message);

    /**
     * 直播商品 → 视图。
     *
     * @param goods 直播商品
     * @return 直播商品视图
     */
    LiveGoodsVO toLiveGoodsVO(LiveGoods goods);
`, ['cn.lili.modules.live.entity.dos.LiveMessage', 'cn.lili.modules.live.entity.dos.LiveGoods', 'cn.lili.modules.live.entity.vos.LiveMessageVO', 'cn.lili.modules.live.entity.vos.LiveGoodsVO'])
