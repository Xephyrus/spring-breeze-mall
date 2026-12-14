package cn.breeze.modules.wxchannels.repository;

import cn.breeze.modules.wxchannels.entity.dos.WxChannelGoods;
import cn.breeze.modules.wxchannels.mapper.WxChannelGoodsMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 视频号小店商品镜像数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-14
 */
@Repository
@RequiredArgsConstructor
public class WxChannelGoodsRepository {

    private final WxChannelGoodsMapper wxChannelGoodsMapper;

    /**
     * 视频号商品分页。
     *
     * @param page    分页参数
     * @param wrapper 查询条件
     * @return 分页结果
     */
    public IPage<WxChannelGoods> pageMatching(IPage<WxChannelGoods> page, Wrapper<WxChannelGoods> wrapper) {
        return wxChannelGoodsMapper.selectPage(page, wrapper);
    }

    /**
     * 按主键更新视频号商品镜像。
     *
     * @param goods 视频号商品
     * @return 是否成功
     */
    public boolean updateById(WxChannelGoods goods) {
        return wxChannelGoodsMapper.updateById(goods) > 0;
    }

    /**
     * 按主键删除视频号商品镜像。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean removeById(String id) {
        return wxChannelGoodsMapper.deleteById(id) > 0;
    }

    /**
     * 按主键批量删除视频号商品镜像。
     *
     * @param ids 主键集合
     * @return 是否删除了至少一行
     */
    public boolean removeByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        return wxChannelGoodsMapper.deleteByIds(ids) > 0;
    }

    /**
     * 新增或更新视频号商品镜像（主键已存在则更新，否则新增）。
     *
     * @param goods 视频号商品
     * @return 是否成功
     */
    public boolean saveOrUpdate(WxChannelGoods goods) {
        if (goods.getId() != null && wxChannelGoodsMapper.selectById(goods.getId()) != null) {
            return wxChannelGoodsMapper.updateById(goods) > 0;
        }
        return wxChannelGoodsMapper.insert(goods) > 0;
    }

    /**
     * 按商品与 SKU 查视频号商品镜像。
     *
     * @param goodsId 商品 ID
     * @param skuId   SKU ID
     * @return 视频号商品（不存在时为空）
     */
    public Optional<WxChannelGoods> findByGoodsAndSku(String goodsId, String skuId) {
        return Optional.ofNullable(wxChannelGoodsMapper.selectOne(Wrappers.<WxChannelGoods>lambdaQuery()
                .eq(WxChannelGoods::getGoodsId, goodsId)
                .eq(WxChannelGoods::getSkuId, skuId)
                .last("limit 1")));
    }

    /**
     * 查某商品的视频号镜像列表（改状态/下架用）。
     *
     * @param goodsId 商品 ID
     * @return 视频号商品列表
     */
    public List<WxChannelGoods> listByGoodsId(String goodsId) {
        return wxChannelGoodsMapper.selectList(
                Wrappers.<WxChannelGoods>lambdaQuery().eq(WxChannelGoods::getGoodsId, goodsId));
    }
}
