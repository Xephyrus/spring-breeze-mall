package cn.breeze.modules.wxchannels.serviceimpl;

import cn.breeze.modules.wxchannels.entity.dos.WxChannelOrder;
import cn.breeze.modules.wxchannels.entity.dto.WxChannelOrderSearchParams;
import cn.breeze.modules.wxchannels.repository.WxChannelRepository;
import cn.breeze.modules.wxchannels.service.WxChannelOrderService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 视频号订单业务实现。
 *
 * <p>不再继承 {@code ServiceImpl}：分页与按 id 查询都由 {@link WxChannelRepository} 收口。
 *
 * @author Bulbasaur
 * @since 2026-12-12
 */
@Service
@RequiredArgsConstructor
public class WxChannelOrderServiceImpl implements WxChannelOrderService {

    private final WxChannelRepository wxChannelRepository;

    @Override
    public IPage<WxChannelOrder> page(WxChannelOrderSearchParams params) {
        return wxChannelRepository.pageOrders(
                PageUtil.initPage(params), params.queryWrapper().orderByDesc("create_time"));
    }

    @Override
    public WxChannelOrder getById(String id) {
        return wxChannelRepository.findOrderById(id).orElse(null);
    }
}
