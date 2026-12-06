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

addMethods('backend/framework/src/main/java/cn/lili/modules/member/convert/MemberConvertMapper.java', 'toMemberNoticeLogVO', `
    /**
     * 会员通知记录 → 视图。
     *
     * @param log 通知记录
     * @return 通知记录视图
     */
    MemberNoticeLogVO toMemberNoticeLogVO(MemberNoticeLog log);

    /**
     * 会员通知发送 → 视图。
     *
     * @param senter 通知发送
     * @return 通知发送视图
     */
    MemberNoticeSenterVO toMemberNoticeSenterVO(MemberNoticeSenter senter);
`, ['cn.lili.modules.member.entity.dos.MemberNoticeLog', 'cn.lili.modules.member.entity.dos.MemberNoticeSenter', 'cn.lili.modules.member.entity.vo.MemberNoticeLogVO', 'cn.lili.modules.member.entity.vo.MemberNoticeSenterVO'])

addMethods('backend/framework/src/main/java/cn/lili/modules/wechat/convert/WechatConvertMapper.java', 'toWechatMessageVO', `
    /**
     * 微信消息模板 → 视图。
     *
     * @param message 模板
     * @return 模板视图
     */
    WechatMessageVO toWechatMessageVO(WechatMessage message);
`, ['cn.lili.modules.wechat.entity.dos.WechatMessage', 'cn.lili.modules.wechat.entity.vo.WechatMessageVO'])

addMethods('backend/framework/src/main/java/cn/lili/modules/im/convert/ImConvertMapper.java', 'toImMessageVO', `
    /**
     * IM 消息 → 视图。
     *
     * @param message 消息
     * @return 消息视图
     */
    ImMessageVO toImMessageVO(ImMessage message);
`, ['cn.lili.modules.im.entity.dos.ImMessage', 'cn.lili.modules.im.entity.vo.ImMessageVO'])
