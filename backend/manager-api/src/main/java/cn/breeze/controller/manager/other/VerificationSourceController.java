package cn.breeze.controller.manager.other;

import cn.breeze.common.aop.annotation.DemoSite;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.verification.convert.VerificationConvertMapper;
import cn.breeze.modules.verification.entity.dos.VerificationSource;
import cn.breeze.modules.verification.entity.vo.VerificationSourceVO;
import cn.breeze.modules.verification.service.VerificationService;
import cn.breeze.modules.verification.service.VerificationSourceService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,验证码资源维护接口
 *
 * @author Chopper
 * @since 2020/12/7 11:33
 */
@RestController
@Tag(name = "管理端,验证码资源维护接口")
@RequestMapping("/manager/other/verificationSource")
@RequiredArgsConstructor
public class VerificationSourceController {

    private final VerificationSourceService verificationSourceService;

    private final VerificationService verificationService;

    @GetMapping("/{id}")
    @Operation(summary = "查看验证码资源维护详情")
    public ResultMessage<VerificationSourceVO> get(@PathVariable String id) {

        VerificationSource verificationSource = verificationSourceService.getById(id);
        return ResultUtil.data(VerificationConvertMapper.INSTANCE.toVerificationSourceVO(verificationSource));
    }

    @GetMapping
    @Operation(summary = "分页获取验证码资源维护")
    public ResultMessage<IPage<VerificationSourceVO>> getByPage(
            VerificationSource entity, SearchVO searchVo, PageVO page) {
        IPage<VerificationSource> data = verificationSourceService.getByPage(entity, searchVo, page);
        return ResultUtil.data(data.convert(VerificationConvertMapper.INSTANCE::toVerificationSourceVO));
    }

    @PostMapping
    @Operation(summary = "新增验证码资源维护")
    @Parameter(description = "验证码资源信息", required = true)
    @DemoSite
    public ResultMessage<VerificationSourceVO> save(VerificationSource verificationSource) {

        verificationService.checkCreateVerification(verificationSource.getType(), verificationSource.getResource());
        verificationSourceService.save(verificationSource);
        verificationSourceService.initCache();
        return ResultUtil.data(VerificationConvertMapper.INSTANCE.toVerificationSourceVO(verificationSource));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新验证码资源维护")
    @DemoSite
    public ResultMessage<VerificationSourceVO> update(
            @Parameter(description = "验证码资源ID", required = true) @PathVariable String id,
            VerificationSource verificationSource) {
        verificationSource.setId(id);
        verificationService.checkCreateVerification(verificationSource.getType(), verificationSource.getResource());
        verificationSourceService.updateById(verificationSource);
        verificationSourceService.initCache();
        return ResultUtil.data(VerificationConvertMapper.INSTANCE.toVerificationSourceVO(verificationSource));
    }

    @DeleteMapping("/{ids}")
    @Parameter(description = "验证码资源ID列表", required = true)
    @Operation(summary = "删除验证码资源维护")
    @DemoSite
    public ResultMessage<Object> delAllByIds(@PathVariable List<String> ids) {

        verificationSourceService.removeByIds(ids);
        verificationSourceService.initCache();
        return ResultUtil.success();
    }
}
