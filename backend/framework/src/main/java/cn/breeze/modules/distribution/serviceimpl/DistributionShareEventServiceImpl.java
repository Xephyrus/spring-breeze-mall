package cn.breeze.modules.distribution.serviceimpl;

import cn.breeze.common.utils.DateUtil;
import cn.breeze.common.utils.Ids;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.distribution.entity.dos.DistributionShareEvent;
import cn.breeze.modules.distribution.entity.dos.DistributionVisitEvent;
import cn.breeze.modules.distribution.entity.dto.DistributionShareEventDTO;
import cn.breeze.modules.distribution.mapper.DistributionVisitEventMapper;
import cn.breeze.modules.distribution.service.DistributionShareEventService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 分销商品分享行为记录服务实现
 *
 * @author pikachu
 */
@Service
@RequiredArgsConstructor
public class DistributionShareEventServiceImpl implements DistributionShareEventService {

    private final DistributionVisitEventMapper visitEventMapper;

    private final cn.breeze.modules.distribution.repository.DistributionShareEventRepository
            distributionShareEventRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordShare(DistributionShareEventDTO dto) {
        String eventId = Strings.isNotBlank(dto.getEventId()) ? dto.getEventId() : dto.getShareId();
        if (Strings.isBlank(eventId)) {
            return;
        }
        // eventId 幂等：已存在则跳过
        if (distributionShareEventRepository.existsByEventId(eventId)) {
            return;
        }
        DistributionShareEvent event = new DistributionShareEvent();
        event.setEventId(eventId);
        event.setShareId(Strings.isNotBlank(dto.getShareId()) ? dto.getShareId() : eventId);
        event.setDistributionId(dto.getDistributionId());
        event.setGoodsId(dto.getGoodsId());
        event.setSkuId(dto.getSkuId());
        event.setChannel(dto.getChannel());
        event.setTriggerPage(dto.getTriggerPage());
        event.setShareButtonType(dto.getShareButtonType());
        event.setShareTime(new Date());
        distributionShareEventRepository.insert(event);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String recordGoodsShare(
            String distributionId,
            String goodsId,
            String skuId,
            String channel,
            String triggerPage,
            String shareButtonType) {
        if (Strings.hasBlank(distributionId, goodsId, skuId)) {
            return null;
        }
        String shareId = Ids.simpleUUID();
        DistributionShareEvent event = new DistributionShareEvent();
        event.setEventId(shareId);
        event.setShareId(shareId);
        event.setDistributionId(distributionId);
        event.setGoodsId(goodsId);
        event.setSkuId(skuId);
        event.setChannel(Strings.blankToDefault(channel, "WECHAT_MINI_PROGRAM"));
        event.setTriggerPage(triggerPage);
        event.setShareButtonType(shareButtonType);
        event.setShareTime(new Date());
        distributionShareEventRepository.insert(event);
        return shareId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordGoodsVisit(
            String distributionId, String goodsId, String skuId, String shareId, String visitorId, String memberId) {
        if (Strings.hasBlank(distributionId, goodsId, skuId, visitorId)) {
            return;
        }
        // 同一访客、同一分销员、同一商品、同一天仅记一条访问
        String eventId = visitorId + ":" + distributionId + ":" + goodsId + ":" + DateUtil.formatDate(new Date());
        long exists = visitEventMapper.selectCount(
                new LambdaQueryWrapper<DistributionVisitEvent>().eq(DistributionVisitEvent::getEventId, eventId));
        if (exists > 0) {
            return;
        }
        DistributionVisitEvent event = new DistributionVisitEvent();
        event.setEventId(eventId);
        event.setShareId(Strings.blankToDefault(shareId, distributionId));
        event.setDistributionId(distributionId);
        event.setGoodsId(goodsId);
        event.setVisitorId(visitorId);
        event.setMemberId(memberId);
        event.setVisitTime(new Date());
        visitEventMapper.insert(event);
    }
}
