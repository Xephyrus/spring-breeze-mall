package cn.breeze.modules.member.mapper;

import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.vo.MemberPointsStatisticsVO;
import cn.breeze.modules.member.entity.vo.MemberVO;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 客户数据处理层
 *
 * @author Bulbasaur
 * @since 2020-02-25 14:10:16
 */
public interface MemberMapper extends BaseMapper<Member> {

    /**
     * 积分变动前读取并锁定会员行，锁随调用方事务释放，避免并发积分变动覆盖余额。
     *
     * @param id breeze_member主键
     * @return 当前会员，不存在时为null
     */
    @Select("SELECT * FROM breeze_member WHERE id=#{id} AND delete_flag=0 FOR UPDATE")
    Member lockPointMember(@Param("id") String id);

    /**
     * 分页查询客户信息，关联钱包余额和等级名称，缺少钱包时余额按 0 返回。
     *
     * @param page 分页参数
     * @param queryWrapper 服务端构建的查询条件，关联字段需使用表别名，禁止拼接用户 SQL
     * @return 客户展示信息分页
     */
    @Select(
            "SELECT m.*, COALESCE(mw.member_wallet, 0) AS member_wallet, mg.grade_name AS gradeName FROM breeze_member m LEFT JOIN breeze_member_wallet mw ON m.id = mw.member_id LEFT JOIN breeze_member_grade mg ON m.grade_id = mg.id ${ew.customSqlSegment}")
    IPage<MemberVO> pageByMemberVO(IPage<MemberVO> page, @Param(Constants.WRAPPER) Wrapper<Member> queryWrapper);

    /**
     * 查询指定客户及其钱包余额、等级名称。
     *
     * @param id breeze_member 主键
     * @return 客户信息，不存在时返回 null
     */
    @Select(
            "SELECT m.*, COALESCE(mw.member_wallet, 0) AS member_wallet, mg.grade_name AS gradeName FROM breeze_member m LEFT JOIN breeze_member_wallet mw ON m.id = mw.member_id LEFT JOIN breeze_member_grade mg ON m.grade_id = mg.id WHERE m.id = #{id}")
    MemberVO getMemberVOById(@Param("id") String id);

    /**
     * 汇总所有客户累计积分 total_point 和剩余积分 point，不额外过滤客户状态。
     *
     * @return 积分统计，空表的 SUM 结果可能为 null
     */
    @Select("SELECT SUM( total_point ) AS totalPoint,SUM( point ) AS unUsedPoint FROM breeze_member")
    MemberPointsStatisticsVO queryMemberPointsStatistics();

    /**
     * 分页查询回收站中的客户。
     * <p>
     * Member 没有 @TableLogic，普通 Wrapper 查询不会自动带删除条件，
     * 这里显式限定 delete_flag = 1，保证回收站只出现已软删除的数据。
     *
     * @param page   分页参数
     * @param mobile 手机号，模糊匹配，可为空
     * @return 已删除客户分页
     */
    @Select("<script>SELECT * FROM breeze_member WHERE delete_flag = 1"
            + "<if test=\"mobile != null and mobile != ''\"> AND mobile LIKE CONCAT('%', #{mobile}, '%')</if>"
            + " ORDER BY update_time DESC, create_time DESC</script>")
    IPage<Member> pageDeletedMember(IPage<Member> page, @Param("mobile") String mobile);

    /**
     * 恢复回收站客户，只把删除标志置回未删除。
     * <p>
     * 用显式 SQL 而不是 removeById/updateById，避免以后接入全局逻辑删除时
     * 语句被框架追加 delete_flag 条件，导致恢复永远命中 0 行。
     *
     * @param id 客户ID
     * @return 受影响行数，0 表示该客户不在回收站
     */
    @Update("UPDATE breeze_member SET delete_flag = 0, update_time = NOW() WHERE id = #{id} AND delete_flag = 1")
    int restoreDeletedMember(@Param("id") String id);

    /**
     * 物理删除回收站客户。
     * <p>
     * 显式 DELETE 不依赖逻辑删除配置，保证「彻底删除」在任何配置下都是真删除。
     *
     * @param id 客户ID
     * @return 受影响行数，0 表示该客户不在回收站
     */
    @Delete("DELETE FROM breeze_member WHERE id = #{id} AND delete_flag = 1")
    int purgeDeletedMember(@Param("id") String id);
}
