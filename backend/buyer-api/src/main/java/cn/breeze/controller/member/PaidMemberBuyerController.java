package cn.breeze.controller.member;

import cn.breeze.common.enums.ResultUtil;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.member.service.PaidMemberService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 买家付费会员中心、购买、续费和价格预览。
 * @author Bulbasaur
 * @since 2026-11-04
 */
@RestController
@RequestMapping("/buyer/member/paid")
@RequiredArgsConstructor
public class PaidMemberBuyerController {
    private final PaidMemberService service;

    private String memberId() {
        return Objects.requireNonNull(UserContext.getCurrentUser()).getId();
    }

    @GetMapping("/current")
    public ResultMessage<?> current() {
        return ResultUtil.data(service.current(memberId()));
    }

    @PostMapping("/orders")
    public ResultMessage<?> buy(@RequestBody Map<String, Object> body) {
        return ResultUtil.data(service.create(
                memberId(),
                (String) body.get("requestId"),
                (String) body.get("configVersion"),
                Boolean.TRUE.equals(body.get("agreed"))));
    }

    @GetMapping("/orders")
    public ResultMessage<?> orders(PageVO page) {
        return ResultUtil.data(service.page(memberId(), null, null, page));
    }

    @GetMapping("/orders/{sn}")
    public ResultMessage<?> order(@PathVariable String sn) {
        return ResultUtil.data(service.ownedOrder(memberId(), sn));
    }

    @PostMapping("/orders/{sn}/cancel")
    public ResultMessage<?> cancel(@PathVariable String sn) {
        service.cancel(memberId(), sn);
        return ResultUtil.success();
    }

    @GetMapping("/quotes")
    public ResultMessage<?> quotes(@RequestParam List<String> skuIds) {
        return ResultUtil.data(service.quotes(memberId(), skuIds));
    }
}
