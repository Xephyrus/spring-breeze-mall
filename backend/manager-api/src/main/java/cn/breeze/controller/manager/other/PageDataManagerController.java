package cn.breeze.controller.manager.other;

import cn.breeze.common.aop.annotation.DemoSite;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.page.convert.PageConvertMapper;
import cn.breeze.modules.page.entity.dos.PageData;
import cn.breeze.modules.page.entity.dto.PageDataDTO;
import cn.breeze.modules.page.entity.vos.PageDataDetailVO;
import cn.breeze.modules.page.entity.vos.PageDataListVO;
import cn.breeze.modules.page.service.PageDataService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,页面设置管理接口
 *
 * @author paulGao
 * @since 2020-05-06 15:18:56
 */
@RestController
@Tag(name = "管理端,页面设置管理接口")
@RequestMapping("/manager/other/pageData")
@RequiredArgsConstructor
@Validated
public class PageDataManagerController {

    private final PageDataService pageDataService;

    @Operation(summary = "获取页面信息")
    @GetMapping("/{id}")
    public ResultMessage<PageDataDetailVO> getPageData(
            @Parameter(description = "页面ID", required = true) @PathVariable String id) {
        return ResultUtil.data(PageConvertMapper.INSTANCE.toPageDataDetailVO(pageDataService.getById(id)));
    }

    @Operation(summary = "添加页面")
    @PostMapping("/add")
    public ResultMessage<PageDataDetailVO> addPageData(@Valid PageData pageData) {
        return ResultUtil.data(PageConvertMapper.INSTANCE.toPageDataDetailVO(pageDataService.addPageData(pageData)));
    }

    @Operation(summary = "修改页面")
    @DemoSite
    @PutMapping("/update/{id}")
    public ResultMessage<PageDataDetailVO> updatePageData(
            @Valid PageData pageData,
            @Parameter(description = "页面ID", required = true) @NotNull @PathVariable String id) {
        pageData.setId(id);
        return ResultUtil.data(PageConvertMapper.INSTANCE.toPageDataDetailVO(pageDataService.updatePageData(pageData)));
    }

    @Operation(summary = "页面列表")
    @GetMapping("/pageDataList")
    public ResultMessage<IPage<PageDataListVO>> pageDataList(PageVO pageVO, PageDataDTO pageDataDTO) {
        return ResultUtil.data(pageDataService.getPageDataList(pageVO, pageDataDTO));
    }

    @Operation(summary = "发布页面")
    @PutMapping("/release/{id}")
    @DemoSite
    public ResultMessage<PageDataDetailVO> release(
            @Parameter(description = "页面ID", required = true) @PathVariable String id) {
        return ResultUtil.data(PageConvertMapper.INSTANCE.toPageDataDetailVO(pageDataService.releasePageData(id)));
    }

    @Operation(summary = "删除页面")
    @DemoSite
    @DeleteMapping("/remove/{id}")
    public ResultMessage<Object> remove(@Parameter(description = "页面ID", required = true) @PathVariable String id) {
        return ResultUtil.data(pageDataService.removePageData(id));
    }
}
