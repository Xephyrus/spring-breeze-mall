package cn.breeze.controller.seller.settings;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.store.entity.dto.StoreAfterSaleAddressDTO;
import cn.breeze.modules.store.entity.dto.StoreDeliverGoodsAddressDTO;
import cn.breeze.modules.store.entity.dto.StoreSettingDTO;
import cn.breeze.modules.store.entity.vos.StoreDetailVO;
import cn.breeze.modules.store.entity.vos.StoreVO;
import cn.breeze.modules.store.service.StoreDetailService;
import cn.breeze.modules.store.service.StoreService;
import cn.breeze.modules.wechat.util.WechatMpCodeUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店铺端,店铺设置接口
 *
 * @author Bulbasaur
 * @since 2020/11/22 14:23
 */
@RestController
@Tag(name = "店铺端,店铺设置接口")
@RequestMapping("/store/settings/storeSettings")
@RequiredArgsConstructor
public class StoreSettingsController {

    /**
     * 店铺
     */
    private final StoreService storeService;
    /**
     * 店铺详情
     */
    private final StoreDetailService storeDetailService;

    private final WechatMpCodeUtil wechatMpCodeUtil;

    @Operation(summary = "当前店铺首页小程序葵花码")
    @GetMapping("/mp-qrcode")
    public ResultMessage<String> mpQrcode() {
        AuthUser user = UserContext.getCurrentUser();
        if (user == null || Strings.isBlank(user.getStoreId())) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        String storeId = user.getStoreId();
        try {
            // unlimited 的 scene 走短链，扫码后店铺页用 scene 换回 id
            return ResultUtil.data(wechatMpCodeUtil.createCode("pages/product/shopPage", "id=" + storeId));
        } catch (Exception e) {
            return ResultUtil.data(wechatMpCodeUtil.createQrCode("pages/product/shopPage?id=" + storeId));
        }
    }

    @Operation(description = "获取商家设置")
    @GetMapping
    public ResultMessage<StoreVO> get() {
        // 获取当前登录商家内容
        return ResultUtil.data(storeService.getStoreDetail());
    }

    /**
     * 获取当前登录商家入驻详情信息
     *
     * @return 店铺详细VO
     */
    @Operation(summary = "获取当前商家入驻详情")
    @GetMapping("/storeDetail")
    public ResultMessage<StoreDetailVO> getStoreDetail() {
        AuthUser user = UserContext.getCurrentUser();
        if (user == null || Strings.isBlank(user.getStoreId())) {
            throw new ServiceException(ResultCode.USER_NOT_LOGIN);
        }
        return ResultUtil.data(storeDetailService.getStoreDetailVO(user.getStoreId()));
    }

    @Operation(description = "修改商家设置")
    @Parameter(name = "storeSettingDTO", description = "商家设置DTO", required = true)
    @PutMapping
    public ResultMessage<Object> edit(@Valid StoreSettingDTO storeSettingDTO) {
        // 修改商家设置
        Boolean result = storeDetailService.editStoreSetting(storeSettingDTO);
        return ResultUtil.data(result);
    }

    @Operation(description = "修改商家设置")
    @Parameter(name = "merchantEuid", description = "商家EUID", required = true)
    @PutMapping("/merchantEuid")
    public ResultMessage<Object> edit(String merchantEuid) {
        // 修改UDESK设置
        Boolean result = storeDetailService.editMerchantEuid(merchantEuid);
        return ResultUtil.data(result);
    }

    @Operation(description = "获取商家退货收件地址")
    @GetMapping("/storeAfterSaleAddress")
    public ResultMessage<StoreAfterSaleAddressDTO> getStoreAfterSaleAddress() {
        // 获取当前登录商家内容
        return ResultUtil.data(storeDetailService.getStoreAfterSaleAddressDTO());
    }

    @Operation(description = "修改商家退货收件地址")
    @Parameter(name = "storeAfterSaleAddressDTO", description = "商家退货收件地址DTO", required = true)
    @PutMapping("/storeAfterSaleAddress")
    public ResultMessage<Object> editStoreAfterSaleAddress(@Valid StoreAfterSaleAddressDTO storeAfterSaleAddressDTO) {
        // 修改商家退货收件地址
        boolean result = storeDetailService.editStoreAfterSaleAddressDTO(storeAfterSaleAddressDTO);
        return ResultUtil.data(result);
    }

    @Operation(description = "获取商家发货地址")
    @GetMapping("/storeDeliverGoodsAddress")
    public ResultMessage<StoreDeliverGoodsAddressDTO> getStoreDeliverGoodsAddress() {
        return ResultUtil.data(storeDetailService.getStoreDeliverGoodsAddressDto());
    }

    @Operation(description = "修改商家发货地址")
    @Parameter(name = "storeDeliverGoodsAddressDTO", description = "商家发货地址DTO", required = true)
    @PutMapping("/storeDeliverGoodsAddress")
    public ResultMessage<Object> editStoreDeliverGoodsAddress(
            @Valid StoreDeliverGoodsAddressDTO storeDeliverGoodsAddressDTO) {
        // 修改商家退货收件地址
        boolean result = storeDetailService.editStoreDeliverGoodsAddressDTO(storeDeliverGoodsAddressDTO);
        return ResultUtil.data(result);
    }
}
