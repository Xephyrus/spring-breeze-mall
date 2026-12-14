package cn.breeze.controller.seller.other;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.service.StoreLogisticsService;
import cn.breeze.modules.store.entity.dto.StoreLogisticsCustomerDTO;
import cn.breeze.modules.system.convert.SystemConvertMapper;
import cn.breeze.modules.system.entity.dos.Setting;
import cn.breeze.modules.system.entity.dto.LogisticsSetting;
import cn.breeze.modules.system.entity.enums.SettingEnum;
import cn.breeze.modules.system.entity.vo.StoreLogisticsDetailVO;
import cn.breeze.modules.system.entity.vo.StoreLogisticsVO;
import cn.breeze.modules.system.service.SettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端,物流公司接口
 *
 * @author Bulbasaur
 * @since 2020/11/22 14:23
 */
@RestController
@Tag(name = "店铺端,物流公司接口")
@RequestMapping("/store/other/logistics")
@RequiredArgsConstructor
public class LogisticsStoreController {

    /**
     * 物流公司
     */
    private final StoreLogisticsService storeLogisticsService;

    private final SettingService settingService;

    @Operation(description = "获取商家物流公司列表，如果已选择则checked有值")
    @GetMapping
    public ResultMessage<List<StoreLogisticsVO>> get() {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        // 获取已开启的物流公司
        List<StoreLogisticsVO> storeLogistics = storeLogisticsService.getOpenStoreLogistics(storeId);
        // 获取未开启的物流公司
        List<StoreLogisticsVO> closeStoreLogistics = storeLogisticsService.getCloseStoreLogistics(storeId);
        storeLogistics.addAll(closeStoreLogistics);
        return ResultUtil.data(storeLogistics);
    }

    @Operation(description = "获取商家已选择物流公司列表")
    @GetMapping("/getChecked")
    public ResultMessage<List<StoreLogisticsVO>> getChecked() {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        return ResultUtil.data(storeLogisticsService.getStoreSelectedLogistics(storeId));
    }

    @Operation(description = "选择物流公司")
    @Parameter(name = "logisticsId", description = "物流公司ID", required = true)
    @PostMapping("/{logisticsId}")
    public ResultMessage<StoreLogisticsDetailVO> checked(
            @PathVariable String logisticsId, @RequestBody StoreLogisticsCustomerDTO storeLogisticsCustomerDTO) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        return ResultUtil.data(SystemConvertMapper.INSTANCE.toStoreLogisticsDetailVO(
                storeLogisticsService.add(logisticsId, storeId, storeLogisticsCustomerDTO)));
    }

    @Operation(description = "取消选择物流公司")
    @Parameter(name = "id", description = "物流公司ID", required = true)
    @DeleteMapping("/{id}")
    public ResultMessage<Object> cancel(@PathVariable String id) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        boolean remove = storeLogisticsService.removeStoreLogistics(id, storeId);
        return ResultUtil.data(remove);
    }

    @Operation(description = "修改电子面单参数")
    @Parameter(name = "logisticsId", description = "物流公司ID", required = true)
    @PutMapping("/{logisticsId}/updateStoreLogistics")
    public ResultMessage<StoreLogisticsDetailVO> updateStoreLogistics(
            @PathVariable String logisticsId, StoreLogisticsCustomerDTO storeLogisticsCustomerDTO) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        return ResultUtil.data(SystemConvertMapper.INSTANCE.toStoreLogisticsDetailVO(
                storeLogisticsService.update(logisticsId, storeId, storeLogisticsCustomerDTO)));
    }

    @Operation(description = "获取商家已选择物流公司并且使用电子面单列表")
    @GetMapping("/getCheckedFaceSheet")
    public ResultMessage<List<StoreLogisticsVO>> getCheckedFaceSheet() {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        return ResultUtil.data(storeLogisticsService.getStoreSelectedLogisticsUseFaceSheet(storeId));
    }

    @Operation(description = "获取店铺-物流公司详细信息")
    @Parameter(name = "logisticsId", description = "物流公司ID", required = true)
    @GetMapping("/{logisticsId}/getStoreLogistics")
    public ResultMessage<StoreLogisticsDetailVO> getStoreLogistics(@PathVariable String logisticsId) {
        return ResultUtil.data(SystemConvertMapper.INSTANCE.toStoreLogisticsDetailVO(
                storeLogisticsService.getStoreLogisticsInfo(logisticsId)));
    }

    @Operation(description = "获取IM接口前缀")
    @GetMapping("/setting")
    public ResultMessage<String> getUrl() {
        String logisticsType;
        try {
            Setting logisticsSettingVal = settingService.get(SettingEnum.LOGISTICS_SETTING.name());
            LogisticsSetting logisticsSetting =
                    JsonUtil.parseObject(logisticsSettingVal.getSettingValue(), LogisticsSetting.class);
            logisticsType = logisticsSetting.getType();
        } catch (Exception e) {
            throw new ServiceException(ResultCode.ORDER_LOGISTICS_ERROR);
        }
        return ResultUtil.data(logisticsType);
    }
}
