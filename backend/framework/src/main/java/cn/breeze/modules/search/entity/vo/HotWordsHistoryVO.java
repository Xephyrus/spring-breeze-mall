package cn.breeze.modules.search.entity.vo;

import java.util.Date;
import lombok.Data;

/**
 * 在线客户
 *
 * @author Chopper
 * @since 2021-02-21 09:59
 */
@Data
public class HotWordsHistoryVO {

    /**
     * 时间
     */
    private Date createTime;

    /**
     * 词
     */
    private String keywords;

    /**
     * 分数
     */
    private Integer score;
}
