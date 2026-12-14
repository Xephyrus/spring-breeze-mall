package cn.breeze.controller.store;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.goods.entity.vos.StoreGoodsLabelVO;
import cn.breeze.modules.goods.service.StoreGoodsLabelService;
import cn.breeze.modules.store.convert.StoreConvertMapper;
import cn.breeze.modules.store.entity.dto.StoreBankDTO;
import cn.breeze.modules.store.entity.dto.StoreCompanyDTO;
import cn.breeze.modules.store.entity.dto.StoreOtherInfoDTO;
import cn.breeze.modules.store.entity.enums.StoreStatusEnum;
import cn.breeze.modules.store.entity.vos.*;
import cn.breeze.modules.store.service.StoreDetailService;
import cn.breeze.modules.store.service.StoreService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 买家端,店铺接口
 *
 * @author Bulbasaur
 * @since 2020/11/17 2:32 下午
 */
@RestController
@RequestMapping("/buyer/store/store")
@Tag(name = "买家端,店铺接口")
@RequiredArgsConstructor
@Validated
public class StoreBuyerController {

    /**
     * 店铺
     */
    private final StoreService storeService;
    /**
     * 店铺商品分类
     */
    private final StoreGoodsLabelService storeGoodsLabelService;
    /**
     * 店铺详情
     */
    private final StoreDetailService storeDetailService;

    @Operation(summary = "获取店铺列表分页")
    @GetMapping
    public ResultMessage<IPage<StorePublicVO>> getByPage(StoreSearchParams entity, PageVO page) {
        // 买家端只展示营业中的店铺：关闭店、待审核店都不应透出。
        // 不能信任前端传入的 storeDisable（否则手动拼参数就能查到已关闭店铺），这里强制收敛。
        StoreSearchParams queryParams = entity != null ? entity : new StoreSearchParams();
        queryParams.setStoreDisable(StoreStatusEnum.OPEN.name());
        return ResultUtil.data(storeService
                .findByConditionPage(queryParams, page)
                .convert(StoreConvertMapper.INSTANCE::toPublicVOFromStoreVO));
    }

    @GetMapping("/store")
    @Operation(summary = "im-获取店铺信息")
    public ResultMessage<StorePublicVO> getStoreUser() {
        AuthUser authUser = UserContext.getCurrentUser();
        return ResultUtil.data(StoreConvertMapper.INSTANCE.toPublicVO(storeService.getById(authUser.getStoreId())));
    }

    @GetMapping("/store/{storeId}")
    @Parameter(name = "storeId", description = "店铺Id", required = true)
    @Operation(summary = "im-店铺ID获取店铺信息")
    public ResultMessage<StorePublicVO> getStoreUserDetail(@PathVariable String storeId) {
        // 该接口在匿名白名单里（/buyer/store/**），只返回公开字段，敏感字段由 VO 结构保证不会出现
        return ResultUtil.data(StoreConvertMapper.INSTANCE.toPublicVO(storeService.getById(storeId)));
    }

    @Operation(summary = "通过id获取店铺信息")
    @Parameter(name = "id", description = "店铺ID", required = true)
    @GetMapping("/get/detail/{id}")
    public ResultMessage<StoreBasicInfoVO> detail(@NotNull @PathVariable String id) {
        return ResultUtil.data(storeDetailService.getStoreBasicInfoDTO(id));
    }

    @Operation(summary = "通过id获取店铺详细信息-营业执照")
    @Parameter(name = "id", description = "店铺ID", required = true)
    @GetMapping("/get/licencePhoto/{id}")
    public ResultMessage<StoreOtherVO> licencePhoto(@NotNull @PathVariable String id) {
        return ResultUtil.data(storeDetailService.getStoreOtherVO(id));
    }

    @Operation(summary = "通过id获取店铺商品分类")
    @Parameters({@Parameter(name = "id", description = "店铺ID", required = true)})
    @GetMapping("/label/get/{id}")
    public ResultMessage<List<StoreGoodsLabelVO>> storeGoodsLabel(@NotNull @PathVariable String id) {
        return ResultUtil.data(storeGoodsLabelService.listByStoreId(id));
    }

    @Operation(summary = "申请店铺第一步-填写企业信息")
    @PutMapping("/apply/first")
    public ResultMessage<Object> applyFirstStep(StoreCompanyDTO storeCompanyDTO) {
        storeService.applyFirstStep(storeCompanyDTO);
        return ResultUtil.success();
    }

    @Operation(summary = "申请店铺第二步-填写银行信息")
    @PutMapping("/apply/second")
    public ResultMessage<Object> applyFirstStep(StoreBankDTO storeBankDTO) {
        storeService.applySecondStep(storeBankDTO);
        return ResultUtil.success();
    }

    @Operation(summary = "申请店铺第三步-填写其他信息")
    @PutMapping("/apply/third")
    public ResultMessage<Object> applyFirstStep(StoreOtherInfoDTO storeOtherInfoDTO) {
        storeService.applyThirdStep(storeOtherInfoDTO);
        return ResultUtil.success();
    }

    @Operation(summary = "获取当前登录客户的店铺信息-入驻店铺")
    @GetMapping("/apply")
    public ResultMessage<StoreDetailVO> apply() {
        return ResultUtil.data(storeDetailService.getStoreDetailVOByMemberId(
                UserContext.getCurrentUser().getId()));
    }
}
