package cn.breeze.modules.member.convert;

import cn.breeze.modules.member.entity.dos.Clerk;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.dos.MemberAddress;
import cn.breeze.modules.member.entity.dos.MemberBenefit;
import cn.breeze.modules.member.entity.dos.MemberEvaluation;
import cn.breeze.modules.member.entity.dos.MemberExperienceLog;
import cn.breeze.modules.member.entity.dos.MemberGrade;
import cn.breeze.modules.member.entity.dos.MemberGroup;
import cn.breeze.modules.member.entity.dos.MemberGroupUser;
import cn.breeze.modules.member.entity.dos.MemberNotice;
import cn.breeze.modules.member.entity.dos.MemberNoticeLog;
import cn.breeze.modules.member.entity.dos.MemberNoticeSenter;
import cn.breeze.modules.member.entity.dos.MemberPointsHistory;
import cn.breeze.modules.member.entity.dos.MemberReceipt;
import cn.breeze.modules.member.entity.dos.MemberSign;
import cn.breeze.modules.member.entity.dos.StoreDepartment;
import cn.breeze.modules.member.entity.dos.StoreMenu;
import cn.breeze.modules.member.entity.dos.StoreMenuRole;
import cn.breeze.modules.member.entity.dos.StoreRole;
import cn.breeze.modules.member.entity.dto.ManagerMemberEditDTO;
import cn.breeze.modules.member.entity.dto.MemberAddressSaveDTO;
import cn.breeze.modules.member.entity.dto.MemberEditDTO;
import cn.breeze.modules.member.entity.dto.MemberEvaluationDTO;
import cn.breeze.modules.member.entity.vo.ClerkVO;
import cn.breeze.modules.member.entity.vo.ImUserDetailVO;
import cn.breeze.modules.member.entity.vo.MemberAddressVO;
import cn.breeze.modules.member.entity.vo.MemberBenefitVO;
import cn.breeze.modules.member.entity.vo.MemberEvaluationVO;
import cn.breeze.modules.member.entity.vo.MemberExperienceLogVO;
import cn.breeze.modules.member.entity.vo.MemberGradeVO;
import cn.breeze.modules.member.entity.vo.MemberGroupUserVO;
import cn.breeze.modules.member.entity.vo.MemberGroupVO;
import cn.breeze.modules.member.entity.vo.MemberNoticeLogVO;
import cn.breeze.modules.member.entity.vo.MemberNoticeSenterVO;
import cn.breeze.modules.member.entity.vo.MemberNoticeVO;
import cn.breeze.modules.member.entity.vo.MemberPointsHistoryVO;
import cn.breeze.modules.member.entity.vo.MemberReceiptAddVO;
import cn.breeze.modules.member.entity.vo.MemberSignVO;
import cn.breeze.modules.member.entity.vo.MemberStatisticsDataVO;
import cn.breeze.modules.member.entity.vo.MemberVO;
import cn.breeze.modules.member.entity.vo.MemberWithdrawApplyVO;
import cn.breeze.modules.member.entity.vo.StoreDepartmentVO;
import cn.breeze.modules.member.entity.vo.StoreMenuRoleVO;
import cn.breeze.modules.member.entity.vo.StoreMenuVO;
import cn.breeze.modules.member.entity.vo.StoreRoleVO;
import cn.breeze.modules.statistics.entity.dos.MemberStatisticsData;
import cn.breeze.modules.wallet.entity.dos.MemberWithdrawApply;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 会员域转换：实体 ↔ VO/DTO。
 *
 * <p>替代原来的 {@code BeanUtil/BeanUtils.copyProperties} 反射拷贝。
 * 局部更新场景（DTO 只带部分字段）保留未映射字段，故显式声明
 * {@code unmappedTargetPolicy = IGNORE}。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MemberConvertMapper {

    /** 静态实例 */
    MemberConvertMapper INSTANCE = Mappers.getMapper(MemberConvertMapper.class);

    /**
     * 店员 → 店员视图。
     *
     * @param clerk  店员
     * @param target 目标视图
     */
    void copyClerk(Clerk clerk, @MappingTarget ClerkVO target);

    /**
     * 会员 → IM 用户详情。
     *
     * @param member 会员
     * @param target 目标视图
     */
    void copyImUserDetail(Member member, @MappingTarget ImUserDetailVO target);

    /**
     * 会员 → 会员视图。
     *
     * @param member 会员
     * @param target 目标视图
     */
    void copyMember(Member member, @MappingTarget MemberVO target);

    /**
     * 评价 → 评价视图。
     *
     * @param evaluation 评价
     * @param target     目标视图
     */
    void copyEvaluation(MemberEvaluation evaluation, @MappingTarget MemberEvaluationVO target);

    /**
     * 会员评价实体 → 视图。
     *
     * @param evaluation 评价实体
     * @return 评价视图
     */
    MemberEvaluationVO toMemberEvaluationVO(MemberEvaluation evaluation);

    /**
     * 部门 → 部门视图。
     *
     * @param department 部门
     * @param target     目标视图
     */
    void copyStoreDepartment(StoreDepartment department, @MappingTarget StoreDepartmentVO target);

    /**
     * 菜单 → 菜单视图。
     *
     * @param menu   菜单
     * @param target 目标视图
     */
    void copyStoreMenu(StoreMenu menu, @MappingTarget StoreMenuVO target);

    /**
     * 发票参数 → 发票实体。
     *
     * @param vo     发票参数
     * @param target 目标实体
     */
    void applyReceipt(MemberReceiptAddVO vo, @MappingTarget MemberReceipt target);

    /**
     * 会员编辑参数 → 会员。
     *
     * @param dto    编辑参数
     * @param target 目标会员
     */
    void applyMemberEdit(MemberEditDTO dto, @MappingTarget Member target);

    /**
     * 管理端会员编辑参数 → 会员。
     *
     * @param dto    编辑参数
     * @param target 目标会员
     */
    void applyManagerEdit(ManagerMemberEditDTO dto, @MappingTarget Member target);

    /**
     * 评价参数 → 评价实体（其余字段由装配器显式赋值）。
     *
     * @param dto    评价参数
     * @param target 目标实体
     */
    void applyEvaluation(MemberEvaluationDTO dto, @MappingTarget MemberEvaluation target);
    /**
     * 会员实体 → 会员视图（对外接口出参，不含密码等敏感字段）。
     *
     * @param member 会员
     * @return 会员视图
     */
    MemberVO toMemberVO(Member member);
    /**
     * 收货地址实体 → 地址视图。
     *
     * @param address 地址实体
     * @return 地址视图
     */
    MemberAddressVO toAddressVO(MemberAddress address);

    /**
     * 地址保存参数 → 地址实体（memberId 由调用方决定）。
     *
     * @param dto 保存参数
     * @return 地址实体
     */
    MemberAddress toAddressEntity(MemberAddressSaveDTO dto);
    /**
     * 部门视图 → 部门实体（构建树时复用原有构造器）。
     *
     * @param vo 部门视图
     * @return 部门实体
     */
    StoreDepartment toStoreDepartment(StoreDepartmentVO vo);
    /**
     * 会员通知记录 → 视图。
     *
     * @param log 通知记录
     * @return 通知记录视图
     */
    MemberNoticeLogVO toMemberNoticeLogVO(MemberNoticeLog log);

    /**
     * 会员通知发送 → 视图。
     *
     * @param senter 通知发送
     * @return 通知发送视图
     */
    MemberNoticeSenterVO toMemberNoticeSenterVO(MemberNoticeSenter senter);
    /**
     * 部门实体 → 部门视图。
     *
     * @param department 部门实体
     * @return 部门视图
     */
    StoreDepartmentVO toStoreDepartmentVO(StoreDepartment department);
    /**
     * 店铺菜单实体 → 视图。
     *
     * @param menu 菜单实体
     * @return 菜单视图
     */
    StoreMenuVO toStoreMenuVO(StoreMenu menu);
    /**
     * 店铺角色实体 → 视图。
     *
     * @param role 角色实体
     * @return 角色视图
     */
    StoreRoleVO toStoreRoleVO(StoreRole role);
    /**
     * 会员权益实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    MemberBenefitVO toMemberBenefitVO(MemberBenefit entity);

    /**
     * 会员分组实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    MemberGroupVO toMemberGroupVO(MemberGroup entity);

    /**
     * 会员通知实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    MemberNoticeVO toMemberNoticeVO(MemberNotice entity);

    /**
     * 提现申请实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    MemberWithdrawApplyVO toMemberWithdrawApplyVO(MemberWithdrawApply entity);

    /**
     * 会员签到实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    MemberSignVO toMemberSignVO(MemberSign entity);

    /**
     * 经验值流水实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    MemberExperienceLogVO toMemberExperienceLogVO(MemberExperienceLog entity);

    /**
     * 分组成员实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    MemberGroupUserVO toMemberGroupUserVO(MemberGroupUser entity);

    /**
     * 会员统计实体 → 视图。
     *
     * @param entity 实体
     * @return 视图
     */
    MemberStatisticsDataVO toMemberStatisticsDataVO(MemberStatisticsData entity);
    /**
     * 会员等级实体 → 视图。
     *
     * @param entity 等级实体
     * @return 等级视图
     */
    MemberGradeVO toMemberGradeVO(MemberGrade entity);
    /**
     * 积分历史实体 → 视图。
     *
     * @param entity 积分历史
     * @return 视图
     */
    MemberPointsHistoryVO toMemberPointsHistoryVO(MemberPointsHistory entity);
    /**
     * 店员实体 → 视图。
     *
     * @param clerk 店员
     * @return 视图
     */
    ClerkVO toClerkVO(Clerk clerk);
    /**
     * 店铺角色菜单关联 → 视图。
     *
     * @param smr 关联
     * @return 视图
     */
    StoreMenuRoleVO toStoreMenuRoleVO(StoreMenuRole smr);
}
