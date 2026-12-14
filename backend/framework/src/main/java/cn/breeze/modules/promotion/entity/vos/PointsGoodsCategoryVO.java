package cn.breeze.modules.promotion.entity.vos;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 积分商品分类视图对象
 *
 * @author paulG
 * @since 2021/1/15
 **/
@Data
@EqualsAndHashCode(callSuper = false)
public class PointsGoodsCategoryVO implements Serializable {

    private String name;
    private String parentId;
    private Integer level;
    private BigDecimal sortOrder;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private static final long serialVersionUID = 5528833118735059182L;
}
