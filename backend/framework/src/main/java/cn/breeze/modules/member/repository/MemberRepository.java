package cn.breeze.modules.member.repository;

import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.vo.MemberVO;
import cn.breeze.modules.member.mapper.MemberMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 会员数据访问。
 *
 * <p>会员域的第一个 Repository：先收「按手机号查」「改密码/手机号」「开店标记」这类
 * 被安全、账号两个 support 反复使用的动作。
 *
 * <p>**刻意保留 \`selectOne\` 的多条匹配行为**：按手机号查询在数据异常（同号多条）时
 * 原实现会抛 \`TooManyResultsException\`，这等同于一种隐式的唯一性告警，不能悄悄改成
 * \`selectList + first\`。
 *
 * <p>约定见 {@code cn.breeze.modules.file.repository.FileRepository}。
 *
 * @author Bulbasaur
 * @since 2026-12-09
 */
@Repository
@RequiredArgsConstructor
public class MemberRepository {

    private final MemberMapper memberMapper;

    /**
     * 按手机号精确查会员。
     *
     * <p>多条匹配时沿用 MyBatis-Plus 的 \`TooManyResultsException\`（原实现行为），
     * 不做 \`LIMIT 1\` 兜底——重复手机号应当暴露出来，而不是随机取一条。
     *
     * @param mobile 手机号
     * @return 会员（不存在时为空）
     */
    public Optional<Member> findByMobile(String mobile) {
        return Optional.ofNullable(memberMapper.selectOne(new QueryWrapper<Member>().eq("mobile", mobile)));
    }

    /**
     * 按主键改密码（只写 password 一个字段）。
     *
     * @param memberId 会员主键
     * @param password 已加密的新密码
     * @return 影响行数
     */
    public int updatePassword(String memberId, String password) {
        return memberMapper.update(
                null,
                new LambdaUpdateWrapper<Member>().eq(Member::getId, memberId).set(Member::getPassword, password));
    }

    /**
     * 按手机号改密码（找回密码场景：此时只信任手机号）。
     *
     * @param mobile   手机号
     * @param password 已加密的新密码
     * @return 影响行数
     */
    public int updatePasswordByMobile(String mobile, String password) {
        return memberMapper.update(
                null,
                new LambdaUpdateWrapper<Member>().eq(Member::getMobile, mobile).set(Member::getPassword, password));
    }

    /**
     * 改手机号。
     *
     * @param memberId 会员主键
     * @param mobile   新手机号
     * @return 影响行数
     */
    public int updateMobile(String memberId, String mobile) {
        return memberMapper.update(
                null,
                new LambdaUpdateWrapper<Member>().eq(Member::getId, memberId).set(Member::getMobile, mobile));
    }

    /**
     * 标记会员已开店：只写开店标志与店铺主键，不动其他账号字段。
     *
     * @param memberId 会员主键
     * @param storeId  店铺主键
     * @return 影响行数
     */
    public int markStoreOpened(String memberId, String storeId) {
        return memberMapper.update(
                null,
                new LambdaUpdateWrapper<Member>()
                        .eq(Member::getId, memberId)
                        .set(Member::getHaveStore, true)
                        .set(Member::getStoreId, storeId));
    }

    /**
     * 批量重置密码（管理员批量重置为默认密码）。
     *
     * @param ids      会员主键集合
     * @param password 已加密的默认密码
     * @return 影响行数
     */
    public int resetPasswordByIds(Collection<String> ids, String password) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return memberMapper.update(
                null, new LambdaUpdateWrapper<Member>().in(Member::getId, ids).set(Member::getPassword, password));
    }

    /**
     * 按主键批量查会员（重置密码后清理登录失败记录）。
     *
     * @param ids 会员主键集合
     * @return 会员列表
     */
    public List<Member> listByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return memberMapper.selectByIds(ids);
    }

    /**
     * 统计某等级下的会员数量（删除等级前的占用校验）。
     *
     * @param gradeId 等级主键
     * @return 会员数量
     */
    public long countByGradeId(String gradeId) {
        return memberMapper.selectCount(new LambdaQueryWrapper<Member>().eq(Member::getGradeId, gradeId));
    }

    /**
     * 按主键游标批量取会员（全量扫描用，避免一次性加载）。
     *
     * @param cursor 上次处理到的最大主键，空串表示从头
     * @param limit  单批大小
     * @return 会员列表（按主键升序）
     */
    public List<Member> listAfterId(String cursor, int limit) {
        return memberMapper.selectList(new LambdaQueryWrapper<Member>()
                .gt(Member::getId, cursor)
                .orderByAsc(Member::getId)
                .last("limit " + limit));
    }

    /**
     * 按用户名查会员。
     *
     * @param username 用户名
     * @return 会员（不存在时为空）
     */
    public Optional<Member> findByUsername(String username) {
        return Optional.ofNullable(
                memberMapper.selectOne(new LambdaQueryWrapper<Member>().eq(Member::getUsername, username)));
    }

    /**
     * 按手机号查会员，**多条匹配时返回空而不抛异常**（登录入口用）。
     *
     * <p>与 `findByMobile` 的区别：这里沿用 MyBatis-Plus 的 `selectOne(wrapper, false)`，
     * 数据异常（同号多条）会落到"未找到"分支走注册流程，而不是把 500 抛给用户。
     *
     * @param mobile 手机号
     * @return 会员（不存在或匹配多条时为空）
     */
    public Optional<Member> findByMobileWithoutThrow(String mobile) {
        return Optional.ofNullable(
                memberMapper.selectOne(new LambdaQueryWrapper<Member>().eq(Member::getMobile, mobile), false));
    }

    /**
     * 按「用户名或手机号」查会员（账号密码登录用）。
     *
     * @param account 用户名或手机号
     * @return 会员（不存在或匹配多条时为空）
     */
    public Optional<Member> findByUsernameOrMobile(String account) {
        return Optional.ofNullable(memberMapper.selectOne(
                new LambdaQueryWrapper<Member>()
                        .eq(Member::getUsername, account)
                        .or()
                        .eq(Member::getMobile, account),
                false));
    }

    /**
     * 统计「手机号 = mobilePhone 或 用户名 = userName」的会员数（注册查重）。
     *
     * @param mobilePhone 手机号
     * @param username    用户名
     * @return 命中数量
     */
    public long countByMobileOrUsername(String mobilePhone, String username) {
        return memberMapper.selectCount(new LambdaQueryWrapper<Member>()
                .eq(Member::getMobile, mobilePhone)
                .or()
                .eq(Member::getUsername, username));
    }

    /**
     * 批量启用/禁用会员。
     *
     * @param memberIds 会员主键集合
     * @param disabled  是否禁用
     * @return 影响行数
     */
    public int updateDisabledByIds(Collection<String> memberIds, boolean disabled) {
        if (memberIds == null || memberIds.isEmpty()) {
            return 0;
        }
        return memberMapper.update(
                null,
                new LambdaUpdateWrapper<Member>().in(Member::getId, memberIds).set(Member::getDisabled, disabled));
    }

    /**
     * 更新最后登录时间。
     *
     * @param memberId 会员主键
     * @param loginAt  登录时间
     * @return 影响行数
     */
    public int updateLastLoginDate(String memberId, java.util.Date loginAt) {
        return memberMapper.update(
                null,
                new LambdaUpdateWrapper<Member>().eq(Member::getId, memberId).set(Member::getLastLoginDate, loginAt));
    }

    /**
     * 按主键查会员并加行锁（{@code SELECT ... FOR UPDATE}）。
     *
     * <p>只用于「读-改-加经验/等级」这类需要串行化的路径；调用方必须处于事务中，
     * 否则锁会在语句结束时立刻释放，等于没加。
     *
     * @param memberId 会员主键
     * @return 会员（不存在时为空）
     */
    public Optional<Member> findByIdForUpdate(String memberId) {
        return Optional.ofNullable(memberMapper.selectOne(
                new QueryWrapper<Member>().eq("id", memberId).last("FOR UPDATE")));
    }

    /**
     * 原子累加经验值：{@code experience = IFNULL(experience,0) + delta}。
     *
     * <p>用 SQL 自增而不是「读出来 + 用新值覆盖」，避免并发发放时丢失更新。
     *
     * @param memberId 会员主键
     * @param delta    增量（可为负）
     * @return 影响行数
     */
    public int addExperience(String memberId, double delta) {
        return memberMapper.update(
                null,
                new LambdaUpdateWrapper<Member>()
                        .eq(Member::getId, memberId)
                        .setSql("experience = IFNULL(experience,0) + " + delta));
    }
    /**
     * 按手机号模糊匹配查会员主键（后台按手机号筛分销员/客户时用）。
     *
     * @param mobile 手机号片段
     * @return 会员主键列表
     */
    public List<String> listIdsByMobileLike(String mobile) {
        return memberMapper
                .selectList(
                        new LambdaQueryWrapper<Member>().select(Member::getId).like(Member::getMobile, mobile))
                .stream()
                .map(Member::getId)
                .toList();
    }

    /**
     * 按手机号取一条会员（不因重复号码报错）。
     *
     * <p>与 `findByMobile` 的区别：这里用 `limit 1` 容忍脏数据。
     * 只用于「按手机号找邀请人」这类**兜底解析**场景；校验手机号是否唯一时必须用 `findByMobile`。
     *
     * @param mobile 手机号
     * @return 会员（不存在时为空）
     */
    public Optional<Member> findFirstByMobile(String mobile) {
        return Optional.ofNullable(memberMapper.selectOne(
                new LambdaQueryWrapper<Member>().eq(Member::getMobile, mobile).last("limit 1")));
    }

    /**
     * 按主键查询会员。
     *
     * @param id 主键
     * @return 会员（不存在时为空）
     */
    public Optional<Member> findById(String id) {
        return Optional.ofNullable(memberMapper.selectById(id));
    }

    /**
     * 新增会员。
     *
     * @param member 会员
     * @return 是否成功
     */
    public boolean insert(Member member) {
        return memberMapper.insert(member) > 0;
    }

    /**
     * 按主键更新会员。
     *
     * @param member 会员
     * @return 是否成功
     */
    public boolean updateById(Member member) {
        return memberMapper.updateById(member) > 0;
    }

    /**
     * 按条件查询会员列表。
     *
     * @param wrapper 查询条件
     * @return 会员列表
     */
    public List<Member> listMatching(Wrapper<Member> wrapper) {
        return memberMapper.selectList(wrapper);
    }

    /**
     * 会员分页（条件由调用方构造）。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<Member> pageMatching(IPage<Member> page, Wrapper<Member> wrapper) {
        return memberMapper.selectPage(page, wrapper);
    }

    /**
     * 按条件查单条会员（多条时抛异常，与 {@code selectOne(wrapper)} 一致）。
     *
     * @param wrapper 查询条件
     * @return 会员（不存在时为空）
     */
    public Optional<Member> findOneMatching(Wrapper<Member> wrapper) {
        return Optional.ofNullable(memberMapper.selectOne(wrapper));
    }

    /**
     * 回收站会员分页（只查 delete_flag = 1）。
     *
     * @param page   分页参数
     * @param mobile 手机号，模糊匹配，可为空
     * @return 分页结果
     */
    public IPage<Member> pageDeletedMember(IPage<Member> page, String mobile) {
        return memberMapper.pageDeletedMember(page, mobile);
    }

    /**
     * 恢复回收站会员（只有 delete_flag = 1 的记录能被恢复）。
     *
     * @param id 会员主键
     * @return 是否成功
     */
    public boolean restoreDeletedMember(String id) {
        return memberMapper.restoreDeletedMember(id) > 0;
    }

    /**
     * 彻底删除回收站会员（只有 delete_flag = 1 的记录能被删除）。
     *
     * @param id 会员主键
     * @return 是否成功
     */
    public boolean purgeDeletedMember(String id) {
        return memberMapper.purgeDeletedMember(id) > 0;
    }

    /**
     * 加行锁查询会员（积分增减前串行化）。
     *
     * @param memberId 会员主键
     * @return 会员（不存在时为空）
     */
    public Optional<Member> lockPointMember(String memberId) {
        return Optional.ofNullable(memberMapper.lockPointMember(memberId));
    }

    /**
     * 查会员管理端 VO（含钱包余额与等级名）。
     *
     * @param id 会员主键
     * @return 会员 VO（不存在时为空）
     */
    public Optional<MemberVO> findMemberVOById(String id) {
        return Optional.ofNullable(memberMapper.getMemberVOById(id));
    }
}
