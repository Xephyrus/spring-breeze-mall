package cn.breeze.controller.seller.settings;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.store.convert.StoreConvertMapper;
import cn.breeze.modules.store.entity.dos.StoreAddress;
import cn.breeze.modules.store.entity.dto.StoreAddressSaveDTO;
import cn.breeze.modules.store.entity.vos.StoreAddressVO;
import cn.breeze.modules.store.service.StoreAddressService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端,商家地址（自提点）接口
 *
 * @author Bulbasaur
 * @since 2020/11/22 14:23
 */
@RestController
@Tag(name = "店铺端,商家地址（自提点）接口")
@RequestMapping("/store/member/storeAddress")
@RequiredArgsConstructor
public class StoreAddressController {

    /**
     * 店铺自提点
     */
    private final StoreAddressService storeAddressService;

    @Operation(description = "获取商家自提点分页")
    @GetMapping
    public ResultMessage<IPage<StoreAddressVO>> get(PageVO pageVo) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        return ResultUtil.data(storeAddressService
                .getStoreAddress(storeId, pageVo)
                .convert(StoreConvertMapper.INSTANCE::toStoreAddressVO));
    }

    @Operation(description = "获取商家自提点信息")
    @Parameter(name = "id", description = "自提点ID", required = true)
    @GetMapping("/{id}")
    public ResultMessage<StoreAddressVO> get(@PathVariable String id) {
        StoreAddress address =
                OperationalJudgment.judgment(storeAddressService.getById(id), o -> null, o -> o.getStoreId());
        return ResultUtil.data(StoreConvertMapper.INSTANCE.toStoreAddressVO(address));
    }

    @Operation(description = "添加")
    @PostMapping
    public ResultMessage<StoreAddressVO> add(@Valid StoreAddressSaveDTO dto) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        StoreAddress storeAddress = StoreConvertMapper.INSTANCE.toStoreAddressEntity(dto);
        storeAddress.setStoreId(storeId);
        storeAddressService.save(storeAddress);
        return ResultUtil.data(StoreConvertMapper.INSTANCE.toStoreAddressVO(storeAddress));
    }

    @Operation(description = "编辑")
    @Parameter(name = "id", description = "自提点ID", required = true)
    @PutMapping("/{id}")
    public ResultMessage<StoreAddressVO> edit(@PathVariable String id, @Valid StoreAddressSaveDTO dto) {
        OperationalJudgment.judgment(storeAddressService.getById(id), o -> null, o -> o.getStoreId());
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        StoreAddress storeAddress = StoreConvertMapper.INSTANCE.toStoreAddressEntity(dto);
        storeAddress.setId(id);
        storeAddress.setStoreId(storeId);
        storeAddressService.updateById(storeAddress);
        return ResultUtil.data(StoreConvertMapper.INSTANCE.toStoreAddressVO(storeAddress));
    }

    @Operation(description = "删除")
    @Parameter(name = "id", description = "自提点ID", required = true)
    @DeleteMapping("/{id}")
    public ResultMessage<Object> delByIds(@PathVariable String id) {
        OperationalJudgment.judgment(storeAddressService.getById(id), o -> null, o -> o.getStoreId());
        storeAddressService.removeStoreAddress(id);
        return ResultUtil.success();
    }
}
