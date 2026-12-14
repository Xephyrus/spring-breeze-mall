package cn.breeze.modules.promotion.service;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.promotion.entity.dos.BargainActivityGoods;
import cn.breeze.modules.promotion.entity.dto.BargainActivityGoodsDTO;
import cn.breeze.modules.promotion.entity.dto.BargainActivityGoodsOperationDTO;
import cn.breeze.modules.promotion.entity.dto.search.BargainActivityGoodsParams;
import cn.breeze.modules.promotion.entity.vos.bargain.BargainActivityGoodsListVO;
import cn.breeze.modules.promotion.entity.vos.bargain.BargainActivityGoodsVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

/**
 * 砍价业务层
 *
 * @author qiuqiu
 * @date 2021/7/1 9:45 上午
 */
public interface BargainActivityGoodsService extends AbstractPromotionsService<BargainActivityGoods> {

    /**
     * 添加砍价活动商品
     *
     * @param bargainActivityGoodsDTOS 砍价商品
     * @return 是否添加成功
     */
    Boolean add(BargainActivityGoodsOperationDTO bargainActivityGoodsDTOS);

    /**
     * 查询砍价活动商品分页信息
     *
     * @param bargainActivityGoodsParams 砍价活动商品
     * @param pageVO                    分页信息
     * @return 砍价商品
     */
    IPage<BargainActivityGoodsListVO> bargainGoodsVOPage(
            BargainActivityGoodsParams bargainActivityGoodsParams, PageVO pageVO);

    /**
     * 查询砍价活动商品
     *
     * @param goodsId 砍价活动商品id
     * @return 砍价活动商品信息
     */
    BargainActivityGoodsDTO getBargainGoodsDetail(String goodsId);

    /**
     * 根据SkuId获取正在进行中的砍价商品
     *
     * @param skuId 商品规格Id
     * @return 砍价商品
     */
    BargainActivityGoods getBargainGoodsBySkuId(String skuId);

    /**
     * 查询砍价活动商品VO
     *
     * @param id 砍价活动商品ID
     * @return 砍价活动商品
     */
    BargainActivityGoodsVO getBargainGoodsVO(String id);

    /**
     * 修改看见商品信息
     *
     * @param bargainActivityGoodsDTO 砍价商品信息
     * @return 是否修改成功
     */
    boolean updateBargainActivityGoods(BargainActivityGoodsDTO bargainActivityGoodsDTO);

    /**
     * 根据商品id删除促销活动
     * @param goodsIds
     */
    void deleteByGoodsIds(List<String> goodsIds);
}
