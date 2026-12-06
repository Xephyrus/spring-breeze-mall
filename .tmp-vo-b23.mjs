import fs from 'node:fs'

function writeVo(dir, pkg, name, doc, fields, extra = '') {
  fs.mkdirSync(dir, { recursive: true })
  fs.writeFileSync(`${dir}/${name}.java`, `package ${pkg};

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;
${extra}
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

writeVo('backend/framework/src/main/java/cn/lili/modules/order/trade/entity/vo', 'cn.lili.modules.order.trade.entity.vo', 'OrderLogVO', '订单日志', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "操作人ID")
    private String operatorId;

    @Schema(description = "操作人类型")
    private String operatorType;

    @Schema(description = "操作人名称")
    private String operatorName;

    @Schema(description = "日志内容")
    private String message;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/wallet/entity/vo', 'cn.lili.modules.wallet.entity.vo', 'RechargeVO', '充值记录', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "充值单号")
    private String rechargeSn;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "充值金额")
    private Double rechargeMoney;

    @Schema(description = "充值方式")
    private String rechargeWay;

    @Schema(description = "支付状态")
    private String payStatus;

    @Schema(description = "支付插件")
    private String paymentPluginId;

    @Schema(description = "收款单号")
    private String receivableNo;

    @Schema(description = "支付时间")
    private Date payTime;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/permission/entity/vo', 'cn.lili.modules.permission.entity.vo', 'DepartmentRoleVO', '部门角色关联', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "角色ID")
    private String roleId;

    @Schema(description = "部门ID")
    private String departmentId;`)
