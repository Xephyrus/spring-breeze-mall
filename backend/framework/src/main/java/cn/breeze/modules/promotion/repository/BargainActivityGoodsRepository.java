package cn.breeze.modules.promotion.repository;

import cn.breeze.modules.promotion.entity.dos.BargainActivityGoods;
import cn.breeze.modules.promotion.entity.vos.bargain.BargainActivityGoodsListVO;
import cn.breeze.modules.promotion.mapper.BargainActivityGoodsMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.stereotype.Repository;

/**
 * BargainActivityGoods 促销数据访问（通用促销 CRUD，复用 {@link PromotionRepository}）。
 *
 * @author Bulbasaur
 * @since 2026-12-15
 */
@Repository
public class BargainActivityGoodsRepository extends PromotionRepository<BargainActivityGoods> {

    private final BargainActivityGoodsMapper bargainActivityGoodsMapper;

    /**
     * 构造器。
     *
     * @param mapper BargainActivityGoods Mapper
     */
    public BargainActivityGoodsRepository(BargainActivityGoodsMapper mapper) {
        super(mapper);
        this.bargainActivityGoodsMapper = mapper;
    }

    /**
     * 砍价活动商品分页（含商品/SKU 展示字段）。
     *
     * @param page         分页参数
     * @param queryWrapper 查询条件
     * @return 分页结果
     */
    public IPage<BargainActivityGoodsListVO> bargainActivityGoodsVOPage(
            IPage<BargainActivityGoods> page, Wrapper<BargainActivityGoods> queryWrapper) {
        return bargainActivityGoodsMapper.bargainActivityGoodsVOPage(page, queryWrapper);
    }
}
