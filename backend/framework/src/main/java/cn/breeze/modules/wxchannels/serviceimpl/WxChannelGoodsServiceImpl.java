package cn.breeze.modules.wxchannels.serviceimpl;

import cn.breeze.modules.wxchannels.entity.dos.WxChannelGoods;
import cn.breeze.modules.wxchannels.entity.dto.WxChannelGoodsSearchParams;
import cn.breeze.modules.wxchannels.repository.WxChannelGoodsRepository;
import cn.breeze.modules.wxchannels.service.WxChannelGoodsService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WxChannelGoodsServiceImpl implements WxChannelGoodsService {

    private final WxChannelGoodsRepository wxChannelGoodsRepository;

    @Override
    public IPage<WxChannelGoods> page(WxChannelGoodsSearchParams params) {
        return wxChannelGoodsRepository.pageMatching(
                PageUtil.initPage(params), params.queryWrapper().orderByDesc("create_time"));
    }

    @Override
    public boolean updateById(WxChannelGoods goods) {
        return wxChannelGoodsRepository.updateById(goods);
    }

    @Override
    public boolean removeById(String id) {
        return wxChannelGoodsRepository.removeById(id);
    }

    @Override
    public boolean removeByIds(Collection<String> ids) {
        return wxChannelGoodsRepository.removeByIds(ids);
    }

    @Override
    public boolean saveOrUpdate(WxChannelGoods goods) {
        return wxChannelGoodsRepository.saveOrUpdate(goods);
    }

    @Override
    public WxChannelGoods findByGoodsAndSku(String goodsId, String skuId) {
        return wxChannelGoodsRepository.findByGoodsAndSku(goodsId, skuId).orElse(null);
    }

    @Override
    public List<WxChannelGoods> listByGoodsId(String goodsId) {
        return wxChannelGoodsRepository.listByGoodsId(goodsId);
    }
}
