package cn.breeze.controller.seller.goods;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.goods.convert.GoodsConvertMapper;
import cn.breeze.modules.goods.entity.vos.GoodsUnitVO;
import cn.breeze.modules.goods.service.GoodsUnitService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店铺端,商品计量单位接口
 *
 * @author Bulbasaur
 * @since 2020/11/26 16:15
 */
@RestController
@Tag(name = "店铺端,商品计量单位接口")
@RequestMapping("/store/goods/goodsUnit")
@RequiredArgsConstructor
public class GoodsUnitStoreController {
    private final GoodsUnitService goodsUnitService;

    @Operation(summary = "分页获取商品计量单位")
    @GetMapping
    public ResultMessage<IPage<GoodsUnitVO>> getByPage(PageVO pageVO) {
        return ResultUtil.data(
                goodsUnitService.page(PageUtil.initPage(pageVO)).convert(GoodsConvertMapper.INSTANCE::toGoodsUnitVO));
    }
}
