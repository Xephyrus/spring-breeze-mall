import fs from 'node:fs'

function writeVo(dir, pkg, name, doc, fields) {
  fs.mkdirSync(dir, { recursive: true })
  fs.writeFileSync(`${dir}/${name}.java`, `package ${pkg};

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
public class ${name} implements Serializable {

    private static final long serialVersionUID = 1L;

${fields}
}
`, 'utf8')
  console.log('  ✓ ' + name)
}

writeVo('backend/framework/src/main/java/cn/lili/modules/member/entity/vo', 'cn.lili.modules.member.entity.vo', 'StoreRoleVO', '店铺角色', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "角色名称")
    private String name;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "是否默认角色")
    private Boolean defaultRole;

    @Schema(description = "描述")
    private String description;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/message/entity/vo', 'cn.lili.modules.message.entity.vo', 'MemberMessageVO', '会员站内消息', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "消息ID")
    private String messageId;

    @Schema(description = "状态")
    private String status;`)
