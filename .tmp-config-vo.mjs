import fs from 'node:fs'

function writeVo(pkgPath, pkg, name, doc, fields) {
  const body = `package ${pkg};

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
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
@Schema(description = "${doc}")
public class ${name} implements Serializable {

    private static final long serialVersionUID = 1L;

${fields}
}
`
  fs.writeFileSync(`${pkgPath}/${name}.java`, body, 'utf8')
  console.log('  ✓ ' + name)
}

writeVo('backend/framework/src/main/java/cn/lili/modules/order/aftersale/entity/vo', 'cn.lili.modules.order.aftersale.entity.vo', 'AfterSaleReasonVO', '售后原因', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "售后原因")
    private String reason;

    @Schema(description = "售后类型")
    private String serviceType;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/system/entity/vo', 'cn.lili.modules.system.entity.vo', 'LogisticsVO', '物流公司', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "物流公司名称")
    private String name;

    @Schema(description = "物流公司code")
    private String code;

    @Schema(description = "是否禁用")
    private String disabled;

    @Schema(description = "表单模板")
    private String formItems;

    @Schema(description = "备用字段")
    private String standBy;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/system/entity/vo', 'cn.lili.modules.system.entity.vo', 'ServiceNoticeVO', '服务通知', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "banner图")
    private String bannerImage;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "副标题")
    private String subTitle;

    @Schema(description = "跳转链接")
    private String toUrl;

    @Schema(description = "内容")
    private String content;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/system/entity/vo', 'cn.lili.modules.system.entity.vo', 'SensitiveWordsVO', '敏感词', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "敏感词")
    private String sensitiveWord;`)
