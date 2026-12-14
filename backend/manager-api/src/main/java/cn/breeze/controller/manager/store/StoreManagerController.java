package cn.breeze.controller.manager.store;

import cn.breeze.common.aop.annotation.DemoSite;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.entity.dto.ClerkQueryDTO;
import cn.breeze.modules.member.entity.vo.ClerkVO;
import cn.breeze.modules.member.service.ClerkService;
import cn.breeze.modules.store.convert.StoreConvertMapper;
import cn.breeze.modules.store.entity.dto.AdminStoreApplyDTO;
import cn.breeze.modules.store.entity.dto.StoreEditDTO;
import cn.breeze.modules.store.entity.vos.StoreDetailVO;
import cn.breeze.modules.store.entity.vos.StoreManagementCategoryVO;
import cn.breeze.modules.store.entity.vos.StoreSearchParams;
import cn.breeze.modules.store.entity.vos.StoreVO;
import cn.breeze.modules.store.service.StoreDetailService;
import cn.breeze.modules.store.service.StoreService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,店铺管理接口
 *
 * @author Bulbasaur
 * @since 2020/12/6 16:09
 */
@Tag(name = "管理端,店铺管理接口")
@RestController
@RequestMapping("/manager/store/store")
@RequiredArgsConstructor
public class StoreManagerController {

    /**
     * 店铺
     */
    private final StoreService storeService;
    /**
     * 店铺详情
     */
    private final StoreDetailService storeDetailService;
    /**
     * 店员
     */
    private final ClerkService clerkService;

    @Operation(summary = "获取店铺分页列表")
    @GetMapping("/all")
    public ResultMessage<List<StoreVO>> getAll() {
        return ResultUtil.data(storeService.listOpenStores().stream()
                .map(StoreConvertMapper.INSTANCE::toStoreVO)
                .toList());
    }

    @Operation(summary = "获取店铺分页列表")
    @Parameter(name = "entity", description = "店铺查询参数", required = true)
    @Parameter(name = "page", description = "分页参数", required = true)
    @GetMapping
    public ResultMessage<IPage<StoreVO>> getByPage(StoreSearchParams entity, PageVO page) {
        return ResultUtil.data(storeService.findByConditionPage(entity, page));
    }

    @Operation(summary = "获取店铺详情")
    @Parameter(name = "storeId", description = "店铺ID", required = true)
    @GetMapping("/get/detail/{storeId}")
    public ResultMessage<StoreDetailVO> detail(@PathVariable String storeId) {
        // todo 对于刚提交审核的信息需要等待缓存失效后才能操作,否则缓存信息还在
        return ResultUtil.data(storeDetailService.getStoreDetailVO(storeId));
    }

    @Operation(summary = "添加店铺")
    @Parameter(name = "adminStoreApplyDTO", description = "店铺申请参数", required = true)
    @PostMapping("/add")
    public ResultMessage<StoreVO> add(@Valid AdminStoreApplyDTO adminStoreApplyDTO) {
        return ResultUtil.data(StoreConvertMapper.INSTANCE.toStoreVO(storeService.add(adminStoreApplyDTO)));
    }

    @Operation(summary = "编辑店铺")
    @Parameter(name = "storeId", description = "店铺ID", required = true)
    @Parameter(name = "storeEditDTO", description = "店铺编辑参数", required = true)
    @PutMapping("/edit/{id}")
    public ResultMessage<StoreVO> edit(@PathVariable String id, @Valid StoreEditDTO storeEditDTO) {
        storeEditDTO.setStoreId(id);
        return ResultUtil.data(StoreConvertMapper.INSTANCE.toStoreVO(storeService.edit(storeEditDTO)));
    }

    @Operation(summary = "审核店铺申请")
    @Parameter(name = "passed", description = "是否通过审核 0 通过 1 拒绝 编辑操作则不需传递", required = true)
    @Parameter(name = "id", description = "店铺id", required = true)
    @PutMapping("/audit/{id}/{passed}")
    public ResultMessage<Object> audit(@PathVariable String id, @PathVariable Integer passed) {
        storeService.audit(id, passed);
        return ResultUtil.success();
    }

    @DemoSite
    @Operation(summary = "关闭店铺")
    @Parameter(name = "id", description = "店铺id", required = true)
    @PutMapping("/disable/{id}")
    public ResultMessage<Object> disable(@PathVariable String id) {
        storeService.disable(id);
        return ResultUtil.success();
    }

    @Operation(summary = "开启店铺")
    @Parameter(name = "id", description = "店铺id", required = true)
    @PutMapping("/enable/{id}")
    public ResultMessage<Object> enable(@PathVariable String id) {
        storeService.enable(id);
        return ResultUtil.success();
    }

    @Operation(summary = "查询一级分类列表")
    @Parameter(name = "storeId", description = "店铺id", required = true)
    @GetMapping("/managementCategory/{storeId}")
    public ResultMessage<List<StoreManagementCategoryVO>> firstCategory(@PathVariable String storeId) {
        return ResultUtil.data(this.storeDetailService.goodsManagementCategory(storeId));
    }

    @Operation(summary = "根据客户id查询店铺信息")
    @Parameter(name = "memberId", description = "客户id", required = true)
    @GetMapping("/{memberId}/member")
    public ResultMessage<StoreVO> getByMemberId(@Valid @PathVariable String memberId) {
        return ResultUtil.data(StoreConvertMapper.INSTANCE.toStoreVO(storeService.getStoreByMemberId(memberId)));
    }

    @Operation(summary = "获取店铺店员分页列表")
    @Parameter(name = "storeId", description = "店铺ID", required = true)
    @GetMapping("/clerk/{storeId}")
    public ResultMessage<IPage<ClerkVO>> clerkPage(
            @PathVariable String storeId, ClerkQueryDTO clerkQueryDTO, PageVO page) {
        clerkQueryDTO.setStoreId(storeId);
        return ResultUtil.data(clerkService.clerkForPageByStore(page, clerkQueryDTO));
    }

    @Operation(summary = "将所有店铺导入店员表")
    @PostMapping("store/to/clerk")
    public ResultMessage<Object> storeToClerk() {
        this.storeService.storeToClerk();
        return ResultUtil.success();
    }
}
