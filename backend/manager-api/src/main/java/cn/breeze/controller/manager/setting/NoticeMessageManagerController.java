package cn.breeze.controller.manager.setting;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.enums.SwitchEnum;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.message.convert.MessageConvertMapper;
import cn.breeze.modules.message.entity.dos.NoticeMessage;
import cn.breeze.modules.message.entity.dto.NoticeMessageDetailDTO;
import cn.breeze.modules.message.entity.enums.NoticeMessageParameterEnum;
import cn.breeze.modules.message.service.NoticeMessageService;
import cn.breeze.modules.system.convert.SystemConvertMapper;
import cn.breeze.modules.system.entity.vo.NoticeMessageVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,客户站内信管理接口
 *
 * @author Chopper
 * @since 2020/11/17 4:31 下午
 */
@Slf4j
@RestController
@Tag(name = "管理端,客户站内信管理接口")
@RequestMapping("/manager/setting/noticeMessage")
@RequiredArgsConstructor
public class NoticeMessageManagerController {
    private final NoticeMessageService noticeMessageService;

    @Operation(summary = "消息模板分页")
    @Parameter(name = "type", description = "消息类型", required = false)
    @GetMapping
    public ResultMessage<IPage<NoticeMessageVO>> getPage(PageVO pageVO, String type) {
        return ResultUtil.data(noticeMessageService
                .getMessageTemplate(pageVO, type)
                .convert(SystemConvertMapper.INSTANCE::toNoticeMessageVO));
    }

    @Operation(summary = "根据id获取通知详情")
    @Parameter(name = "id", description = "模板id", required = true)
    @GetMapping("/{id}")
    public ResultMessage<NoticeMessageDetailDTO> get(@PathVariable String id) {
        // 根据id获取当前消息模板
        NoticeMessage noticeMessage = noticeMessageService.getById(id);
        if (noticeMessage != null) {
            NoticeMessageDetailDTO noticeMessageDetailDTO = new NoticeMessageDetailDTO();
            MessageConvertMapper.INSTANCE.copyNoticeMessage(noticeMessage, noticeMessageDetailDTO);
            // 组织消息变量
            String[] variableNames = noticeMessage.getVariable().split(",");
            // 定义返回参数中变量列表
            List<String> variableValues = new ArrayList<>();
            // 循环消息变量赋值
            if (variableNames.length > 0) {
                for (String variableName : variableNames) {
                    if (NoticeMessageParameterEnum.getValueByType(variableName) != null) {
                        variableValues.add(NoticeMessageParameterEnum.getValueByType(variableName));
                    }
                }
                noticeMessageDetailDTO.setVariables(variableValues);
            }

            return ResultUtil.data(noticeMessageDetailDTO);
        }
        throw new ServiceException(ResultCode.NOTICE_NOT_EXIST.message());
    }

    @Operation(summary = "修改站内信模板")
    @Parameter(name = "noticeContent", description = "站内信内容", required = true)
    @Parameter(name = "noticeTitle", description = "站内信模板标题", required = true)
    @Parameter(name = "id", description = "模板id", required = true)
    @PutMapping("/{id}")
    public ResultMessage<NoticeMessageVO> updateNoticeTemplate(
            @RequestParam String noticeContent, @RequestParam String noticeTitle, @PathVariable String id) {
        // 根据id获取当前消息模板
        NoticeMessage noticeMessage = noticeMessageService.getById(id);
        if (noticeMessage != null) {
            noticeMessage.setNoticeContent(noticeContent);
            noticeMessage.setNoticeTitle(noticeTitle);
            noticeMessageService.updateById(noticeMessage);
            return ResultUtil.data(SystemConvertMapper.INSTANCE.toNoticeMessageVO(noticeMessage));
        }
        throw new ServiceException(ResultCode.NOTICE_NOT_EXIST.message());
    }

    @Operation(summary = "修改站内信状态")
    @Parameter(name = "id", description = "站内信状态", required = true)
    @Parameter(name = "status", description = "站内信状态", required = true)
    @PutMapping("/{id}/{status}")
    public ResultMessage<NoticeMessageVO> status(@PathVariable String id, @PathVariable String status) {
        // 根据id获取当前消息模板
        NoticeMessage messageTemplate = noticeMessageService.getById(id);
        if (messageTemplate != null) {
            // 校验传递站内信是否符合规范
            if (isValidSwitch(status)) {
                // 赋值执行修改操作
                messageTemplate.setNoticeStatus(status);
                noticeMessageService.updateById(messageTemplate);
                return ResultUtil.data(SystemConvertMapper.INSTANCE.toNoticeMessageVO(messageTemplate));
            }
            throw new ServiceException(ResultCode.NOTICE_ERROR);
        }
        throw new ServiceException(ResultCode.NOTICE_NOT_EXIST.message());
    }

    @Operation(summary = "修改邮箱渠道状态")
    @PutMapping("/{id}/email/{status}")
    public ResultMessage<NoticeMessageVO> emailStatus(@PathVariable String id, @PathVariable String status) {
        NoticeMessage messageTemplate = noticeMessageService.getById(id);
        if (messageTemplate != null) {
            if (isValidSwitch(status)) {
                messageTemplate.setEmailStatus(status);
                noticeMessageService.updateById(messageTemplate);
                return ResultUtil.data(SystemConvertMapper.INSTANCE.toNoticeMessageVO(messageTemplate));
            }
            throw new ServiceException(ResultCode.NOTICE_ERROR);
        }
        throw new ServiceException(ResultCode.NOTICE_NOT_EXIST.message());
    }

    /** 对齐原 EnumUtils.isValidEnum：按枚举常量名精确匹配（区分大小写）。 */
    private static boolean isValidSwitch(String status) {
        if (status == null) {
            return false;
        }
        for (SwitchEnum value : SwitchEnum.values()) {
            if (value.name().equals(status)) {
                return true;
            }
        }
        return false;
    }
}
