package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.MemberNoticeSenter;
import cn.breeze.modules.member.mapper.MemberNoticeSenterMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 会员消息发送记录数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class MemberNoticeSenterRepository {

    private final MemberNoticeSenterMapper memberNoticeSenterMapper;

    /**
     * 消息发送记录分页。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<MemberNoticeSenter> pageMatching(
            IPage<MemberNoticeSenter> page,
            com.baomidou.mybatisplus.core.conditions.Wrapper<MemberNoticeSenter> wrapper) {
        return memberNoticeSenterMapper.selectPage(page, wrapper);
    }

    /**
     * 按主键查询消息发送记录。
     *
     * @param id 主键
     * @return 消息发送记录（不存在时为空）
     */
    public java.util.Optional<MemberNoticeSenter> findById(String id) {
        return java.util.Optional.ofNullable(memberNoticeSenterMapper.selectById(id));
    }

    /**
     * 查询全部消息发送记录。
     *
     * @return 消息发送记录列表
     */
    public java.util.List<MemberNoticeSenter> listAll() {
        return memberNoticeSenterMapper.selectList(null);
    }

    /**
     * 新增或更新消息发送记录（主键已存在则更新，否则新增）。
     *
     * @param senter 消息发送记录
     * @return 是否成功
     */
    public boolean saveOrUpdate(MemberNoticeSenter senter) {
        if (senter.getId() != null && memberNoticeSenterMapper.selectById(senter.getId()) != null) {
            return memberNoticeSenterMapper.updateById(senter) > 0;
        }
        return memberNoticeSenterMapper.insert(senter) > 0;
    }

    /**
     * 按主键批量删除消息发送记录。
     *
     * @param ids 主键集合
     * @return 是否删除了至少一行
     */
    public boolean removeByIds(java.util.Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        return memberNoticeSenterMapper.deleteByIds(ids) > 0;
    }
}
