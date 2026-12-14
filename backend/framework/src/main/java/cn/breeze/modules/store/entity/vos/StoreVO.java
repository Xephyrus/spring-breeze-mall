package cn.breeze.modules.store.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 店铺视图（管理端/商家端列表与设置页）。
 *
 * <p>**不再继承 {@code Store} 实体**：继承会让所有实体字段跟着序列化出去，
 * 包括 `yzfSign`/`yzfMpSign`/`merchantEuid`（支付渠道标识）。之前 `StoreVO extends Store`
 * 时，凡是返回它的接口都在泄露这些字段；买家端匿名接口更是直接公开。
 *
 * <p>现在字段显式列出：新增实体字段不会自动出现在接口响应里，要暴露必须改这里。
 *
 * @author pikachu
 * @since 2020-03-07 17:02:05
 */
@Data
@NoArgsConstructor
public class StoreVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "店铺ID")
    private String id;

    @Schema(description = "会员ID")
    private String memberId;

    @Schema(description = "会员名称")
    private String memberName;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "店铺结束时间")
    private Date storeEndTime;

    @Schema(description = "店铺状态")
    private String storeDisable;

    @Schema(description = "是否自营")
    private Boolean selfOperated;

    @Schema(description = "店铺logo")
    private String storeLogo;

    @Schema(description = "店铺定位")
    private String storeCenter;

    @Schema(description = "店铺简介")
    private String storeDesc;

    @Schema(description = "店铺地址")
    private String storeAddressPath;

    @Schema(description = "店铺地址ID")
    private String storeAddressIdPath;

    @Schema(description = "店铺详细地址")
    private String storeAddressDetail;

    @Schema(description = "描述评分")
    private Double descriptionScore;

    @Schema(description = "服务评分")
    private Double serviceScore;

    @Schema(description = "物流评分")
    private Double deliveryScore;

    @Schema(description = "商品数量")
    private Integer goodsNum;

    @Schema(description = "收藏数量")
    private Integer collectionNum;

    @Schema(description = "是否在首页展示")
    private Boolean pageShow;

    @Schema(description = "是否支持自提")
    private Boolean selfPickFlag;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "登录用户的昵称")
    private String nickName;

    @Schema(description = "订单总数")
    private Long orderNum;
}
