package cn.breeze.modules.member.service;

import cn.breeze.modules.member.entity.dos.MemberNotice;
import java.util.List;

/**
 * 客户站内信业务层
 *
 * @author Chopper
 * @since 2020/11/17 3:44 下午
 */
public interface MemberNoticeService {

    /**
     * 按主键查询站内信。
     *
     * @param id 主键
     * @return 站内信，不存在时返回 null
     */
    MemberNotice getById(String id);

    /**
     * 分页查询站内信。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    com.baomidou.mybatisplus.core.metadata.IPage<MemberNotice> page(
            com.baomidou.mybatisplus.core.metadata.IPage<MemberNotice> page);

    /**
     * 批量新增站内信。
     *
     * @param notices 站内信列表
     * @return 是否全部成功
     */
    boolean saveBatch(java.util.List<MemberNotice> notices);

    /**
     * 按主键集合批量删除站内信。
     *
     * @param ids 主键集合
     * @return 是否成功
     */
    boolean removeByIds(java.util.List<String> ids);

    /**
     * 批量标记站内信已读
     *
     * @param ids 站内信ID列表
     * @return 是否更新成功
     */
    boolean read(List<String> ids);

    /**
     * 标记指定会员的全部站内信已读
     *
     * @param memberId 会员ID
     * @return 是否更新成功
     */
    boolean readAll(String memberId);

    /**
     * 删除指定会员的全部站内信
     *
     * @param memberId 会员ID
     * @return 是否删除成功
     */
    boolean removeAll(String memberId);
}
