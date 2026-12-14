package cn.breeze.modules.live.entity.vos;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author chc
 * @since 2022/6/2114:46
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@Schema(title = "直播间")
public class LiveRoomVO implements Serializable {

    private String title;
    private String description;
    private String coverImg;
    private String displayMode;
    private Integer viewerCount;
    private Long actualViewNumber;
    private String liveIntroduce;
    private Integer totalLikes;
    private Integer totalComments;
    private Integer commentPeopleNumber;
    private String pushStreamServer;
    private String pushStreamCode;
    private String pullStreamUrl;
    private Date startTime;
    private Date endTime;
    private String imGroupId;
    private String storeId;
    private String storeName;
    private Boolean authFlag;
    private String liveStatus;
    private String sn;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    @Schema(title = "互动率")
    private Double interactionRate;

    @Schema(title = "累计销售额")
    private BigDecimal totalAmount;

    @Schema(title = "商品数量")
    private Integer goodsCount;

    @Schema(title = "订单数")
    private Integer orderCount;

    @Schema(title = "下单人数")
    private Integer orderUserCount;

    @Schema(title = "客单价")
    private BigDecimal averagePrice;

    @Schema(title = "转化率")
    private BigDecimal conversionRate;

    /**
     * 密钥Id
     */
    private String secretId;

    /**
     * 直播IM SDK APPID
     */
    private String imSdkAppid;
}
