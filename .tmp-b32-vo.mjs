import fs from 'node:fs'

function writeVo(dir, pkg, name, doc, fields) {
  fs.mkdirSync(dir, { recursive: true })
  fs.writeFileSync(`${dir}/${name}.java`, `package ${pkg};

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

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
`, 'utf8')
  console.log('  ✓ ' + name)
}

writeVo('backend/framework/src/main/java/cn/lili/modules/appointment/entity/vo', 'cn.lili.modules.appointment.entity.vo', 'AppointmentServiceStaffVO', '预约服务人员', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店员用户ID")
    private String clerkUserId;

    @Schema(description = "姓名")
    private String staffName;

    @Schema(description = "证件照URL")
    private String idPhotoUrl;

    @Schema(description = "联系电话（脱敏）")
    @cn.lili.common.security.sensitive.Sensitive(
            strategy = cn.lili.common.security.sensitive.enums.SensitiveStrategy.PHONE)
    private String contactPhone;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "状态")
    private String status;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/wallet/entity/vo', 'cn.lili.modules.wallet.entity.vo', 'WalletLogVO', '钱包流水', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "金额")
    private Double money;

    @Schema(description = "业务类型")
    private String serviceType;

    @Schema(description = "详情")
    private String detail;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建时间")
    private Date createTime;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/distribution/entity/vos', 'cn.lili.modules.distribution.entity.vos', 'DistributionWalletLogVO', '分销钱包流水', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "分销员ID")
    private String distributionId;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务单号")
    private String bizSn;

    @Schema(description = "变动金额")
    private BigDecimal changeAmount;

    @Schema(description = "变动前可提现")
    private BigDecimal beforeCanRebate;

    @Schema(description = "变动后可提现")
    private BigDecimal afterCanRebate;

    @Schema(description = "变动前冻结佣金")
    private BigDecimal beforeCommissionFrozen;

    @Schema(description = "变动后冻结佣金")
    private BigDecimal afterCommissionFrozen;

    @Schema(description = "变动前提现冻结")
    private BigDecimal beforeWithdrawalFrozen;

    @Schema(description = "变动后提现冻结")
    private BigDecimal afterWithdrawalFrozen;

    @Schema(description = "变动前已提现总额")
    private BigDecimal beforeWithdrawnTotal;

    @Schema(description = "变动后已提现总额")
    private BigDecimal afterWithdrawnTotal;

    @Schema(description = "操作人ID")
    private String operatorId;

    @Schema(description = "备注")
    private String remark;`)
