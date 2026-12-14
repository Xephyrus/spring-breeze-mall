package cn.breeze.modules.goods.serviceimpl;

import cn.breeze.modules.file.service.FileUrlService;
import cn.breeze.modules.goods.entity.dos.GoodsGallery;
import cn.breeze.modules.goods.service.GoodsGalleryService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品相册接口实现
 *
 * @author pikachu
 * @version v1.0
 * @since v1.0
 * 2020-02-23 15:18:56
 */
@Service
@RequiredArgsConstructor
public class GoodsGalleryServiceImpl implements GoodsGalleryService {
    private final FileUrlService fileUrlService;

    private final cn.breeze.modules.goods.repository.GoodsGalleryRepository goodsGalleryRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(List<String> goodsGalleryList, String goodsId) {
        // 删除原来商品相册信息
        goodsGalleryRepository.deleteByGoodsId(goodsId);
        // 确定好图片选择器后进行处理
        int i = 0;
        for (String origin : goodsGalleryList) {
            // 获取商品原图相册
            GoodsGallery galley = this.getGoodsGallery(origin);
            galley.setGoodsId(goodsId);
            // 默认第一个为默认图片
            galley.setIsDefault(i == 0 ? 1 : 0);
            i++;
            goodsGalleryRepository.insert(galley);
        }
    }

    @Override
    public GoodsGallery getGoodsGallery(String origin) {
        GoodsGallery goodsGallery = new GoodsGallery();
        // 各种展示尺寸统一使用原图，只转换公开访问地址。
        String imageUrl = fileUrlService.toPublicUrl(origin);
        goodsGallery.setSmall(imageUrl);
        goodsGallery.setThumbnail(imageUrl);
        goodsGallery.setOriginal(imageUrl);
        return goodsGallery;
    }

    @Override
    public List<GoodsGallery> goodsGalleryList(String goodsId) {
        // 根据商品id查询商品相册
        return goodsGalleryRepository.listByGoodsId(goodsId);
    }

    /**
     * 根据商品 id删除商品相册缩略图
     *
     * @param goodsId 商品ID
     */
    @Override
    public void removeByGoodsId(String goodsId) {
        goodsGalleryRepository.deleteByGoodsId(goodsId);
    }
}
