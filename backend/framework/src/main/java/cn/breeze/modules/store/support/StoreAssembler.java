package cn.breeze.modules.store.support;

import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.store.convert.StoreConvertMapper;
import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.modules.store.entity.dos.StoreDetail;
import cn.breeze.modules.store.entity.dto.AdminStoreApplyDTO;
import cn.breeze.modules.store.entity.enums.StoreStatusEnum;

/**
 * 店铺装配：入驻申请 → 店铺 / 店铺详情。
 *
 * <p>原来这些拷贝写在 {@code Store} 与 {@code StoreDetail} 的构造器里（反射）。
 * 现在搬到服务层，实体保持纯数据，字段级赋值由 MapStruct 生成。
 *
 * @author Bulishi
 */
public final class StoreAssembler {

    private StoreAssembler() {}

    /**
     * 入驻申请 → 店铺详情。
     *
     * @param store 店铺
     * @param dto   入驻申请
     * @return 店铺详情
     */
    public static StoreDetail createDetail(Store store, AdminStoreApplyDTO dto) {
        StoreDetail detail = new StoreDetail();
        detail.setStoreId(store.getId());
        // 设置店铺公司信息、设置店铺银行信息、设置店铺其他信息
        StoreConvertMapper.INSTANCE.applyAdminApply(dto, detail);
        detail.setSettlementDay(cn.breeze.common.utils.DateUtil.date());
        return detail;
    }
    /**
     * 入驻申请 → 店铺。
     *
     * @param member 会员
     * @param dto    入驻申请
     * @return 店铺
     */
    public static Store create(Member member, AdminStoreApplyDTO dto) {
        Store store = new Store();
        StoreConvertMapper.INSTANCE.applyAdminApplyToStore(dto, store);
        store.setMemberId(member.getId());
        store.setMemberName(member.getUsername());
        store.setStoreDisable(StoreStatusEnum.APPLYING.value());
        store.setSelfOperated(false);
        store.setDeliveryScore(5.0);
        store.setServiceScore(5.0);
        store.setDescriptionScore(5.0);
        store.setGoodsNum(0);
        store.setCollectionNum(0);
        store.setSelfPickFlag(false);
        store.setPageShow(false);
        return store;
    }
}
