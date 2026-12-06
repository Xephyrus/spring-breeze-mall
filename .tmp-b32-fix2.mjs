import fs from 'node:fs'

// 1) BargainActivityLogVO
const dir = 'backend/framework/src/main/java/cn/lili/modules/promotion/entity/vos'
fs.writeFileSync(`${dir}/BargainActivityLogVO.java`, `package cn.lili.modules.promotion.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 砍价参与记录视图。
 *
 * @author qiuqiu
 */
@Data
@NoArgsConstructor
public class BargainActivityLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "砍价活动ID")
    private String bargainActivityId;

    @Schema(description = "砍价会员ID")
    private String bargainMemberId;

    @Schema(description = "砍价会员名称")
    private String bargainMemberName;

    @Schema(description = "砍价会员头像")
    private String bargainMemberFace;

    @Schema(description = "本次砍价金额")
    private Double bargainPrice;

    @Schema(description = "剩余金额")
    private Double surplusPrice;
}
`, 'utf8')
console.log('  ✓ BargainActivityLogVO')

// 2) mapper
const m = 'backend/framework/src/main/java/cn/lili/modules/promotion/convert/PromotionConvertMapper.java'
let t = fs.readFileSync(m, 'utf8')
if (!t.includes('toBargainActivityLogVO(')) {
  const lines = t.split(/\r?\n/)
  let last = -1
  for (let i = lines.length - 1; i >= 0; i--) { if (lines[i].trim() === '}') { last = i; break } }
  t = [...lines.slice(0, last),
    '    /**',
    '     * 砍价参与记录 → 视图。',
    '     *',
    '     * @param log 记录',
    '     * @return 视图',
    '     */',
    '    BargainActivityLogVO toBargainActivityLogVO(BargainActivityLog log);',
    ...lines.slice(last)].join('\r\n')
  if (!t.includes('import cn.lili.modules.promotion.entity.vos.BargainActivityLogVO;')) {
    t = t.replace(/^import /m, 'import cn.lili.modules.promotion.entity.vos.BargainActivityLogVO;\nimport ')
  }
  fs.writeFileSync(m, t, 'utf8')
  console.log('  ✓ mapper')
}

// 3) 砍价控制器三个方法
const c = 'backend/buyer-api/src/main/java/cn/lili/controller/promotion/BargainGoodsActivityBuyerController.java'
let ct = fs.readFileSync(c, 'utf8')
ct = ct.replace('public ResultMessage<IPage<PromotionConvertMapper.BargainLogView>> getBargainActivityLog(',
  'public ResultMessage<IPage<BargainActivityLogVO>> getBargainActivityLog(')
ct = ct.replace('return ResultUtil.data(bargainActivityLogService.getForPage(bargainActivityLogQuery, page));',
  'return ResultUtil.data(bargainActivityLogService\n                  .getForPage(bargainActivityLogQuery, page)\n                  .convert(PromotionConvertMapper.INSTANCE::toBargainActivityLogVO));')
ct = ct.replace('public ResultMessage<BargainActivityLog> helpBargain(@PathVariable String bargainActivityId) {',
  'public ResultMessage<BargainActivityLogVO> helpBargain(@PathVariable String bargainActivityId) {')
ct = ct.replace('public ResultMessage<BargainActivityLog> launchBargainActivity(String id) {',
  'public ResultMessage<BargainActivityLogVO> launchBargainActivity(String id) {')
ct = ct.replace('return ResultUtil.data(bargainActivityLog);',
  'return ResultUtil.data(PromotionConvertMapper.INSTANCE.toBargainActivityLogVO(bargainActivityLog));')
if (!ct.includes('import cn.lili.modules.promotion.entity.vos.BargainActivityLogVO;')) {
  ct = ct.replace(/^import /m, 'import cn.lili.modules.promotion.entity.vos.BargainActivityLogVO;\nimport ')
}
fs.writeFileSync(c, ct, 'utf8')
console.log('  ✓ BargainGoodsActivityBuyerController')

// 4) Appointment listEnabledStaff 方法体
const a = 'backend/manager-api/src/main/java/cn/lili/controller/seller/appointment/AppointmentStoreController.java'
let at = fs.readFileSync(a, 'utf8')
const lines = at.split(/\r?\n/)
for (let i = 0; i < lines.length; i++) {
  if (lines[i].includes('return ResultUtil.data(') && lines[i + 1] && lines[i + 1].includes('appointmentService.listEnabledStaff')) {
    const indent = lines[i].match(/^\s*/)[0]
    lines[i] = `${indent}return ResultUtil.data(appointmentService`
    lines[i + 1] = `${indent}        .listEnabledStaff(UserContext.getCurrentUser().getStoreId())`
    lines.splice(i + 2, 0, `${indent}        .stream()`, `${indent}        .map(AppointmentConvertMapper.INSTANCE::toServiceStaffVO)`, `${indent}        .collect(java.util.stream.Collectors.toList()));`)
    break
  }
}
fs.writeFileSync(a, lines.join('\n'), 'utf8')
console.log('  ✓ Appointment listEnabledStaff')
