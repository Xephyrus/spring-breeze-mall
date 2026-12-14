package cn.breeze.controller.member;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.entity.dto.FootPrintQueryParams;
import cn.breeze.modules.member.service.FootprintService;
import cn.breeze.modules.search.convert.SearchConvertMapper;
import cn.breeze.modules.search.entity.vo.GoodsIndexVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 买家端,浏览历史接口
 *
 * @author Chopper
 * @since 2020/11/16 10:06 下午
 */
@RestController
@Tag(name = "买家端,浏览历史接口")
@RequestMapping("/buyer/member/footprint")
@RequiredArgsConstructor
@Validated
public class FootprintController {

    /**
     * 客户足迹
     */
    private final FootprintService footprintService;

    @Operation(summary = "分页获取")
    @GetMapping
    public ResultMessage<IPage<GoodsIndexVO>> getByPage(FootPrintQueryParams params) {
        params.setMemberId(UserContext.getCurrentUser().getId());
        return ResultUtil.data(
                footprintService.footPrintPage(params).convert(SearchConvertMapper.INSTANCE::toGoodsIndexVO));
    }

    @Operation(summary = "根据id删除")
    @Parameter(name = "ids", description = "商品ID", required = true)
    @DeleteMapping("/delByIds/{ids}")
    public ResultMessage<Object> delAllByIds(@NotNull(message = "商品ID不能为空") @PathVariable("ids") List<String> ids) {
        footprintService.deleteByIds(ids);
        return ResultUtil.success();
    }

    @Operation(summary = "清空足迹")
    @DeleteMapping
    public ResultMessage<Object> deleteAll() {
        footprintService.clean();
        return ResultUtil.success();
    }

    @Operation(summary = "获取当前客户足迹数量")
    @GetMapping("/getFootprintNum")
    public ResultMessage<Object> getFootprintNum() {
        return ResultUtil.data(footprintService.getFootprintNum());
    }

    @GetMapping("/history")
    @Operation(summary = "获取客户的历史足迹")
    public ResultMessage<IPage<GoodsIndexVO>> getMemberHistory(FootPrintQueryParams params) {
        // 强制使用当前登录用户ID，防止查看他人足迹；不传 memberId 时也不会泄露全平台数据
        params.setMemberId(UserContext.getCurrentUser().getId());
        return ResultUtil.data(
                footprintService.footPrintPage(params).convert(SearchConvertMapper.INSTANCE::toGoodsIndexVO));
    }
}
