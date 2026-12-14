package cn.breeze.controller.manager.promotion;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.promotion.convert.PromotionConvertMapper;
import cn.breeze.modules.promotion.entity.dos.Seckill;
import cn.breeze.modules.promotion.entity.dos.SeckillApply;
import cn.breeze.modules.promotion.entity.dto.search.SeckillSearchParams;
import cn.breeze.modules.promotion.entity.vos.SeckillApplyVO;
import cn.breeze.modules.promotion.entity.vos.SeckillVO;
import cn.breeze.modules.promotion.service.SeckillApplyService;
import cn.breeze.modules.promotion.service.SeckillService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端,秒杀活动接口
 *
 * @author paulG
 * @since 2020/8/20
 **/
@RestController
@Tag(name = "管理端,秒杀活动接口")
@RequestMapping("/manager/promotion/seckill")
@RequiredArgsConstructor
public class SeckillManagerController {
    private final SeckillService seckillService;
    private final SeckillApplyService seckillApplyService;

    @Operation(summary = "初始化秒杀活动(初始化方法，默认初始化30天内的活动）")
    @GetMapping("/init")
    public void addSeckill() {
        seckillService.init();
    }

    @Operation(summary = "修改秒杀活动")
    @PutMapping(consumes = "application/json", produces = "application/json")
    public ResultMessage<SeckillVO> updateSeckill(@RequestBody SeckillVO seckillVO) {
        seckillService.updatePromotions(PromotionConvertMapper.INSTANCE.toSeckill(seckillVO));
        return ResultUtil.data(seckillVO);
    }

    @Operation(summary = "通过id获取秒杀活动")
    @Parameter(name = "id", description = "秒杀活动ID", required = true)
    @GetMapping("/{id}")
    public ResultMessage<SeckillVO> get(@PathVariable String id) {
        Seckill seckill = seckillService.getById(id);
        return ResultUtil.data(PromotionConvertMapper.INSTANCE.toSeckillVO(seckill));
    }

    @Operation(summary = "分页查询秒杀活动列表")
    @GetMapping
    public ResultMessage<IPage<SeckillVO>> getAll(SeckillSearchParams param, PageVO pageVo) {
        return ResultUtil.data(
                seckillService.pageFindAll(param, pageVo).convert(PromotionConvertMapper.INSTANCE::toSeckillVO));
    }

    @Operation(summary = "删除一个秒杀活动")
    @Parameter(name = "id", description = "秒杀活动ID", required = true)
    @DeleteMapping("/{id}")
    public ResultMessage<Object> deleteSeckill(@PathVariable String id) {
        seckillService.removePromotions(Collections.singletonList(id));
        return ResultUtil.success();
    }

    @Operation(summary = "操作秒杀活动状态")
    @Parameter(name = "id", description = "秒杀活动ID", required = true)
    @Parameter(name = "startTime", description = "秒杀开始时间", required = true)
    @Parameter(name = "endTime", description = "秒杀结束时间", required = true)
    @PutMapping("/status/{id}")
    public ResultMessage<Object> updateSeckillStatus(@PathVariable String id, Long startTime, Long endTime) {
        seckillService.updateStatus(Collections.singletonList(id), startTime, endTime);
        return ResultUtil.success();
    }

    @Operation(summary = "获取秒杀活动申请列表")
    @GetMapping("/apply")
    public ResultMessage<IPage<SeckillApplyVO>> getSeckillApply(SeckillSearchParams param, PageVO pageVo) {
        IPage<SeckillApply> seckillApply = seckillApplyService.getSeckillApplyPage(param, pageVo);
        return ResultUtil.data(seckillApply.convert(PromotionConvertMapper.INSTANCE::toSeckillApplyVO));
    }

    @Operation(summary = "删除秒杀活动申请")
    @Parameter(name = "seckillId", description = "秒杀活动ID", required = true)
    @Parameter(name = "id", description = "秒杀活动申请ID", required = true)
    @DeleteMapping("/apply/{seckillId}/{id}")
    public ResultMessage<String> deleteSeckillApply(@PathVariable String seckillId, @PathVariable String id) {
        seckillApplyService.removeSeckillApply(seckillId, id);
        return ResultUtil.success();
    }
}
