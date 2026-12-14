package cn.breeze.modules.store.entity.vos;

import cn.breeze.modules.store.entity.dos.FreightTemplateChild;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 店铺运费模板
 *
 * @author Bulbasaur
 * @since 2020/11/24 14:29
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class FreightTemplateVO implements Serializable {

    private String storeId;
    private String name;
    private String pricingMethod;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private static final long serialVersionUID = 2422138942308945537L;

    @Schema(description = "运费详细规则")
    private List<FreightTemplateChild> freightTemplateChildList;
}
