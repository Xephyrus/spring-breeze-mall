package cn.breeze.modules.goods.entity.dto;

import cn.breeze.modules.goods.entity.dos.CategoryParameter;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品关联参数
 *
 * @author pikachu
 * @since 2020-02-23 9:14:33
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "商品参数DTO")
public class GoodsParamsDTO implements Serializable {

    private String paramName;
    private String options;
    private Integer isIndex;
    private Integer required;
    private Integer sort;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    @Schema(description = "参数关联的分类ID")
    private List<CategoryParameter> categoryParameterList;
}
