package cn.breeze.modules.member.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.member.entity.dos.Clerk;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.dto.ClerkAddDTO;
import cn.breeze.modules.member.entity.dto.ClerkEditDTO;
import cn.breeze.modules.member.entity.dto.ClerkQueryDTO;
import cn.breeze.modules.member.entity.vo.ClerkVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

/**
 * 店员业务层
 *
 * @author wget
 * @title: ClerkService
 * @projectName breeze
 * @date 2021/12/28 7:42 下午
 */
public interface ClerkService {

    /**
     * 按会员查店员（一个会员在一个店铺最多一个店员身份）。
     *
     * @param memberId 会员 ID
     * @return 店员，不存在时返回 null
     */
    Clerk getByMemberId(String memberId);

    /**
     * 按主键查询店员。
     *
     * @param id 主键
     * @return 店员，不存在时返回 null
     */
    Clerk getById(String id);

    /**
     * 批量新增店员（开店时为店主建档）。
     *
     * @param clerks 店员列表
     * @return 是否全部成功
     */
    boolean saveBatch(java.util.List<Clerk> clerks);

    /**
     * 店员查询
     *
     * @param page
     * @param clerkQueryDTO
     * @return
     */
    IPage<ClerkVO> clerkForPage(PageVO page, ClerkQueryDTO clerkQueryDTO);

    /**
     * 管理端按店铺id查询店员分页
     *
     * @param page
     * @param clerkQueryDTO 查询参数，storeId 必填
     * @return
     */
    IPage<ClerkVO> clerkForPageByStore(PageVO page, ClerkQueryDTO clerkQueryDTO);

    /**
     * 查询店员详细
     *
     * @param id 店员id
     * @return
     */
    ClerkVO get(String id);

    /**
     * 修改店员信息
     *
     * @param clerkEditDTO 店员
     * @return
     */
    Clerk updateClerk(ClerkEditDTO clerkEditDTO);

    /**
     * 保存店员
     *
     * @param clerkAddDTO 店员
     * @return
     */
    Clerk saveClerk(ClerkAddDTO clerkAddDTO);

    /**
     * 根据客户id获取店员信息
     *
     * @param memberId 客户id
     * @return
     */
    Clerk getClerkByMemberId(String memberId);

    /**
     * 重置店员密码
     *
     * @param ids 店员ids
     */
    void resetPassword(List<String> ids);

    /**
     * 删除店员
     *
     * @param ids 店员ids
     */
    void deleteClerk(List<String> ids);

    /**
     * 检测客户有效性
     *
     * @param mobile 手机号码
     * @return
     */
    Member checkClerk(String mobile);

    /**
     * 店员状态操作
     *
     * @param id     店员id
     * @param status 状态
     */
    void disable(String id, Boolean status);
}
