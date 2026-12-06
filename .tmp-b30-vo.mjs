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

writeVo('backend/framework/src/main/java/cn/lili/modules/im/entity/vo', 'cn.lili.modules.im.entity.vo', 'ImTalkVO', 'IM会话', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "用户1")
    private String userId1;

    @Schema(description = "用户2")
    private String userId2;

    @Schema(description = "用户1置顶")
    private Boolean top1;

    @Schema(description = "用户2置顶")
    private Boolean top2;

    @Schema(description = "用户1免打扰")
    private Boolean disable1;

    @Schema(description = "用户2免打扰")
    private Boolean disable2;

    @Schema(description = "用户1名称")
    private String name1;

    @Schema(description = "用户2名称")
    private String name2;

    @Schema(description = "用户1头像")
    private String face1;

    @Schema(description = "用户2头像")
    private String face2;

    @Schema(description = "用户1是否店铺")
    private Boolean storeFlag1;

    @Schema(description = "用户2是否店铺")
    private Boolean storeFlag2;

    @Schema(description = "最后聊天时间")
    private Date lastTalkTime;

    @Schema(description = "最后聊天内容")
    private String lastTalkMessage;

    @Schema(description = "最后消息类型")
    private String lastMessageType;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "租户名称")
    private String tenantName;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/live/entity/vos', 'cn.lili.modules.live.entity.vos', 'LiveCouponVO', '直播优惠券', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "优惠券ID")
    private String couponId;

    @Schema(description = "优惠券价格")
    private Double couponPrice;

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "直播间ID")
    private String liveRoomId;

    @Schema(description = "直播间名称")
    private String liveRoomName;

    @Schema(description = "是否隐藏")
    private Boolean hideFlag;

    @Schema(description = "是否推荐")
    private Boolean recommend;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/live/entity/vos', 'cn.lili.modules.live.entity.vos', 'LiveUserVO', '直播用户', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "直播间ID")
    private String liveRoomId;

    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "用户头像")
    private String userFace;

    @Schema(description = "观看时长")
    private String watchTime;

    @Schema(description = "是否禁言")
    private Boolean muteFlag;

    @Schema(description = "消费金额")
    private Double amount;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/live/entity/vos', 'cn.lili.modules.live.entity.vos', 'LiveBlockVO', '直播拉黑用户', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "用户头像")
    private String userAvatar;

    @Schema(description = "直播间ID")
    private String liveRoomId;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "原因")
    private String reason;`)
