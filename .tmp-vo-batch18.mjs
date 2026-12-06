import fs from 'node:fs'

function writeVo(dir, pkg, name, doc, fields, extraImports = '') {
  const body = `package ${pkg};

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;
${extraImports}
/**
 * ${doc}
 *
 * @author Bulbasaur
 */
@Data
@NoArgsConstructor
public class ${name} implements Serializable {

    private static final long serialVersionUID = 1L;

${fields}
}
`
  fs.writeFileSync(`${dir}/${name}.java`, body, 'utf8')
  console.log('  ✓ ' + name)
}

writeVo('backend/framework/src/main/java/cn/lili/modules/wechat/entity/vo', 'cn.lili.modules.wechat.entity.vo', 'WechatMPMessageVO', '微信小程序订阅消息', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "模板ID")
    private String templateId;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "关键词")
    private String keywords;

    @Schema(description = "关键词文本")
    private String keywordsText;

    @Schema(description = "是否启用")
    private Boolean enable;

    @Schema(description = "订单状态")
    private String orderStatus;

    @Schema(description = "场景编码")
    private String sceneCode;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/verification/entity/vo', 'cn.lili.modules.verification.entity.vo', 'VerificationSourceVO', '核验源', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "资源")
    private String resource;

    @Schema(description = "类型")
    private String type;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/distribution/entity/vo', 'cn.lili.modules.distribution.entity.vo', 'DistributionCashVO', '分销提现申请', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "提现单号")
    private String sn;

    @Schema(description = "分销员ID")
    private String distributionId;

    @Schema(description = "分销员名称")
    private String distributionName;

    @Schema(description = "提现金额")
    private Double price;

    @Schema(description = "支付时间")
    private Date payTime;

    @Schema(description = "提现状态")
    private String distributionCashStatus;

    @Schema(description = "收款人姓名")
    private String name;

    @Schema(description = "身份证号（脱敏）")
    @cn.lili.common.security.sensitive.Sensitive(
            strategy = cn.lili.common.security.sensitive.enums.SensitiveStrategy.USERNAME)
    private String idNumber;

    @Schema(description = "开户行名称")
    private String settlementBankAccountName;

    @Schema(description = "银行账号（脱敏）")
    @cn.lili.common.security.sensitive.Sensitive(
            strategy = cn.lili.common.security.sensitive.enums.SensitiveStrategy.BANK_CARD)
    private String settlementBankAccountNum;

    @Schema(description = "开户行支行")
    private String settlementBankBranchName;`)
