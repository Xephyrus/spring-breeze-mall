package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.MemberGroup;
import cn.breeze.modules.member.mapper.MemberGroupMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 会员分组数据访问。
 *
 * <p>分组是后台维护的小字典表，全量查询是有意为之。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class MemberGroupRepository {

    private final MemberGroupMapper memberGroupMapper;

    /**
     * 查询全部分组。
     *
     * @return 分组列表
     */
    public List<MemberGroup> listAll() {
        return memberGroupMapper.selectList(null);
    }

    /**
     * 分页查询分组。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    public IPage<MemberGroup> page(IPage<MemberGroup> page) {
        return memberGroupMapper.selectPage(page, null);
    }

    /**
     * 按主键查询分组。
     *
     * @param id 主键
     * @return 分组（不存在时为空）
     */
    public Optional<MemberGroup> findById(String id) {
        return Optional.ofNullable(memberGroupMapper.selectById(id));
    }

    /**
     * 新增分组。
     *
     * @param memberGroup 分组
     * @return 是否成功
     */
    public boolean insert(MemberGroup memberGroup) {
        return memberGroupMapper.insert(memberGroup) > 0;
    }

    /**
     * 按主键更新分组。
     *
     * @param memberGroup 分组
     * @return 是否成功
     */
    public boolean updateById(MemberGroup memberGroup) {
        return memberGroupMapper.updateById(memberGroup) > 0;
    }

    /**
     * 按主键删除分组。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return memberGroupMapper.deleteById(id) > 0;
    }
}
