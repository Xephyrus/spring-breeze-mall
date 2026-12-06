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

writeVo('backend/framework/src/main/java/cn/lili/modules/system/entity/vo', 'cn.lili.modules.system.entity.vo', 'NoticeMessageVO', '通知模板', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "通知节点")
    private String noticeNode;

    @Schema(description = "标题")
    private String noticeTitle;

    @Schema(description = "内容")
    private String noticeContent;

    @Schema(description = "状态")
    private String noticeStatus;

    @Schema(description = "变量")
    private String variable;

    @Schema(description = "场景编码")
    private String sceneCode;

    @Schema(description = "类型")
    private String type;

    @Schema(description = "短信状态")
    private String smsStatus;

    @Schema(description = "短信模板编码")
    private String smsTemplateCode;

    @Schema(description = "短信内容")
    private String smsContent;

    @Schema(description = "邮件状态")
    private String emailStatus;

    @Schema(description = "邮件内容")
    private String emailContent;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/appointment/entity/vo', 'cn.lili.modules.appointment.entity.vo', 'AppointmentSystemFormVO', '预约系统表单', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "表单名称")
    private String formName;

    @Schema(description = "表单结构")
    private String formSchema;

    @Schema(description = "状态")
    private String status;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/live/entity/vos', 'cn.lili.modules.live.entity.vos', 'LiveMessageVO', '直播弹幕消息', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "直播间ID")
    private String liveRoomId;

    @Schema(description = "直播名称")
    private String liveName;

    @Schema(description = "主播ID")
    private String liveUserId;

    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "用户头像")
    private String userFace;

    @Schema(description = "消息内容")
    private String message;

    @Schema(description = "IM群组ID")
    private String imGroupId;

    @Schema(description = "审核状态")
    private String authStatus;`)

writeVo('backend/framework/src/main/java/cn/lili/modules/live/entity/vos', 'cn.lili.modules.live.entity.vos', 'LiveGoodsVO', '直播商品', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "库存")
    private String stock;

    @Schema(description = "价格")
    private Double price;

    @Schema(description = "缩略图")
    private String thumbnail;

    @Schema(description = "销量")
    private Integer salesCount;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "原价")
    private Double originPrice;

    @Schema(description = "直播间ID")
    private String liveRoomId;

    @Schema(description = "卖点")
    private String sellPoint;

    @Schema(description = "热度")
    private Integer popularity;

    @Schema(description = "是否隐藏")
    private Boolean hideFlag;

    @Schema(description = "是否可购买")
    private Boolean canBuyFlag;

    @Schema(description = "是否售罄")
    private Boolean soldOutFlag;

    @Schema(description = "是否推荐")
    private Boolean recommend;`)
