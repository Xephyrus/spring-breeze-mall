package cn.lili.modules.message.serviceimpl;

import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;
import cn.lili.common.security.context.UserContext;
import cn.lili.common.vo.PageVO;
import cn.lili.modules.message.entity.dos.StoreMessage;
import cn.lili.modules.message.entity.vos.StoreMessageQueryVO;
import cn.lili.modules.message.repository.StoreMessageRepository;
import cn.lili.modules.message.service.StoreMessageService;
import cn.lili.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 消息发送业务层实现。
 *
 * <p>不再继承 {@code ServiceImpl}：分页（走 mapper 自定义 SQL）与读写都由
 * {@link StoreMessageRepository} 收口；店铺归属校验留在业务层。
 *
 * @author Chopper
 * @since 2020/11/17 3:48 下午
 */
@Service
@RequiredArgsConstructor
public class StoreMessageServiceImpl implements StoreMessageService {

    private final StoreMessageRepository storeMessageRepository;

    @Override
    public int renameStore(String storeId, String storeName) {
        return storeMessageRepository.renameStore(storeId, storeName);
    }

    @Override
    public StoreMessage getById(String id) {
        return storeMessageRepository.findById(id).orElse(null);
    }

    @Override
    public boolean deleteByMessageId(String messageId) {
        StoreMessage storeMessage = storeMessageRepository.findById(messageId).orElse(null);
        if (storeMessage == null) {
            return false;
        }
        return storeMessageRepository.deleteById(messageId);
    }

    @Override
    public IPage<StoreMessage> getPage(StoreMessageQueryVO storeMessageQueryVO, PageVO pageVO) {
        return storeMessageRepository.pageQuery(PageUtil.initPage(pageVO), storeMessageQueryVO);
    }

    @Override
    public boolean save(List<StoreMessage> messages) {
        return storeMessageRepository.saveBatch(messages);
    }

    @Override
    public boolean editStatus(String status, String id) {
        StoreMessage storeMessage = storeMessageRepository.findById(id).orElse(null);
        if (storeMessage == null) {
            return false;
        }
        // 校验权限
        if (!storeMessage.getStoreId().equals(UserContext.getCurrentUser().getStoreId())) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR.message());
        }
        storeMessage.setStatus(status);
        return storeMessageRepository.updateById(storeMessage);
    }
}
