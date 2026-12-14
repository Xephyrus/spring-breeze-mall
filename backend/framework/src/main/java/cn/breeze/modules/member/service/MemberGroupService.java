package cn.breeze.modules.member.service;

import cn.breeze.modules.member.entity.dos.MemberGroup;

public interface MemberGroupService {

    /**
     * 查询全部分组。
     *
     * @return 分组列表
     */
    java.util.List<MemberGroup> list();

    /**
     * 分页查询分组。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    com.baomidou.mybatisplus.core.metadata.IPage<MemberGroup> page(
            com.baomidou.mybatisplus.core.metadata.IPage<MemberGroup> page);

    /**
     * 按主键查询分组。
     *
     * @param id 主键
     * @return 分组，不存在时返回 null
     */
    MemberGroup getById(String id);

    /**
     * 新增分组。
     *
     * @param memberGroup 分组
     * @return 是否成功
     */
    boolean save(MemberGroup memberGroup);

    /**
     * 按主键更新分组。
     *
     * @param memberGroup 分组
     * @return 是否成功
     */
    boolean updateById(MemberGroup memberGroup);

    /**
     * 按主键删除分组。
     *
     * @param id 主键
     * @return 是否成功
     */
    boolean removeById(String id);
}
