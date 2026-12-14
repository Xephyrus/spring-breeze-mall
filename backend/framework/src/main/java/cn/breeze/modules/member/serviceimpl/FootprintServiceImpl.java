package cn.breeze.modules.member.serviceimpl;

import cn.breeze.common.security.context.UserContext;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.member.entity.dos.FootPrint;
import cn.breeze.modules.member.entity.dto.FootPrintQueryParams;
import cn.breeze.modules.member.repository.FootprintRepository;
import cn.breeze.modules.member.service.FootprintService;
import cn.breeze.modules.search.entity.dos.GoodsIndex;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 客户浏览历史业务层实现
 *
 * @author Chopper
 * @since 2020/11/18 10:46 上午
 */
@Service
@RequiredArgsConstructor
public class FootprintServiceImpl implements FootprintService {

    private final GoodsSkuService goodsSkuService;

    private final FootprintRepository footprintRepository;

    @Override
    public FootPrint saveFootprint(FootPrint footPrint) {
        // 如果已存在某商品记录，则更新其修改时间；不存在则添加记录。
        // 为了保证足迹的排序，将原本足迹删除后重新添加。
        // 如果已存在某商品记录，则更新其修改时间
        // 如果不存在则添加记录
        // 为了保证足迹的排序,将原本足迹删除后重新添加
        List<FootPrint> oldPrints =
                footprintRepository.listByMemberAndGoods(footPrint.getMemberId(), footPrint.getGoodsId());
        if (oldPrints != null && !oldPrints.isEmpty()) {
            FootPrint oldPrint = oldPrints.get(0);
            footprintRepository.deleteById(oldPrint.getId());
        }
        footPrint.setCreateTime(new Date());
        footprintRepository.insert(footPrint);
        // 删除超过100条后的记录
        footprintRepository.deleteOverflow(footPrint.getMemberId());
        return footPrint;
    }

    @Override
    public boolean clean() {
        return footprintRepository.deleteByMemberId(UserContext.getCurrentUser().getId()) > 0;
    }

    @Override
    public boolean deleteByIds(List<String> ids) {
        return footprintRepository.deleteByMemberIdAndGoodsIds(
                        UserContext.getCurrentUser().getId(), ids)
                > 0;
    }

    @Override
    public IPage<GoodsIndex> footPrintPage(FootPrintQueryParams params) {
        int pageNumber = params.getPageNumber() == null || params.getPageNumber() < 1 ? 1 : params.getPageNumber();
        int pageSize = params.getPageSize() == null || params.getPageSize() < 1 ? 20 : params.getPageSize();
        List<FootPrint> footprints = footprintRepository.listMatching(params.queryWrapper());
        List<GoodsIndex> goodsList = toVisibleGoods(footprints);

        int from = (pageNumber - 1) * pageSize;
        List<GoodsIndex> pageRecords = from >= goodsList.size()
                ? new ArrayList<>()
                : new ArrayList<>(goodsList.subList(from, Math.min(goodsList.size(), from + pageSize)));

        Page<GoodsIndex> goodsIndexIPage = new Page<>(pageNumber, pageSize, goodsList.size());
        goodsIndexIPage.setRecords(pageRecords);
        return goodsIndexIPage;
    }

    /**
     * 只保留还能查到商品的足迹。商品已删除或缓存缺记录时不再占分页名额。
     */
    private List<GoodsIndex> toVisibleGoods(List<FootPrint> footprints) {
        List<GoodsIndex> goodsList = new ArrayList<>();
        if (footprints == null || footprints.isEmpty()) {
            return goodsList;
        }
        List<String> skuIds = new ArrayList<>();
        for (FootPrint footPrint : footprints) {
            if (footPrint.getSkuId() != null) {
                skuIds.add(footPrint.getSkuId());
            }
        }
        Map<String, GoodsSku> skuMap = new HashMap<>();
        List<GoodsSku> cachedSkus = goodsSkuService.getGoodsSkuByIdFromCache(skuIds);
        if (cachedSkus != null) {
            for (GoodsSku sku : cachedSkus) {
                if (sku != null && sku.getId() != null) {
                    skuMap.put(sku.getId(), sku);
                }
            }
        }
        for (String skuId : skuIds) {
            if (skuMap.containsKey(skuId)) {
                continue;
            }
            GoodsSku sku = goodsSkuService.getGoodsSkuByIdFromCache(skuId);
            if (sku != null && sku.getId() != null) {
                skuMap.put(sku.getId(), sku);
            }
        }
        for (FootPrint footPrint : footprints) {
            GoodsSku sku = skuMap.get(footPrint.getSkuId());
            if (sku == null) {
                continue;
            }
            goodsList.add(new GoodsIndex(sku, footPrint.getCreateTime()));
        }
        return goodsList;
    }

    @Override
    public long getFootprintNum() {
        return footprintRepository.countByMemberId(
                Objects.requireNonNull(UserContext.getCurrentUser()).getId());
    }
}
