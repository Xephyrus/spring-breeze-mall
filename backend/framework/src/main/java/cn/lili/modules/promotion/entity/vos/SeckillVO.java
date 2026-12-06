package cn.lili.modules.promotion.entity.vos;

import cn.lili.modules.promotion.entity.dos.SeckillApply;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 秒杀活动视图对象
 *
 * @author paulG
 * @since 2020/8/20
 **/
@EqualsAndHashCode(callSuper = false)
@Data
@ToString(callSuper = false)
public class SeckillVO implements Serializable {

    private Date applyEndTime;
    private String seckillRule;
    private String hours;
    private String storeIds;
    private Integer goodsNum;
    private String storeName;
    private String storeId;
    private String promotionName;
    private Date startTime;
    private Date endTime;
    private String scopeType;
    private String scopeId;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private static final long serialVersionUID = 2891461638257152270L;

    /**
     * @see cn.lili.modules.promotion.entity.enums.SeckillApplyStatusEnum
     */
    @Schema(description = "报名状态")
    private String seckillApplyStatus;

    /**
     * 当前秒杀活动下所有的秒杀申请信息
     */
    private List<SeckillApply> seckillApplyList;
}
