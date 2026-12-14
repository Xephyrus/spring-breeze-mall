package cn.breeze.modules.live.entity.vos;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author chc
 * @since 2022/6/2114:46
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class LiveRoomDetailVO implements Serializable {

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
    private Integer orderCount;
    private Integer goodsCount;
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

    /**
     * 密钥Id
     */
    private String secretId;

    /**
     * 直播IM SDK APPID
     */
    private String imSdkAppid;
}
