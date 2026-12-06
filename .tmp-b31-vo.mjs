import fs from 'node:fs'

function writeVo(name, doc, fields) {
  const dir = 'backend/framework/src/main/java/cn/lili/modules/wxchannels/entity/vo'
  fs.mkdirSync(dir, { recursive: true })
  fs.writeFileSync(`${dir}/${name}.java`, `package cn.lili.modules.wxchannels.entity.vo;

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

writeVo('WxChannelCategoryVO', '视频号类目', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "视频号类目ID")
    private String wxCategoryId;

    @Schema(description = "视频号类目名称")
    private String wxCategoryName;

    @Schema(description = "平台类目ID")
    private String platformCategoryId;

    @Schema(description = "平台类目名称")
    private String platformCategoryName;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "资质材料")
    private String materials;`)

writeVo('WxChannelGoodsVO', '视频号商品', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "商品图片")
    private String goodsImage;

    @Schema(description = "类目ID")
    private String categoryId;

    @Schema(description = "类目名称")
    private String categoryName;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "成本价")
    private Double costPrice;

    @Schema(description = "视频号价")
    private Double channelPrice;

    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "状态")
    private String status;`)

writeVo('WxChannelOrderVO', '视频号订单', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "视频号订单号")
    private String channelOrderSn;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员昵称")
    private String memberNickName;

    @Schema(description = "金额")
    private Double amount;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "视频号名称")
    private String channelName;

    @Schema(description = "场景")
    private String scene;`)

writeVo('WxChannelRefundVO', '视频号退款', `    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "视频号退款单号")
    private String channelRefundSn;

    @Schema(description = "视频号订单号")
    private String channelOrderSn;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员昵称")
    private String memberNickName;

    @Schema(description = "金额")
    private Double amount;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "场景")
    private String scene;`)
