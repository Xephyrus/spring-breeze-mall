package cn.lili.controller.store;

import cn.lili.common.vo.ResultMessage;
import cn.lili.modules.store.entity.dos.Store;
import cn.lili.modules.store.service.StoreService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

/**
 * 匿名可访问的店铺信息接口的字段收敛测试。
 *
 * <p>`/buyer/store/**` 在买家端白名单里，未登录也能访问。该接口直接返回 `Store` 实体，
 * 实体里带着 memberId（可关联会员）、yzfSign / yzfMpSign / merchantEuid（支付渠道标识），
 * 这些都不应该出现在匿名响应里；但店铺名、logo、简介等展示字段必须保留。
 *
 * @author Bulishi
 */
@ExtendWith(MockitoExtension.class)
class StoreBuyerControllerSecurityTest {

    @InjectMocks
    private StoreBuyerController controller;

    @Mock
    private StoreService storeService;

    @Test
    @DisplayName("匿名可访问的店铺详情不返回商户标识字段，但保留展示字段")
    void publicStoreDetailHidesMerchantIdentifiers() {
        Store store = new Store();
        store.setId("store-1");
        store.setStoreName("示例店铺");
        store.setStoreLogo("/files/logo.png");
        store.setStoreDesc("店铺简介");
        store.setMemberId("member-1");
        store.setMemberName("商户名");
        store.setYzfSign("yzf-sign");
        store.setYzfMpSign("yzf-mp-sign");
        store.setMerchantEuid("merchant-euid");
        store.setStoreAddressIdPath("1,2,3");
        store.setStoreEndTime(new java.util.Date());
        when(storeService.getById("store-1")).thenReturn(store);

        ResultMessage<Store> result = controller.getStoreUserDetail("store-1");
        Store returned = result.getResult();

        assertEquals("示例店铺", returned.getStoreName());
        assertEquals("/files/logo.png", returned.getStoreLogo());
        assertEquals("店铺简介", returned.getStoreDesc());
        assertNull(returned.getMemberId());
        assertNull(returned.getMemberName());
        assertNull(returned.getYzfSign());
        assertNull(returned.getYzfMpSign());
        assertNull(returned.getMerchantEuid());
        assertNull(returned.getStoreAddressIdPath());
        assertNull(returned.getStoreEndTime());
    }
}
