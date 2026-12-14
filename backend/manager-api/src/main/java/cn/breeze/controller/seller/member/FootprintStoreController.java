package cn.breeze.controller.seller.member;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.entity.dto.FootPrintQueryParams;
import cn.breeze.modules.member.service.FootprintService;
import cn.breeze.modules.search.convert.SearchConvertMapper;
import cn.breeze.modules.search.entity.vo.GoodsIndexVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商家端,浏览历史接口
 *
 * @author chc
 * @since 2022/6/2114:46
 */
@RestController
@Tag(name = "商家端,浏览历史接口")
@RequestMapping("/store/member/footprint")
@RequiredArgsConstructor
public class FootprintStoreController {

    /**
     * 客户足迹
     */
    private final FootprintService footprintService;

    @Operation(summary = "分页获取")
    @GetMapping
    public ResultMessage<IPage<GoodsIndexVO>> getByPage(FootPrintQueryParams params) {
        return ResultUtil.data(
                footprintService.footPrintPage(params).convert(SearchConvertMapper.INSTANCE::toGoodsIndexVO));
    }
}
