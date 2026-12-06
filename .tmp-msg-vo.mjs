import fs from 'node:fs'

function writeVo(dir, pkg, name, doc, fields) {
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

writeVo('backend/framework/src/main/java/cn/lili/modules/member/entity/vo', 'cn.lili.modules.member.entity.vo', 'MemberNoticeLogVO', '会员通知记录', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "会员ID集合")
    private String memberIds;

    @Schema(description = "管理员ID")
    private String adminId;

    @Schema(description = "管理员名称")
    private String adminName;

    @Schema(description = "发送时间")
    private Date sendTime;

    @Schema(description = "发送类型")
    private Integer sendType;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/member/entity/vo', 'cn.lili.modules.member.entity.vo', 'MemberNoticeSenterVO', '会员通知发送', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "会员ID集合")
    private String memberIds;

    @Schema(description = "发送类型")
    private String sendType;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/wechat/entity/vo', 'cn.lili.modules.wechat.entity.vo', 'WechatMessageVO', '微信消息模板', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "关键词")
    private String keywords;

    @Schema(description = "是否启用")
    private Boolean enable;

    @Schema(description = "订单状态")
    private String orderStatus;

    @Schema(description = "头部")
    private String first;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "场景编码")
    private String sceneCode;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/im/entity/vo', 'cn.lili.modules.im.entity.vo', 'ImMessageVO', 'IM消息', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "发送者")
    private String fromUser;

    @Schema(description = "接收者")
    private String toUser;

    @Schema(description = "是否已读")
    private Boolean isRead;

    @Schema(description = "消息类型")
    private cn.lili.modules.im.entity.enums.MessageTypeEnum messageType;

    @Schema(description = "会话ID")
    private String talkId;

    @Schema(description = "消息文本")
    private String text;`)
