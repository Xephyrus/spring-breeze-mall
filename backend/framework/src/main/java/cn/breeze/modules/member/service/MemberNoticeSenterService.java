package cn.breeze.modules.member.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.member.entity.dos.MemberNoticeSenter;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 客户消息业务层
 *
 * @author Chopper
 * @since 2020/11/17 3:44 下午
 */
public interface MemberNoticeSenterService {

    /**
     * 自定义保存方法
     *
     * @param memberNoticeSenter 客户消息
     * @return 操作状态
     */
    boolean customSave(MemberNoticeSenter memberNoticeSenter);

    /**
     * 客户消息分页查询
     *
     * @param entity 查询实体
     * @param searchVO 查询条件（时间范围等）
     * @param pageVO 分页参数
     * @return 分页结果
     */
    IPage<MemberNoticeSenter> getByPage(MemberNoticeSenter entity, SearchVO searchVO, PageVO pageVO);

    /**
     * 按主键查询消息发送记录。
     *
     * @param id 主键
     * @return 消息发送记录，不存在时返回 null
     */
    MemberNoticeSenter getById(String id);

    /**
     * 查询全部消息发送记录。
     *
     * @return 消息发送记录列表
     */
    java.util.List<MemberNoticeSenter> list();

    /**
     * 按主键批量删除消息发送记录。
     *
     * @param ids 主键集合
     * @return 是否成功
     */
    boolean removeByIds(java.util.Collection<String> ids);
}
