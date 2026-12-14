package cn.breeze.modules.promotion.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dos.BargainActivity;
import cn.breeze.modules.promotion.entity.dos.BargainActivityGoods;
import cn.breeze.modules.promotion.entity.dos.BargainActivityLog;
import cn.breeze.modules.promotion.entity.dto.BargainActivityDTO;
import cn.breeze.modules.promotion.entity.dto.search.BargainActivityLogQuery;
import cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum;
import cn.breeze.modules.promotion.mapper.BargainActivityMapper;
import cn.breeze.modules.promotion.service.BargainActivityGoodsService;
import cn.breeze.modules.promotion.service.BargainActivityLogService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

/**
 * 砍价活动日志业务层实现
 * 参与记录仅通过存储层读取，避免日志服务反向依赖调用它的砍价参与服务。
 *
 * @author qiuqiu
 * @date 2021/7/1
 */
@Service
@RequiredArgsConstructor
public class BargainActivityLogServiceImpl implements BargainActivityLogService {

    private final BargainActivityGoodsService bargainActivityGoodsService;
    private final BargainActivityMapper bargainActivityMapper;

    private final cn.breeze.modules.promotion.repository.BargainActivityLogRepository bargainActivityLogRepository;

    @Override
    public BargainActivityLog getByActivityAndMember(String activityId, String memberId) {
        return bargainActivityLogRepository
                .findByActivityAndMember(activityId, memberId)
                .orElse(null);
    }

    @Override
    public boolean save(BargainActivityLog log) {
        return bargainActivityLogRepository.insert(log);
    }

    @Override
    public IPage<BargainActivityLog> getForPage(BargainActivityLogQuery bargainActivityLogQuery, PageVO pageVO) {
        QueryWrapper<BargainActivityLog> queryWrapper = bargainActivityLogQuery.wrapper();
        return bargainActivityLogRepository.pageMatching(PageUtil.initPage(pageVO), queryWrapper);
    }

    /**
     * 校验当前用户未重复参与、商品活动已开始且参与记录存在后保存砍价日志。
     * 参与记录查询沿用逻辑删除规则；唯一键冲突转换为重复参与提示，事务沿用调用方。
     *
     * @param bargainActivityDTO 本次砍价金额、剩余金额和参与者信息
     * @return 保存成功的砍价日志
     * @throws ServiceException 重复参与、活动未开始或已结束、参与记录缺失或保存失败时抛出
     */
    @Override
    public BargainActivityLog addBargainActivityLog(BargainActivityDTO bargainActivityDTO) {
        // 校验当前客户是否已经参与过此次砍价
        LambdaQueryWrapper<BargainActivityLog> queryWrapper = new LambdaQueryWrapper<BargainActivityLog>();
        queryWrapper.eq(
                bargainActivityDTO.getBargainActivityId() != null,
                BargainActivityLog::getBargainActivityId,
                bargainActivityDTO.getBargainActivityId());
        queryWrapper.eq(
                BargainActivityLog::getBargainMemberId,
                UserContext.getCurrentUser().getId());
        long count = bargainActivityLogRepository.countMatching(queryWrapper);
        if (count > 0) {
            throw new ServiceException(ResultCode.BARGAIN_ACTIVITY_LOG_MEMBER_ERROR);
        }
        // 校验当前砍价商品是否有效
        BargainActivityGoods bargainActivityGoods =
                bargainActivityGoodsService.getById(bargainActivityDTO.getBargainActivityGoodsId());
        // 如果当前活动不为空且还在活动时间内 才可以参与砍价活动
        if (bargainActivityGoods != null
                && bargainActivityGoods.getPromotionStatus().equals(PromotionsStatusEnum.START.name())) {
            // 获取砍价参与者记录
            BargainActivity bargainActivity =
                    bargainActivityMapper.selectById(bargainActivityDTO.getBargainActivityId());
            if (bargainActivity != null) {
                BargainActivityLog bargainActivityLog = new BargainActivityLog();
                bargainActivityLog.setBargainActivityId(bargainActivity.getId());
                PromotionConvertMapper.INSTANCE.copyBargainActivityLog(bargainActivityDTO, bargainActivityLog);
                boolean result;
                try {
                    result = bargainActivityLogRepository.insert(bargainActivityLog);
                } catch (DuplicateKeyException e) {
                    throw new ServiceException(ResultCode.BARGAIN_ACTIVITY_LOG_MEMBER_ERROR);
                }
                if (result) {
                    return bargainActivityLog;
                }
            }
            throw new ServiceException(ResultCode.BARGAIN_ACTIVITY_NOT_FOUND_ERROR);
        }
        throw new ServiceException(ResultCode.PROMOTION_STATUS_END);
    }
}
