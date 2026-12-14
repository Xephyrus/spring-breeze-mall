package cn.breeze.modules.live.serviceimpl;

import cn.breeze.modules.live.entity.dos.LiveMessage;
import cn.breeze.modules.live.entity.dto.LiveMessageSearchDTO;
import cn.breeze.modules.live.repository.LiveRelationRepository;
import cn.breeze.modules.live.service.LiveMessageService;
import cn.breeze.modules.live.util.TencentLiveUtil;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author chc
 * @since 2022/6/2114:46
 */
@Service
@RequiredArgsConstructor
public class LiveMessageServiceImpl implements LiveMessageService {

    private final TencentLiveUtil tencentLiveUtil;

    private final LiveRelationRepository liveRelationRepository;

    @Override
    public IPage<LiveMessage> queryMessagePage(LiveMessageSearchDTO liveMessageSearchDTO) {
        return liveRelationRepository.pageMessages(PageUtil.initPage(liveMessageSearchDTO), liveMessageSearchDTO);
    }

    @Override
    public boolean save(LiveMessage liveMessage) {
        return liveRelationRepository.insertMessage(liveMessage);
    }

    @Override
    public boolean updateById(LiveMessage liveMessage) {
        return liveRelationRepository.updateMessage(liveMessage);
    }

    @Override
    public LiveMessage getById(String id) {
        return liveRelationRepository.findMessageById(id).orElse(null);
    }

    @Override
    public boolean removeByUserId(String liveId, String userId) {
        tencentLiveUtil.removeUserAllMessage(userId, liveId);
        return liveRelationRepository.deleteMessagesByRoomAndUser(liveId, userId) > 0;
    }
}
