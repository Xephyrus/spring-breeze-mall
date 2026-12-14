package cn.breeze.controller.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.when;

import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.modules.store.entity.vos.StorePublicVO;
import cn.breeze.modules.store.service.StoreService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

        ResultMessage<StorePublicVO> result = controller.getStoreUserDetail("store-1");
        StorePublicVO returned = result.getResult();

        // 公开字段保留
        assertEquals("示例店铺", returned.getStoreName());
        assertEquals("/files/logo.png", returned.getStoreLogo());
        assertEquals("店铺简介", returned.getStoreDesc());
        // 敏感字段在 VO 上根本不存在：序列化结果里也不可能有（用 JSON 断言兜底）
        String json = cn.breeze.common.utils.JsonUtil.toJson(result);
        assertFalse(json.contains("yzf-sign"));
        assertFalse(json.contains("yzf-mp-sign"));
        assertFalse(json.contains("merchant-euid"));
        assertFalse(json.contains("member-1"));
        assertFalse(json.contains("商户名"));
        assertFalse(json.contains("storeEndTime"));
    }
}
