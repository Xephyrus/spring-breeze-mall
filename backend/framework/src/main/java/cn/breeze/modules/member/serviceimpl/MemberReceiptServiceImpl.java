package cn.breeze.modules.member.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.member.convert.MemberConvertMapper;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.dos.MemberReceipt;
import cn.breeze.modules.member.entity.vo.MemberReceiptAddVO;
import cn.breeze.modules.member.entity.vo.MemberReceiptVO;
import cn.breeze.modules.member.repository.MemberReceiptRepository;
import cn.breeze.modules.member.service.MemberReceiptService;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 客户发票业务层实现
 *
 * @author Chopper
 * @since 2021-03-29 14:10:16
 */
@Service
@RequiredArgsConstructor
public class MemberReceiptServiceImpl implements MemberReceiptService {
    private final MemberService memberService;

    private final MemberReceiptRepository memberReceiptRepository;

    @Override
    public IPage<MemberReceipt> getPage(MemberReceiptVO memberReceiptVO, PageVO pageVO) {
        return memberReceiptRepository.pageMatching(PageUtil.initPage(pageVO), memberReceiptVO.lambdaQueryWrapper());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean addMemberReceipt(MemberReceiptAddVO memberReceiptAddVO, String memberId) {
        // 校验发票抬头是否重复
        List<MemberReceipt> receipts =
                memberReceiptRepository.listByMemberAndTitle(memberId, memberReceiptAddVO.getReceiptTitle());
        if (!receipts.isEmpty()) {
            throw new ServiceException(ResultCode.USER_RECEIPT_REPEAT_ERROR);
        }
        MemberReceipt memberReceipt = new MemberReceipt();
        MemberConvertMapper.INSTANCE.applyReceipt(memberReceiptAddVO, memberReceipt);
        // 根据客户信息查询客户
        Member member = memberService.getById(memberId);
        if (member != null) {
            memberReceipt.setMemberId(memberId);
            memberReceipt.setMemberName(member.getUsername());
            // 设置发票默认
            List<MemberReceipt> list = memberReceiptRepository.listByMemberId(memberId);
            // 如果当前客户只有一个发票则默认为默认发票，反之需要校验参数默认值，做一些处理
            if (list.isEmpty()) {
                memberReceipt.setIsDefault(1);
            } else {
                if (memberReceiptAddVO.getIsDefault().equals(1)) {
                    // 如果参数传递新添加的发票信息为默认，则需要把其他发票置为非默认
                    memberReceiptRepository.clearOtherDefault(memberId, null);
                    // 设置当前发票信息为默认
                    memberReceipt.setIsDefault(memberReceiptAddVO.getIsDefault());
                } else {
                    memberReceiptAddVO.setIsDefault(0);
                }
            }
            return memberReceiptRepository.insert(memberReceipt);
        }
        throw new ServiceException(ResultCode.USER_RECEIPT_NOT_EXIST);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean editMemberReceipt(MemberReceiptAddVO memberReceiptAddVO, String memberId) {
        // 根据客户id查询发票信息
        MemberReceipt memberReceiptDb =
                memberReceiptRepository.findById(memberReceiptAddVO.getId()).orElse(null);
        if (memberReceiptDb != null) {
            // 检验是否有权限修改
            if (!memberReceiptDb.getMemberId().equals(memberId)) {
                throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
            }
            // 校验发票抬头是否重复
            List<MemberReceipt> receipts = memberReceiptRepository.listByMemberAndTitleExcluding(
                    memberId, memberReceiptAddVO.getReceiptTitle(), memberReceiptAddVO.getId());
            if (!receipts.isEmpty()) {
                throw new ServiceException(ResultCode.USER_RECEIPT_REPEAT_ERROR);
            }
            MemberConvertMapper.INSTANCE.applyReceipt(memberReceiptAddVO, memberReceiptDb);
            // 对发票默认进行处理  如果参数传递新添加的发票信息为默认，则需要把其他发票置为非默认
            if (memberReceiptAddVO.getIsDefault().equals(1)) {
                // 排除当前发票：它自己也在这批数据里，不排除会把刚设的默认标记清掉
                memberReceiptRepository.clearOtherDefault(memberId, memberReceiptAddVO.getId());
            }
            return memberReceiptRepository.updateById(memberReceiptDb);
        }
        throw new ServiceException(ResultCode.USER_RECEIPT_NOT_EXIST);
    }

    @Override
    public Boolean deleteMemberReceipt(String id) {
        // 根据客户id查询发票信息
        MemberReceipt memberReceiptDb = memberReceiptRepository.findById(id).orElse(null);
        if (memberReceiptDb != null) {
            // 安全防护：校验待删除发票是否归属于当前登录用户，防止水平越权删除他人发票
            OperationalJudgment.judgment(memberReceiptDb, o -> o.getMemberId(), o -> null);
            // 如果客户发票信息不为空 则逻辑删除此发票信息
            memberReceiptDb.setDeleteFlag(false);
            memberReceiptRepository.updateById(memberReceiptDb);
        }
        return true;
    }
}
