package cn.breeze.modules.goods.entity.vos;

import cn.breeze.modules.goods.entity.dos.CategoryParameter;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品关联参数的VO
 *
 * @author pikachu
 * @since 2020-02-26 23:24:13
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class GoodsParamsVO implements Serializable {

    private List<CategoryParameter> categoryParameterList;
    private String paramName;
    private Integer sort;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private static final long serialVersionUID = -4904700751774005326L;

    @Schema(description = "1 输入项   2 选择项")
    private Integer paramType;

    @Schema(description = " 选择项的内容获取值，使用optionList")
    private String options;

    @Schema(description = "是否必填是  1    否   0")
    private Integer required;

    @Schema(description = "参数组id")
    private String groupId;

    @Schema(description = "是否可索引  1 可以   0不可以")
    private Integer isIndex;

    private String[] optionList;

    public void setOptionList(String[] optionList) {
        this.optionList = optionList;
    }

    public String[] getOptionList() {
        if (options != null) {
            return options.replaceAll("\r|\n", "").split(",");
        }
        return optionList;
    }
}
