package cn.breeze.controller.seller.message;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.OperationalJudgment;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.message.convert.MessageConvertMapper;
import cn.breeze.modules.message.entity.dos.StoreMessage;
import cn.breeze.modules.message.entity.enums.MessageStatusEnum;
import cn.breeze.modules.message.entity.vos.StoreMessageQueryVO;
import cn.breeze.modules.message.entity.vos.StoreMessageVO;
import cn.breeze.modules.message.service.StoreMessageService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺端,消息接口
 *
 * @author Bulbasaur
 * @since 2020/11/22 14:23
 */
@RestController
@Tag(name = "店铺端,消息接口")
@RequestMapping("/store/message/storeMessage")
@RequiredArgsConstructor
public class StoreMessageController {

    /**
     * 商家消息
     */
    private final StoreMessageService storeMessageService;

    @Operation(summary = "获取商家消息")
    @Parameter(name = "status", description = "状态", required = true)
    @Parameter(name = "pageVo", description = "分页参数")
    @GetMapping
    public ResultMessage<IPage<StoreMessageVO>> getPage(String status, PageVO pageVo) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        StoreMessageQueryVO storeMessageQueryVO = new StoreMessageQueryVO();
        storeMessageQueryVO.setStatus(status);
        storeMessageQueryVO.setStoreId(storeId);
        IPage<StoreMessage> page = storeMessageService.getPage(storeMessageQueryVO, pageVo);
        return ResultUtil.data(page.convert(MessageConvertMapper.INSTANCE::toStoreMessageVO));
    }

    @Operation(summary = "获取商家消息总汇")
    @Parameter(name = "pageVo", description = "分页参数")
    @GetMapping("/all")
    public ResultMessage<Map<String, Object>> getPage(PageVO pageVo) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        // 返回值定义
        Map<String, Object> map = new HashMap<>(4);
        StoreMessageQueryVO storeMessageQueryVO = new StoreMessageQueryVO();
        storeMessageQueryVO.setStoreId(storeId);
        // 未读消息
        storeMessageQueryVO.setStatus(MessageStatusEnum.UN_READY.name());
        IPage<StoreMessage> page = storeMessageService.getPage(storeMessageQueryVO, pageVo);
        map.put("UN_READY", page);
        // 已读消息
        storeMessageQueryVO.setStatus(MessageStatusEnum.ALREADY_READY.name());
        page = storeMessageService.getPage(storeMessageQueryVO, pageVo);
        map.put("ALREADY_READY", page);
        // 回收站
        storeMessageQueryVO.setStatus(MessageStatusEnum.ALREADY_REMOVE.name());
        page = storeMessageService.getPage(storeMessageQueryVO, pageVo);
        map.put("ALREADY_REMOVE", page);
        return ResultUtil.data(map);
    }

    @Operation(summary = "已读操作")
    @Parameter(name = "id", description = "店铺消息id", required = true)
    @PutMapping("/{id}/read")
    public ResultMessage<Boolean> readMessage(@PathVariable String id) {
        OperationalJudgment.judgment(storeMessageService.getById(id), o -> null, o -> o.getStoreId());
        Boolean result = storeMessageService.editStatus(MessageStatusEnum.ALREADY_READY.name(), id);
        return ResultUtil.data(result);
    }

    @Operation(summary = "回收站还原消息")
    @Parameter(name = "id", description = "店铺消息id", required = true)
    @PutMapping("/{id}/reduction")
    public ResultMessage<Boolean> reductionMessage(@PathVariable String id) {
        OperationalJudgment.judgment(storeMessageService.getById(id), o -> null, o -> o.getStoreId());
        Boolean result = storeMessageService.editStatus(MessageStatusEnum.ALREADY_READY.name(), id);
        return ResultUtil.data(result);
    }

    @Operation(summary = "删除操作")
    @Parameter(name = "id", description = "店铺消息id", required = true)
    @DeleteMapping("/{id}/delete")
    public ResultMessage<Boolean> deleteMessage(@PathVariable String id) {
        OperationalJudgment.judgment(storeMessageService.getById(id), o -> null, o -> o.getStoreId());
        Boolean result = storeMessageService.editStatus(MessageStatusEnum.ALREADY_REMOVE.name(), id);
        return ResultUtil.data(result);
    }

    @Operation(summary = "彻底删除操作")
    @Parameter(name = "id", description = "店铺消息id", required = true)
    @DeleteMapping("/{id}")
    public ResultMessage<Boolean> disabled(@PathVariable String id) {
        OperationalJudgment.judgment(storeMessageService.getById(id), o -> null, o -> o.getStoreId());
        Boolean result = storeMessageService.deleteByMessageId(id);
        return ResultUtil.data(result);
    }
}
