import fs from 'node:fs'

// 1) WechatConvertMapper
const w = 'backend/framework/src/main/java/cn/lili/modules/wechat/convert/WechatConvertMapper.java'
let wt = fs.readFileSync(w, 'utf8')
if (!wt.includes('toWechatMPMessageVO')) {
  const add = `
    /**
     * 订阅消息实体 → 视图。
     *
     * @param message 订阅消息
     * @return 订阅消息视图
     */
    WechatMPMessageVO toWechatMPMessageVO(WechatMPMessage message);
`
  const lines = wt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  wt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const imp of ['cn.lili.modules.wechat.entity.dos.WechatMPMessage', 'cn.lili.modules.wechat.entity.vo.WechatMPMessageVO']) {
    if (!wt.includes('import ' + imp + ';')) wt = wt.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(w, wt, 'utf8')
  console.log('  ✓ WechatConvertMapper')
}

// 2) DistributionConvertMapper
const d = 'backend/framework/src/main/java/cn/lili/modules/distribution/convert/DistributionConvertMapper.java'
let dt = fs.readFileSync(d, 'utf8')
if (!dt.includes('toDistributionCashVO')) {
  const add = `
    /**
     * 提现申请实体 → 视图（身份证/银行账号按脱敏策略输出）。
     *
     * @param cash 提现申请
     * @return 提现申请视图
     */
    DistributionCashVO toDistributionCashVO(DistributionCash cash);
`
  const lines = dt.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  dt = [...lines.slice(0, last), ...add.trim().split('\n'), ...lines.slice(last)].join('\r\n')
  for (const imp of ['cn.lili.modules.distribution.entity.dos.DistributionCash', 'cn.lili.modules.distribution.entity.vos.DistributionCashVO']) {
    if (!dt.includes('import ' + imp + ';')) dt = dt.replace(/^import /m, 'import ' + imp + ';\nimport ')
  }
  fs.writeFileSync(d, dt, 'utf8')
  console.log('  ✓ DistributionConvertMapper')
}

// 3) VerificationConvertMapper（新建）
fs.writeFileSync('backend/framework/src/main/java/cn/lili/modules/verification/convert/VerificationConvertMapper.java', `package cn.lili.modules.verification.convert;

import cn.lili.modules.verification.entity.dos.VerificationSource;
import cn.lili.modules.verification.entity.vo.VerificationSourceVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 核验域转换。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VerificationConvertMapper {

    /** 静态实例 */
    VerificationConvertMapper INSTANCE = Mappers.getMapper(VerificationConvertMapper.class);

    /**
     * 核验源实体 → 视图。
     *
     * @param source 核验源
     * @return 核验源视图
     */
    VerificationSourceVO toVerificationSourceVO(VerificationSource source);
}
`, 'utf8')
console.log('  ✓ VerificationConvertMapper')
