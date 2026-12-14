package cn.breeze.modules.goods.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.goods.entity.dos.StoreGoodsLabel;
import cn.breeze.modules.goods.entity.vos.StoreGoodsLabelVO;
import cn.breeze.modules.goods.repository.StoreGoodsLabelRepository;
import cn.breeze.modules.goods.service.StoreGoodsLabelService;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 店铺商品分类业务层实现
 *
 * @author Bulbasaur
 * @since 2020-03-07 16:18:56
 */
@Service
@RequiredArgsConstructor
public class StoreGoodsLabelServiceImpl implements StoreGoodsLabelService {

    @Override
    public StoreGoodsLabel getById(String id) {
        return storeGoodsLabelRepository.findById(id).orElse(null);
    }

    /**
     * 缓存
     */
    private final Cache<Object> cache;

    private final StoreGoodsLabelRepository storeGoodsLabelRepository;

    @Override
    public List<StoreGoodsLabelVO> listByStoreId(String storeId) {

        // 从缓存中获取店铺分类
        if (cache.hasKey(CachePrefix.STORE_CATEGORY.getPrefix() + storeId)) {
            return cache.get(CachePrefix.STORE_CATEGORY.getPrefix() + storeId);
        }

        List<StoreGoodsLabel> list = list(storeId);
        List<StoreGoodsLabelVO> storeGoodsLabelVOList = new ArrayList<>();

        // 循环列表判断是否为顶级，如果为顶级获取下级数据
        list.stream().filter(storeGoodsLabel -> storeGoodsLabel.getLevel() == 0).forEach(storeGoodsLabel -> {
            StoreGoodsLabelVO storeGoodsLabelVO = new StoreGoodsLabelVO(
                    storeGoodsLabel.getId(),
                    storeGoodsLabel.getLabelName(),
                    storeGoodsLabel.getLevel(),
                    storeGoodsLabel.getSortOrder());
            List<StoreGoodsLabelVO> storeGoodsLabelVOChildList = new ArrayList<>();
            list.stream()
                    .filter(label ->
                            label.getParentId() != null && label.getParentId().equals(storeGoodsLabel.getId()))
                    .forEach(storeGoodsLabelChild -> storeGoodsLabelVOChildList.add(new StoreGoodsLabelVO(
                            storeGoodsLabelChild.getId(),
                            storeGoodsLabelChild.getLabelName(),
                            storeGoodsLabelChild.getLevel(),
                            storeGoodsLabelChild.getSortOrder())));
            storeGoodsLabelVOChildList.sort(Comparator.comparing(StoreGoodsLabelVO::getSortOrder));
            storeGoodsLabelVO.setChildren(storeGoodsLabelVOChildList);
            storeGoodsLabelVOList.add(storeGoodsLabelVO);
        });

        // 调整店铺分类排序
        storeGoodsLabelVOList.sort(Comparator.comparing(StoreGoodsLabelVO::getSortOrder));

        if (!storeGoodsLabelVOList.isEmpty()) {
            cache.put(CachePrefix.CATEGORY.getPrefix() + storeId, storeGoodsLabelVOList);
        }
        return storeGoodsLabelVOList;
    }

    /**
     * 根据分类id集合获取所有店铺分类根据层级排序
     *
     * @param ids 商家ID
     * @return 店铺分类列表
     */
    @Override
    public List<StoreGoodsLabel> listByStoreIds(List<String> ids) {
        return storeGoodsLabelRepository.listByIdsOrderByLevel(ids);
    }

    @Override
    public List<Map<String, Object>> listMapsByStoreIds(List<String> ids, String columns) {
        return storeGoodsLabelRepository.listMapsByIdsOrderByLevel(ids, columns);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StoreGoodsLabel addStoreGoodsLabel(StoreGoodsLabel storeGoodsLabel) {
        // 获取当前登录商家账号
        AuthUser tokenUser = UserContext.getCurrentUser();
        if (tokenUser == null || Strings.isEmpty(tokenUser.getStoreId())) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        storeGoodsLabel.setStoreId(tokenUser.getStoreId());
        // 保存店铺分类
        storeGoodsLabelRepository.insert(storeGoodsLabel);
        // 清除缓存
        removeCache(storeGoodsLabel.getStoreId());
        return storeGoodsLabel;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StoreGoodsLabel editStoreGoodsLabel(StoreGoodsLabel storeGoodsLabel) {
        // 修改当前店铺的商品分类
        AuthUser tokenUser = UserContext.getCurrentUser();
        if (tokenUser == null || Strings.isEmpty(tokenUser.getStoreId())) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        // 修改店铺分类（Repository 内同时限定店铺，防越权）
        storeGoodsLabelRepository.updateByIdAndStore(storeGoodsLabel, tokenUser.getStoreId());
        // 清除缓存
        removeCache(storeGoodsLabel.getStoreId());
        return storeGoodsLabel;
    }

    @Override
    public void removeStoreGoodsLabel(String storeLabelId) {

        AuthUser tokenUser = UserContext.getCurrentUser();
        if (tokenUser == null || Strings.isEmpty(tokenUser.getStoreId())) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        // 删除店铺分类
        storeGoodsLabelRepository.deleteById(storeLabelId);

        // 清除缓存
        removeCache(tokenUser.getStoreId());
    }

    /**
     * 获取店铺商品分类列表
     *
     * @param storeId 店铺ID
     * @return 店铺商品分类列表
     */
    private List<StoreGoodsLabel> list(String storeId) {
        return storeGoodsLabelRepository.listByStoreOrderBySortOrder(storeId);
    }

    /**
     * 清除缓存
     */
    private void removeCache(String storeId) {
        cache.remove(CachePrefix.STORE_CATEGORY.getPrefix() + storeId);
    }
}
