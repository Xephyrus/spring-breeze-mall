package cn.breeze.modules.wxchannels.service;

import cn.breeze.modules.wxchannels.entity.dos.WxChannelGoods;
import cn.breeze.modules.wxchannels.entity.dto.WxChannelGoodsSearchParams;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import java.util.List;

/**
 * 视频号小店-商品镜像 服务接口
 *
 * 职责：
 * - 提供视频号商品镜像分页查询能力（名称模糊、状态筛选）；
 * - 保持与商城商品的库存、上下架状态同步（由消费者负责写入，本接口只读）。
 */
public interface WxChannelGoodsService {

    /**
     * 分页查询视频号商品镜像
     *
     * @param params 查询参数（名称模糊、状态、分页/排序）
     * @return 视频号商品分页结果
     */
    IPage<WxChannelGoods> page(WxChannelGoodsSearchParams params);

    /**
     * 按主键更新视频号商品镜像。
     *
     * @param goods 视频号商品
     * @return 是否成功
     */
    boolean updateById(WxChannelGoods goods);

    /**
     * 按主键删除视频号商品镜像。
     *
     * @param id 主键
     * @return 是否成功
     */
    boolean removeById(String id);

    /**
     * 按主键批量删除视频号商品镜像。
     *
     * @param ids 主键集合
     * @return 是否成功
     */
    boolean removeByIds(Collection<String> ids);

    /**
     * 新增或更新视频号商品镜像（主键已存在则更新，否则新增）。
     *
     * @param goods 视频号商品
     * @return 是否成功
     */
    boolean saveOrUpdate(WxChannelGoods goods);

    /**
     * 按商品与 SKU 查视频号商品镜像。
     *
     * @param goodsId 商品 ID
     * @param skuId   SKU ID
     * @return 视频号商品，不存在时返回 null
     */
    WxChannelGoods findByGoodsAndSku(String goodsId, String skuId);

    /**
     * 查某商品的视频号镜像列表。
     *
     * @param goodsId 商品 ID
     * @return 视频号商品列表
     */
    List<WxChannelGoods> listByGoodsId(String goodsId);
}
