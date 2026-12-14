package cn.breeze.modules.goods.entity.vos;

import cn.breeze.modules.goods.entity.dos.Commodity;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 直播间VO
 *
 * @author Bulbasaur
 * @since 2021/5/31 11:58 上午
 */
@EqualsAndHashCode(callSuper = false)
@Data
public class StudioVO implements Serializable {

    private String name;
    private String coverImg;
    private String startTime;
    private String endTime;
    private String anchorName;
    private String anchorWechat;
    private String shareImg;
    private String feedsImg;
    private String mediaUrl;
    private Integer roomId;
    private String qrCodeUrl;
    private String storeId;
    private Integer roomGoodsNum;
    private String roomGoodsList;
    private boolean recommend;
    private String status;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private static final long serialVersionUID = 3459644787796753594L;

    @Schema(description = "直播间商品列表")
    private List<Commodity> commodityList;
}
