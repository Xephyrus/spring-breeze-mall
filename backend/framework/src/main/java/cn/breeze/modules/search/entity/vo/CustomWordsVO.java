package cn.breeze.modules.search.entity.vo;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author paulG
 * @since 2020/12/7
 **/
@EqualsAndHashCode(callSuper = false)
@Data
@NoArgsConstructor
public class CustomWordsVO implements Serializable {

    private String name;
    private Integer disabled;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private static final long serialVersionUID = 143299060233417009L;

    public CustomWordsVO(String name) {
        this.setName(name);
        this.setDisabled(1);
    }
}
