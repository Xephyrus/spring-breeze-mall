package cn.breeze.controller.manager.message;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.message.convert.MessageConvertMapper;
import cn.breeze.modules.message.entity.dos.MemberMessage;
import cn.breeze.modules.message.entity.vo.MemberMessageVO;
import cn.breeze.modules.message.entity.vos.MemberMessageQueryVO;
import cn.breeze.modules.message.service.MemberMessageService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端,客户消息管理接口
 *
 * @author pikachu
 * @since 2020/12/6 16:09
 */
@RestController
@Tag(name = "管理端,客户消息管理接口")
@RequestMapping("/manager/other/memberMessage")
@RequiredArgsConstructor
public class MemberMessageManagerController {
    private final MemberMessageService memberMessageService;

    @GetMapping
    @Operation(summary = "多条件分页获取")
    @Parameter(name = "memberMessageQueryVO", description = "客户消息查询VO")
    @Parameter(name = "pageVo", description = "分页参数")
    public ResultMessage<IPage<MemberMessageVO>> getByCondition(
            MemberMessageQueryVO memberMessageQueryVO, PageVO pageVo) {
        IPage<MemberMessage> page = memberMessageService.getPage(memberMessageQueryVO, pageVo);
        return ResultUtil.data(page.convert(MessageConvertMapper.INSTANCE::toMemberMessageVO));
    }
}
