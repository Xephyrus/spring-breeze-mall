package cn.breeze.modules.store.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.message.BreezeMessageTemplate;
import cn.breeze.message.MessageSendCallbackBuilder;
import cn.breeze.modules.goods.entity.dos.Category;
import cn.breeze.modules.goods.service.CategoryService;
import cn.breeze.modules.goods.support.GoodsStoreMetadataSupport;
import cn.breeze.modules.store.convert.StoreConvertMapper;
import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.modules.store.entity.dos.StoreDetail;
import cn.breeze.modules.store.entity.dto.StoreAfterSaleAddressDTO;
import cn.breeze.modules.store.entity.dto.StoreDeliverGoodsAddressDTO;
import cn.breeze.modules.store.entity.dto.StoreSettingDTO;
import cn.breeze.modules.store.entity.dto.StoreSettlementDay;
import cn.breeze.modules.store.entity.vos.StoreBasicInfoVO;
import cn.breeze.modules.store.entity.vos.StoreDetailVO;
import cn.breeze.modules.store.entity.vos.StoreManagementCategoryVO;
import cn.breeze.modules.store.entity.vos.StoreOtherVO;
import cn.breeze.modules.store.mapper.StoreMapper;
import cn.breeze.modules.store.repository.StoreDetailRepository;
import cn.breeze.modules.store.service.StoreDetailService;
import cn.breeze.rocketmq.tags.StoreTagsEnum;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 店铺详细业务层实现
 * 店铺基础读写使用存储层，商品店铺信息同步复用独立组件，不回调店铺或商品业务服务。
 *
 * @author pikachu
 * @since 2020-03-07 16:18:56
 */
@Service
@RequiredArgsConstructor
public class StoreDetailServiceImpl implements StoreDetailService {

    private final StoreMapper storeMapper;
    /**
     * 分类
     */
    private final CategoryService categoryService;

    private final GoodsStoreMetadataSupport goodsStoreMetadata;

    private final RocketmqCustomProperties rocketmqCustomProperties;

    private final BreezeMessageTemplate breezeMessageTemplate;

    private final Cache<Object> cache;

    private final StoreDetailRepository storeDetailRepository;

    @Override
    public StoreDetailVO getStoreDetailVO(String storeId) {
        StoreDetailVO storeDetailVO = cache.get(CachePrefix.STORE.getPrefix() + storeId);
        if (storeDetailVO == null) {
            storeDetailVO = storeDetailRepository.findStoreDetailVO(storeId);
            cache.put(CachePrefix.STORE.getPrefix() + storeId, storeDetailVO, 7200L);
        }
        return storeDetailVO;
    }

    @Override
    public StoreDetailVO getStoreDetailVOByMemberId(String memberId) {
        return storeDetailRepository.findStoreDetailVOByMemberId(memberId);
    }

    @Override
    public boolean save(StoreDetail storeDetail) {
        return storeDetailRepository.insert(storeDetail);
    }

    @Override
    public StoreDetail getById(String id) {
        return storeDetailRepository.findById(id).orElse(null);
    }

    @Override
    public boolean updateById(StoreDetail storeDetail) {
        return storeDetailRepository.updateById(storeDetail);
    }

    @Override
    public StoreDetail getStoreDetail(String storeId) {
        return storeDetailRepository.findByStoreId(storeId).orElse(null);
    }

    @Override
    public Boolean editStoreSetting(StoreSettingDTO storeSettingDTO) {
        AuthUser tokenUser = Objects.requireNonNull(UserContext.getCurrentUser());
        // 修改店铺
        Store store = storeMapper.selectById(tokenUser.getStoreId());
        StoreConvertMapper.INSTANCE.applySetting(storeSettingDTO, store);
        boolean result = storeMapper.updateById(store) > 0;
        if (result) {
            this.updateStoreGoodsInfo(store);
            this.removeCache(store.getId());
        }
        String destination = rocketmqCustomProperties.getStoreTopic() + ":" + StoreTagsEnum.EDIT_STORE_SETTING.name();
        // 发送订单变更mq消息
        breezeMessageTemplate.asyncSend(destination, store, MessageSendCallbackBuilder.commonCallback());
        return result;
    }

    @Override
    public void updateStoreGoodsInfo(Store store) {
        goodsStoreMetadata.updateStoreDetail(store);
    }

    @Override
    public Boolean editMerchantEuid(String merchantEuid) {
        AuthUser tokenUser = Objects.requireNonNull(UserContext.getCurrentUser());
        Store store = storeMapper.selectById(tokenUser.getStoreId());
        store.setMerchantEuid(merchantEuid);
        this.removeCache(store.getId());
        return storeMapper.updateById(store) > 0;
    }

    /**
     * 获取待结算店铺列表
     *
     * @param day 结算日
     * @return 待结算店铺列表
     */
    @Override
    public List<StoreSettlementDay> getSettlementStore(int day) {
        return storeDetailRepository.listSettlementStores(day);
    }

    @Override
    public StoreDeliverGoodsAddressDTO getStoreDeliverGoodsAddressDto() {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser().getStoreId());
        return storeDetailRepository.findDeliverGoodsAddress(storeId);
    }

    @Override
    public StoreDeliverGoodsAddressDTO getStoreDeliverGoodsAddressDto(String id) {
        StoreDeliverGoodsAddressDTO storeDeliverGoodsAddressDto = storeDetailRepository.findDeliverGoodsAddress(id);
        if (storeDeliverGoodsAddressDto == null) {
            storeDeliverGoodsAddressDto = new StoreDeliverGoodsAddressDTO();
        }
        return storeDeliverGoodsAddressDto;
    }

    @Override
    public boolean editStoreDeliverGoodsAddressDTO(StoreDeliverGoodsAddressDTO storeDeliverGoodsAddressDto) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser().getStoreId());
        this.removeCache(storeId);
        return storeDetailRepository.updateSalesConsignor(
                        storeId,
                        storeDeliverGoodsAddressDto.getSalesConsignorName(),
                        storeDeliverGoodsAddressDto.getSalesConsignorMobile(),
                        storeDeliverGoodsAddressDto.getSalesConsignorAddressId(),
                        storeDeliverGoodsAddressDto.getSalesConsignorAddressPath(),
                        storeDeliverGoodsAddressDto.getSalesConsignorDetail())
                > 0;
    }

    /**
     * 修改店铺的结算日
     *
     * @param storeId  店铺ID
     * @param dateTime 结算日
     */
    @Override
    public void updateSettlementDay(String storeId, Date dateTime) {
        this.removeCache(storeId);
        storeDetailRepository.updateSettlementDay(storeId, dateTime);
    }

    @Override
    public boolean claimSettlementDay(String storeId, java.util.Date oldDay, Date newDay) {
        return storeDetailRepository.claimSettlementDay(storeId, oldDay, newDay) > 0;
    }

    @Override
    public void revertSettlementDay(String storeId, Date claimedDay, java.util.Date oldDay) {
        storeDetailRepository.revertSettlementDay(storeId, claimedDay, oldDay);
    }

    @Override
    public StoreBasicInfoVO getStoreBasicInfoDTO(String storeId) {
        return storeDetailRepository.findBasicInfo(storeId);
    }

    @Override
    public StoreAfterSaleAddressDTO getStoreAfterSaleAddressDTO() {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        return storeDetailRepository.findAfterSaleAddress(storeId);
    }

    @Override
    public StoreAfterSaleAddressDTO getStoreAfterSaleAddressDTO(String id) {
        StoreAfterSaleAddressDTO storeAfterSaleAddressDTO = storeDetailRepository.findAfterSaleAddress(id);
        if (storeAfterSaleAddressDTO == null) {
            storeAfterSaleAddressDTO = new StoreAfterSaleAddressDTO();
        }
        return storeAfterSaleAddressDTO;
    }

    @Override
    public boolean editStoreAfterSaleAddressDTO(StoreAfterSaleAddressDTO storeAfterSaleAddressDTO) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        this.removeCache(storeId);
        return storeDetailRepository.updateSalesConsignee(
                        storeId,
                        storeAfterSaleAddressDTO.getSalesConsigneeName(),
                        storeAfterSaleAddressDTO.getSalesConsigneeMobile(),
                        storeAfterSaleAddressDTO.getSalesConsigneeAddressId(),
                        storeAfterSaleAddressDTO.getSalesConsigneeAddressPath(),
                        storeAfterSaleAddressDTO.getSalesConsigneeDetail())
                > 0;
    }

    @Override
    public List<StoreManagementCategoryVO> goodsManagementCategory(String storeId) {

        // 获取顶部分类列表
        List<Category> categoryList = categoryService.firstCategory();
        // 获取店铺信息
        StoreDetail storeDetail = storeDetailRepository.findByStoreId(storeId).orElse(null);
        // 获取店铺分类
        String[] storeCategoryList = storeDetail.getGoodsManagementCategory().split(",");
        List<StoreManagementCategoryVO> list = new ArrayList<>();
        for (Category category : categoryList) {
            StoreManagementCategoryVO storeManagementCategoryVO = new StoreManagementCategoryVO(category);
            for (String storeCategory : storeCategoryList) {
                if (storeCategory.equals(category.getId())) {
                    storeManagementCategoryVO.setSelected(true);
                }
            }
            list.add(storeManagementCategoryVO);
        }
        return list;
    }

    @Override
    public StoreOtherVO getStoreOtherVO(String storeId) {
        return storeDetailRepository.findLicencePhoto(storeId);
    }

    /**
     * 删除缓存
     *
     * @param storeId 店铺id
     */
    private void removeCache(String storeId) {
        cache.remove(CachePrefix.STORE.getPrefix() + storeId);
    }
}
