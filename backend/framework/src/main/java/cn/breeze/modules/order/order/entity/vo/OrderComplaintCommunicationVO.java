package cn.breeze.modules.order.order.entity.vo;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 投诉通信VO
 *
 * @author paulG
 * @since 2020/12/5
 **/
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class OrderComplaintCommunicationVO implements Serializable {

    private String complainId;
    private String content;
    private String owner;
    private String ownerName;
    private String ownerId;
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Boolean deleteFlag;

    private static final long serialVersionUID = -8460949951683122695L;

    public OrderComplaintCommunicationVO(
            String complainId, String content, String owner, String ownerName, String ownerId) {}
}
