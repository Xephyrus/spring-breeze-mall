package cn.breeze.modules.member.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.member.entity.dos.GoodsCollection;
import cn.breeze.modules.member.entity.vo.GoodsCollectionVO;
import cn.breeze.modules.member.repository.GoodsCollectionRepository;
import cn.breeze.modules.member.service.GoodsCollectionService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 客户收藏业务层实现
 *
 * @author Chopper
 * @since 2020/11/18 2:25 下午
 */
@Service
@RequiredArgsConstructor
public class GoodsCollectionServiceImpl implements GoodsCollectionService {

    private final GoodsCollectionRepository goodsCollectionRepository;

    @Override
    public IPage<GoodsCollectionVO> goodsCollection(PageVO pageVo) {
        QueryWrapper<GoodsCollectionVO> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("gc.member_id", UserContext.getCurrentUser().getId());
        queryWrapper.groupBy("gc.id");
        queryWrapper.orderByDesc("gc.create_time");
        return goodsCollectionRepository.pageCollectionVO(PageUtil.initPage(pageVo), queryWrapper);
    }

    @Override
    public boolean isCollection(String skuId) {
        return goodsCollectionRepository.existsByMemberAndSku(
                UserContext.getCurrentUser().getId(), skuId);
    }

    @Override
    public GoodsCollection addGoodsCollection(String skuId) {
        GoodsCollection goodsCollection = goodsCollectionRepository
                .findByMemberAndSku(UserContext.getCurrentUser().getId(), skuId)
                .orElse(null);
        if (goodsCollection == null) {
            goodsCollection = new GoodsCollection(UserContext.getCurrentUser().getId(), skuId);

            goodsCollectionRepository.insert(goodsCollection);
            return goodsCollection;
        }
        throw new ServiceException(ResultCode.USER_COLLECTION_EXIST);
    }

    @Override
    public boolean deleteGoodsCollection(String skuId) {
        return goodsCollectionRepository.deleteByMemberAndSku(
                        UserContext.getCurrentUser().getId(), skuId)
                > 0;
    }

    @Override
    public boolean deleteGoodsCollection(List<String> goodsIds) {
        return goodsCollectionRepository.deleteBySkuIds(goodsIds) > 0;
    }

    @Override
    public boolean deleteSkuCollection(List<String> skuIds) {
        return goodsCollectionRepository.deleteBySkuIds(skuIds) > 0;
    }
}
