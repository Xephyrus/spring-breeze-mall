/**
 * 作者：mike
 * 日期：2026-03-30
 */
package cn.breeze.modules.goods.serviceimpl;

import cn.breeze.modules.goods.entity.dos.GoodsGroupGoods;
import cn.breeze.modules.goods.service.GoodsGroupGoodsService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品分组-商品关联业务服务实现类。
 * <p>
 * 提供对分组与商品关联关系的批量更新能力。
 * </p>
 *
 * @author mike
 * @date 2026-03-30
 */
@Service
@lombok.RequiredArgsConstructor
public class GoodsGroupGoodsServiceImpl implements GoodsGroupGoodsService {

    private final cn.breeze.modules.goods.repository.GoodsGroupGoodsRepository goodsGroupGoodsRepository;

    @Override
    public long countByGroupId(String groupId) {
        return goodsGroupGoodsRepository.countByGroupId(groupId);
    }

    /**
     * 批量设置某分组下的商品关联关系。
     * <p>
     * 当 {@code goodsIds} 为空或清理后为空时，不进行写入，直接返回 {@code true}。
     * </p>
     *
     * @param groupId 分组ID
     * @param goodsIds 商品ID列表
     * @return 操作是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateGroupGoods(String groupId, List<String> goodsIds) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return true;
        }

        List<String> cleanGoodsIds = goodsIds.stream()
                .filter(i -> i != null && !i.trim().isEmpty())
                .map(String::trim)
                .distinct()
                .toList();
        if (cleanGoodsIds.isEmpty()) {
            return true;
        }

        // 批量设置分组：仅重置本次选中商品的分组，不影响其他商品
        goodsGroupGoodsRepository.deleteByGoodsIds(cleanGoodsIds);

        List<GoodsGroupGoods> list = new ArrayList<>();
        for (String goodsId : cleanGoodsIds) {
            GoodsGroupGoods rel = new GoodsGroupGoods();
            rel.setGroupId(groupId);
            rel.setGoodsId(goodsId);
            list.add(rel);
        }
        return goodsGroupGoodsRepository.saveBatch(list);
    }
}
