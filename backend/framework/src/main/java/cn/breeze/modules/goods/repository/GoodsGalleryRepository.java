package cn.breeze.modules.goods.repository;

import cn.breeze.modules.goods.entity.dos.GoodsGallery;
import cn.breeze.modules.goods.mapper.GoodsGalleryMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 商品相册数据访问。
 *
 * <p>相册是「整组替换」语义：写入前先按商品删掉旧图，所以这里只有
 * 按商品删除 + 单条新增，没有单条更新。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
@Repository
@RequiredArgsConstructor
public class GoodsGalleryRepository {

    private final GoodsGalleryMapper goodsGalleryMapper;

    /**
     * 删除某商品的全部相册图片。
     *
     * @param goodsId 商品 ID
     * @return 删除行数
     */
    public int deleteByGoodsId(String goodsId) {
        return goodsGalleryMapper.delete(Wrappers.<GoodsGallery>lambdaQuery().eq(GoodsGallery::getGoodsId, goodsId));
    }

    /**
     * 新增相册图片。
     *
     * @param goodsGallery 图片
     * @return 是否成功
     */
    public boolean insert(GoodsGallery goodsGallery) {
        return goodsGalleryMapper.insert(goodsGallery) > 0;
    }

    /**
     * 查某商品的全部相册图片。
     *
     * @param goodsId 商品 ID
     * @return 图片列表
     */
    public List<GoodsGallery> listByGoodsId(String goodsId) {
        return goodsGalleryMapper.selectList(
                Wrappers.<GoodsGallery>lambdaQuery().eq(GoodsGallery::getGoodsId, goodsId));
    }
}
