package cn.breeze.modules.wxchannels.serviceimpl;

import cn.breeze.modules.wxchannels.entity.dos.WxChannelRefund;
import cn.breeze.modules.wxchannels.entity.dto.WxChannelRefundSearchParams;
import cn.breeze.modules.wxchannels.repository.WxChannelRepository;
import cn.breeze.modules.wxchannels.service.WxChannelRefundService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 视频号退款单业务实现。
 *
 * <p>不再继承 {@code ServiceImpl}：分页与按 id 查询都由 {@link WxChannelRepository} 收口。
 *
 * @author Bulbasaur
 * @since 2026-12-12
 */
@Service
@RequiredArgsConstructor
public class WxChannelRefundServiceImpl implements WxChannelRefundService {

    private final WxChannelRepository wxChannelRepository;

    @Override
    public IPage<WxChannelRefund> page(WxChannelRefundSearchParams params) {
        return wxChannelRepository.pageRefunds(
                PageUtil.initPage(params), params.queryWrapper().orderByDesc("create_time"));
    }

    @Override
    public WxChannelRefund getById(String id) {
        return wxChannelRepository.findRefundById(id).orElse(null);
    }
}
