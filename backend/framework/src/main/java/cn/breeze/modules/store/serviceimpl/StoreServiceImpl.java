package cn.breeze.modules.store.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.sensitive.SensitiveFilterScene;
import cn.breeze.common.sensitive.SensitiveWordsHelper;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.message.BreezeMessageTemplate;
import cn.breeze.message.MessageSendCallbackBuilder;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.support.GoodsSkuReadSupport;
import cn.breeze.modules.goods.support.GoodsStoreMarketSupport;
import cn.breeze.modules.member.entity.dos.Clerk;
import cn.breeze.modules.member.entity.dos.FootPrint;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.dto.ClerkAddDTO;
import cn.breeze.modules.member.entity.dto.CollectionDTO;
import cn.breeze.modules.member.mapper.FootprintMapper;
import cn.breeze.modules.member.repository.ClerkRepository;
import cn.breeze.modules.member.repository.FootprintRepository;
import cn.breeze.modules.member.service.ClerkService;
import cn.breeze.modules.member.support.MemberAccountSupport;
import cn.breeze.modules.store.convert.StoreConvertMapper;
import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.modules.store.entity.dos.StoreDetail;
import cn.breeze.modules.store.entity.dto.*;
import cn.breeze.modules.store.entity.enums.StoreStatusEnum;
import cn.breeze.modules.store.entity.vos.StoreSearchParams;
import cn.breeze.modules.store.entity.vos.StoreVO;
import cn.breeze.modules.store.repository.StoreDetailRepository;
import cn.breeze.modules.store.repository.StoreRepository;
import cn.breeze.modules.store.service.StoreDetailService;
import cn.breeze.modules.store.service.StoreService;
import cn.breeze.modules.store.support.StoreAssembler;
import cn.breeze.mybatis.util.PageUtil;
import cn.breeze.rocketmq.tags.StoreTagsEnum;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 店铺业务层实现
 * 店主会员读取及开店状态维护复用独立账号组件，避免反向依赖会员业务服务。
 *
 * @author pikachu
 * @since 2020-03-07 16:18:56
 */
@Service
@RequiredArgsConstructor
public class StoreServiceImpl implements StoreService {

    private final MemberAccountSupport memberAccounts;

    /**
     * 店员
     */
    private final ClerkService clerkService;

    private final GoodsStoreMarketSupport storeMarkets;

    private final GoodsSkuReadSupport skuReads;
    /**
     * 店铺详情
     */
    private final StoreDetailService storeDetailService;

    private final RocketmqCustomProperties rocketmqCustomProperties;

    private final BreezeMessageTemplate breezeMessageTemplate;

    private final FootprintMapper footprintMapper;

    private final Cache<Object> cache;

    private final StoreRepository storeRepository;

    private final StoreDetailRepository storeDetailRepository;

    private final ClerkRepository clerkRepository;

    private final FootprintRepository footprintRepository;

    @Override
    public Store getById(String id) {
        return storeRepository.findById(id).orElse(null);
    }

    @Override
    public boolean updateById(Store store) {
        return storeRepository.updateById(store);
    }

    @Override
    public java.util.List<Store> listByIds(java.util.Collection<String> ids) {
        return storeRepository.listByIds(ids);
    }

    @Override
    public java.util.List<Store> listByStatus(String status) {
        return storeRepository.listByStatus(status);
    }

    @Override
    public boolean updateRatings(String storeId, String descriptionScore, String deliveryScore, String serviceScore) {
        return storeRepository.updateRatings(storeId, descriptionScore, deliveryScore, serviceScore) > 0;
    }

    @Override
    public IPage<StoreVO> findByConditionPage(StoreSearchParams storeSearchParams, PageVO page) {
        return storeRepository.pageStores(PageUtil.initPage(page), storeSearchParams);
    }

    @Override
    public StoreVO getStoreDetail() {
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        StoreVO storeVO = storeRepository.findStoreVO(currentUser.getStoreId());
        storeVO.setNickName(currentUser.getNickName());
        return storeVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Store add(AdminStoreApplyDTO adminStoreApplyDTO) {

        // 判断店铺名称是否存在
        if (storeRepository.findByStoreName(adminStoreApplyDTO.getStoreName()).isPresent()) {
            throw new ServiceException(ResultCode.STORE_NAME_EXIST_ERROR);
        }

        Member member = memberAccounts.getById(adminStoreApplyDTO.getMemberId());
        // 判断用户是否存在
        if (member == null) {
            throw new ServiceException(ResultCode.USER_NOT_EXIST);
        }
        // 判断是否拥有店铺
        if (Boolean.TRUE.equals(member.getHaveStore())) {
            throw new ServiceException(ResultCode.STORE_APPLY_DOUBLE_ERROR);
        }

        // 添加店铺
        Store store = StoreAssembler.create(member, adminStoreApplyDTO);
        storeRepository.insert(store);

        // 判断是否存在店铺详情，如果没有则进行新建，如果存在则进行修改
        StoreDetail storeDetail = StoreAssembler.createDetail(store, adminStoreApplyDTO);

        storeDetailService.save(storeDetail);

        // 设置客户-店铺信息
        memberAccounts.markStoreOpened(member.getId(), store.getId());
        return store;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Store edit(StoreEditDTO storeEditDTO) {
        if (storeEditDTO != null) {
            // 判断店铺名是否唯一
            Store storeTmp =
                    storeRepository.findByStoreName(storeEditDTO.getStoreName()).orElse(null);
            if (storeTmp != null && !Strings.equals(storeTmp.getId(), storeEditDTO.getStoreId())) {
                throw new ServiceException(ResultCode.STORE_NAME_EXIST_ERROR);
            }
            // 修改店铺详细信息
            updateStoreDetail(storeEditDTO);
            // 修改店铺信息
            return updateStore(storeEditDTO);
        } else {
            throw new ServiceException(ResultCode.STORE_NOT_EXIST);
        }
    }

    /**
     * 修改店铺基本信息
     *
     * @param storeEditDTO 修改店铺信息
     */
    private Store updateStore(StoreEditDTO storeEditDTO) {
        Store store = storeRepository.findById(storeEditDTO.getStoreId()).orElse(null);
        if (store != null) {
            StoreConvertMapper.INSTANCE.applyStoreEdit(storeEditDTO, store);
            store.setId(storeEditDTO.getStoreId());
            boolean result = storeRepository.updateById(store);
            if (result) {
                storeDetailService.updateStoreGoodsInfo(store);
            }
            String destination =
                    rocketmqCustomProperties.getStoreTopic() + ":" + StoreTagsEnum.EDIT_STORE_SETTING.name();
            // 发送订单变更mq消息
            breezeMessageTemplate.asyncSend(destination, store, MessageSendCallbackBuilder.commonCallback());
        }

        cache.remove(CachePrefix.STORE.getPrefix() + storeEditDTO.getStoreId());
        return store;
    }

    /**
     * 修改店铺详细信息
     *
     * @param storeEditDTO 修改店铺信息
     */
    private void updateStoreDetail(StoreEditDTO storeEditDTO) {
        StoreDetail storeDetail = new StoreDetail();
        StoreConvertMapper.INSTANCE.applyStoreEditDetail(storeEditDTO, storeDetail);
        storeDetailRepository.updateByStoreId(storeDetail);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean audit(String id, Integer passed) {
        Store store = storeRepository.findById(id).orElse(null);
        if (store == null) {
            throw new ServiceException(ResultCode.STORE_NOT_EXIST);
        }
        if (passed == 0) {
            store.setStoreDisable(StoreStatusEnum.OPEN.value());
            // 修改客户 表示已有店铺
            Member member = memberAccounts.getById(store.getMemberId());
            member.setHaveStore(true);
            member.setStoreId(id);
            memberAccounts.updateStoreOwner(member);
            // 创建店员
            ClerkAddDTO clerkAddDTO = new ClerkAddDTO();
            clerkAddDTO.setMemberId(member.getId());
            clerkAddDTO.setIsSuper(true);
            clerkAddDTO.setShopkeeper(true);
            clerkAddDTO.setStoreId(id);
            clerkService.saveClerk(clerkAddDTO);
            // 设定商家的结算日
            storeDetailRepository.markSettlementDay(id, new Date());
        } else {
            store.setStoreDisable(StoreStatusEnum.REFUSED.value());
        }
        cache.remove(CachePrefix.STORE.getPrefix() + store.getId());
        return storeRepository.updateById(store);
    }

    @Override
    public boolean disable(String id) {
        Store store = storeRepository.findById(id).orElse(null);
        if (store != null) {

            boolean update = storeRepository.updateStoreDisable(id, StoreStatusEnum.CLOSED.value()) > 0;
            // 下架所有此店铺商品
            if (update) {
                cache.remove(CachePrefix.STORE.getPrefix() + id);
                storeMarkets.underStoreGoods(id);
            }

            // 删除店员token
            clerkRepository.listByStoreId(id).forEach(clerk -> {
                cache.vagueDel(CachePrefix.ACCESS_TOKEN.getPrefix(UserEnums.STORE, clerk.getMemberId()));
                cache.vagueDel(CachePrefix.REFRESH_TOKEN.getPrefix(UserEnums.STORE, clerk.getMemberId()));
            });

            return update;
        }

        throw new ServiceException(ResultCode.STORE_NOT_EXIST);
    }

    @Override
    public boolean enable(String id) {
        Store store = storeRepository.findById(id).orElse(null);
        if (store != null) {
            store.setStoreDisable(StoreStatusEnum.OPEN.value());
            boolean update = storeRepository.updateById(store);
            if (update) {
                cache.remove(CachePrefix.STORE.getPrefix() + id);
            }
            return update;
        }
        throw new ServiceException(ResultCode.STORE_NOT_EXIST);
    }

    @Override
    public boolean applyFirstStep(StoreCompanyDTO storeCompanyDTO) {
        // 过滤店铺公司信息敏感词
        storeCompanyDTO.setCompanyName(
                SensitiveWordsHelper.filter(SensitiveFilterScene.STORE, storeCompanyDTO.getCompanyName()));
        storeCompanyDTO.setCompanyAddress(
                SensitiveWordsHelper.filter(SensitiveFilterScene.STORE, storeCompanyDTO.getCompanyAddress()));
        storeCompanyDTO.setScope(SensitiveWordsHelper.filter(SensitiveFilterScene.STORE, storeCompanyDTO.getScope()));
        storeCompanyDTO.setLegalName(
                SensitiveWordsHelper.filter(SensitiveFilterScene.STORE, storeCompanyDTO.getLegalName()));
        // 获取当前操作的店铺
        Store store = getStoreByMember();

        // 店铺为空，则新增店铺
        if (store == null) {
            AuthUser authUser = Objects.requireNonNull(UserContext.getCurrentUser());
            Member member = memberAccounts.getById(authUser.getId());
            // 根据客户创建店铺
            store = new Store(member);
            StoreConvertMapper.INSTANCE.applyCompany(storeCompanyDTO, store);
            storeRepository.insert(store);
            StoreDetail storeDetail = new StoreDetail();
            storeDetail.setStoreId(store.getId());
            StoreConvertMapper.INSTANCE.applyCompanyDetail(storeCompanyDTO, storeDetail);
            return storeDetailService.save(storeDetail);
        } else {

            // 校验迪纳普状态
            checkStoreStatus(store);
            // 复制参数 修改已存在店铺
            StoreConvertMapper.INSTANCE.applyCompany(storeCompanyDTO, store);
            storeRepository.updateById(store);
            // 判断是否存在店铺详情，如果没有则进行新建，如果存在则进行修改
            StoreDetail storeDetail = storeDetailService.getStoreDetail(store.getId());
            // 如果店铺详情为空，则new ，否则复制对象，然后保存即可。
            if (storeDetail == null) {
                storeDetail = new StoreDetail();
                storeDetail.setStoreId(store.getId());
                StoreConvertMapper.INSTANCE.applyCompanyDetail(storeCompanyDTO, storeDetail);
                return storeDetailService.save(storeDetail);
            } else {
                StoreConvertMapper.INSTANCE.applyCompanyDetail(storeCompanyDTO, storeDetail);
                return storeDetailService.updateById(storeDetail);
            }
        }
    }

    @Override
    public boolean applySecondStep(StoreBankDTO storeBankDTO) {

        // 过滤店铺银行信息敏感词
        storeBankDTO.setSettlementBankAccountName(
                SensitiveWordsHelper.filter(SensitiveFilterScene.STORE, storeBankDTO.getSettlementBankAccountName()));
        storeBankDTO.setSettlementBankBranchName(
                SensitiveWordsHelper.filter(SensitiveFilterScene.STORE, storeBankDTO.getSettlementBankBranchName()));
        storeBankDTO.setSettlementBankJointName(
                SensitiveWordsHelper.filter(SensitiveFilterScene.STORE, storeBankDTO.getSettlementBankJointName()));
        // 获取当前操作的店铺
        Store store = getStoreByMember();
        // 校验店铺状态
        checkStoreStatus(store);
        StoreDetail storeDetail = storeDetailService.getStoreDetail(store.getId());
        // 设置店铺的银行信息
        StoreConvertMapper.INSTANCE.applyBankDetail(storeBankDTO, storeDetail);
        return storeDetailService.updateById(storeDetail);
    }

    @Override
    public boolean applyThirdStep(StoreOtherInfoDTO storeOtherInfoDTO) {
        // 过滤店铺名称敏感词
        storeOtherInfoDTO.setStoreName(
                SensitiveWordsHelper.filter(SensitiveFilterScene.STORE, storeOtherInfoDTO.getStoreName()));
        // 获取当前操作的店铺
        Store store = getStoreByMember();

        // 校验店铺状态
        checkStoreStatus(store);
        StoreConvertMapper.INSTANCE.applyOtherInfo(storeOtherInfoDTO, store);

        StoreDetail storeDetail = storeDetailService.getStoreDetail(store.getId());
        // 设置店铺的其他信息
        StoreConvertMapper.INSTANCE.applyOtherInfoDetail(storeOtherInfoDTO, storeDetail);
        // 设置店铺经营范围
        storeDetail.setGoodsManagementCategory(storeOtherInfoDTO.getGoodsManagementCategory());
        // 修改店铺详细信息
        storeDetailService.updateById(storeDetail);
        // 设置店铺名称,修改店铺信息
        store.setStoreDisable(StoreStatusEnum.APPLYING.name());
        return storeRepository.updateById(store);
    }

    /**
     * 申请店铺时 对店铺状态进行校验判定
     *
     * @param store 店铺
     */
    private void checkStoreStatus(Store store) {

        // 如果店铺状态为已开启、已关闭、申请中，则抛出异常
        if (store.getStoreDisable().equals(StoreStatusEnum.OPEN.name())
                || store.getStoreDisable().equals(StoreStatusEnum.CLOSED.name())
                || store.getStoreDisable().equals(StoreStatusEnum.APPLYING.name())) {
            throw new ServiceException(ResultCode.STORE_STATUS_ERROR);
        }
    }

    @Override
    public void updateStoreGoodsNum(String storeId, Long num) {
        // 修改店铺商品数量
        storeRepository.updateGoodsNum(storeId, num);
    }

    @Override
    public void updateStoreCollectionNum(CollectionDTO collectionDTO) {
        storeRepository.updateCollection(collectionDTO.getId(), collectionDTO.getNum());
    }

    @Override
    public void storeToClerk() {
        // 清空店铺信息方便重新导入不会有重复数据
        clerkRepository.deleteShopkeepers();
        List<Clerk> clerkList = new ArrayList<>();
        // 遍历已开启的店铺
        for (Store store : storeRepository.listOpenNotDeleted(StoreStatusEnum.OPEN.name())) {
            clerkList.add(new Clerk(store));
        }
        clerkService.saveBatch(clerkList);
    }

    /**
     * 按当前店铺及会员查询足迹，再复用批量SKU缓存读取；保留原有记录范围和结果顺序规则。
     *
     * @param memberId 待查询浏览记录的会员主键
     * @return 足迹中存在的SKU列表
     */
    @Override
    public List<GoodsSku> getToMemberHistory(String memberId) {
        AuthUser currentUser = UserContext.getCurrentUser();
        List<String> skuIdList = new ArrayList<>();
        for (FootPrint footPrint : footprintRepository.listByStoreAndMember(currentUser.getStoreId(), memberId)) {
            if (footPrint.getSkuId() != null) {
                skuIdList.add(footPrint.getSkuId());
            }
        }
        return skuReads.getGoodsSkuByIdFromCache(skuIdList);
    }

    @Override
    public List<Store> listOpenStores() {
        return storeRepository.listOpen(StoreStatusEnum.OPEN.name());
    }

    @Override
    public Store getStoreByMemberId(String memberId) {
        if (Strings.isBlank(memberId)) {
            return null;
        }
        return storeRepository.findByMemberId(memberId).orElse(null);
    }

    /**
     * 获取当前登录操作的店铺
     *
     * @return 店铺信息
     */
    private Store getStoreByMember() {
        if (UserContext.getCurrentUser() == null) {
            return null;
        }
        return storeRepository
                .findByMemberId(UserContext.getCurrentUser().getId())
                .orElse(null);
    }
}
