package cn.breeze.modules.store.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 店铺公开信息（买家端/匿名可访问）。
 *
 * <p>为什么不用 {@code StoreVO}：它继承 {@code Store} 实体，会把 `yzfSign`、`yzfMpSign`、
 * `merchantEuid`（支付渠道标识）、`memberId`/`memberName`（店主关联）、`storeEndTime`
 * （合约到期）一起序列化出去。买家端 `/buyer/store/**` 在匿名白名单里，等于公开泄露。
 *
 * <p>这里显式列出可公开的展示字段，新增实体字段不会顺带出现在接口响应里。
 *
 * @author Bulishi
 */
@Data
@NoArgsConstructor
public class StorePublicVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "店铺ID")
    private String id;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "店铺logo")
    private String storeLogo;

    @Schema(description = "店铺定位")
    private String storeCenter;

    @Schema(description = "店铺简介")
    private String storeDesc;

    @Schema(description = "店铺地址")
    private String storeAddressPath;

    @Schema(description = "店铺详细地址")
    private String storeAddressDetail;

    @Schema(description = "是否自营")
    private Boolean selfOperated;

    @Schema(description = "店铺状态")
    private String storeDisable;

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
}
