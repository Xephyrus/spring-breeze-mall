package cn.lili.modules.live.serviceimpl;

import cn.lili.modules.live.entity.dos.LiveMessage;
import cn.lili.modules.live.entity.dto.LiveMessageSearchDTO;
import cn.lili.modules.live.mapper.LiveMessageMapper;
import cn.lili.modules.live.repository.LiveRelationRepository;
import cn.lili.modules.live.service.LiveMessageService;
import cn.lili.modules.live.util.TencentLiveUtil;
import cn.lili.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author chc
 * @since 2022/6/2114:46
 */
@Service
@RequiredArgsConstructor
public class LiveMessageServiceImpl extends ServiceImpl<LiveMessageMapper, LiveMessage> implements LiveMessageService {

    private final TencentLiveUtil tencentLiveUtil;

    private final LiveRelationRepository liveRelationRepository;

    @Override
    public IPage<LiveMessage> queryMessagePage(LiveMessageSearchDTO liveMessageSearchDTO) {
        return this.page(PageUtil.initPage(liveMessageSearchDTO), liveMessageSearchDTO.getQueryWrapper());
    }

    @Override
    public boolean removeByUserId(String liveId, String userId) {
        tencentLiveUtil.removeUserAllMessage(userId, liveId);
        return liveRelationRepository.deleteMessagesByRoomAndUser(liveId, userId) > 0;
    }
}
