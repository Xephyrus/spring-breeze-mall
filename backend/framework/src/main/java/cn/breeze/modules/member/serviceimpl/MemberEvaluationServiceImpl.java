package cn.breeze.modules.member.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.SwitchEnum;
import cn.breeze.common.event.TransactionCommitSendMQEvent;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.sensitive.SensitiveFilterScene;
import cn.breeze.common.sensitive.SensitiveWordsHelper;
import cn.breeze.common.utils.DateUtil;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.service.GoodsSkuService;
import cn.breeze.modules.member.entity.dos.Member;
import cn.breeze.modules.member.entity.dos.MemberEvaluation;
import cn.breeze.modules.member.entity.dto.EvaluationQueryParams;
import cn.breeze.modules.member.entity.dto.MemberEvaluationDTO;
import cn.breeze.modules.member.entity.enums.EvaluationGradeEnum;
import cn.breeze.modules.member.entity.vo.EvaluationNumberVO;
import cn.breeze.modules.member.entity.vo.MemberEvaluationListVO;
import cn.breeze.modules.member.entity.vo.MemberEvaluationVO;
import cn.breeze.modules.member.entity.vo.StoreRatingVO;
import cn.breeze.modules.member.repository.MemberEvaluationRepository;
import cn.breeze.modules.member.service.MemberEvaluationService;
import cn.breeze.modules.member.service.MemberService;
import cn.breeze.modules.member.support.MemberEvaluationAssembler;
import cn.breeze.modules.order.order.entity.dos.Order;
import cn.breeze.modules.order.order.entity.dos.OrderItem;
import cn.breeze.modules.order.order.entity.enums.CommentStatusEnum;
import cn.breeze.modules.order.order.mapper.OrderMapper;
import cn.breeze.modules.order.order.repository.OrderRepository;
import cn.breeze.modules.order.order.service.OrderItemService;
import cn.breeze.mybatis.util.PageUtil;
import cn.breeze.rocketmq.tags.GoodsTagsEnum;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Date;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 客户商品评价业务层实现
 * 评价所需订单通过存储层读取，不依赖包含评价相关协作的完整订单服务。
 *
 * @author Bulbasaur
 * @since 2020-02-25 14:10:16
 */
@Service
@RequiredArgsConstructor
public class MemberEvaluationServiceImpl implements MemberEvaluationService {

    private final OrderMapper orderMapper;
    /**
     * 子订单
     */
    private final OrderItemService orderItemService;
    /**
     * 客户
     */
    private final MemberService memberService;
    /**
     * 商品
     */
    private final GoodsSkuService goodsSkuService;
    /**
     * rocketMq配置
     */
    private final RocketmqCustomProperties rocketmqCustomProperties;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final MemberEvaluationRepository memberEvaluationRepository;

    @Override
    public int renameStore(String storeId, String storeName) {
        return memberEvaluationRepository.renameStore(storeId, storeName);
    }

    private final OrderRepository orderRepository;

    @Override
    public IPage<MemberEvaluation> managerQuery(EvaluationQueryParams queryParams) {
        // 获取评价分页
        return memberEvaluationRepository.pageMatching(PageUtil.initPage(queryParams), queryParams.queryWrapper());
    }

    @Override
    public IPage<MemberEvaluationListVO> queryPage(EvaluationQueryParams evaluationQueryParams) {
        return memberEvaluationRepository.pageEvaluationVO(
                PageUtil.initPage(evaluationQueryParams), evaluationQueryParams.queryWrapper());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberEvaluationDTO addMemberEvaluation(MemberEvaluationDTO memberEvaluationDTO, Boolean isSelf) {
        // 获取子订单信息
        OrderItem orderItem = orderItemService.getBySn(memberEvaluationDTO.getOrderItemSn());

        if (orderItem == null) {
            throw new ServiceException(ResultCode.ORDER_ITEM_NOT_EXIST);
        }

        // 获取订单信息
        Order order = orderRepository.findBySn(orderItem.getOrderSn()).orElse(null);

        if (order == null) {
            throw new ServiceException(ResultCode.ORDER_NOT_EXIST);
        }

        // 检测是否可以添加客户评价
        Member member;

        checkMemberEvaluation(orderItem, order);

        if (Boolean.TRUE.equals(isSelf)) {
            // 自我评价商品时，获取当前登录用户信息
            member = memberService.getUserInfo();
        } else {
            // 获取用户信息 非自己评价时，读取数据库
            member = memberService.getById(order.getMemberId());
            if (member == null) {
                throw new ServiceException(ResultCode.USER_NOT_EXIST);
            }
        }

        // 获取商品信息
        GoodsSku goodsSku = goodsSkuService.getGoodsSkuByIdFromCache(memberEvaluationDTO.getSkuId());

        if (goodsSku == null) {
            throw new ServiceException(ResultCode.GOODS_NOT_EXIST);
        }

        // 新增用户评价
        MemberEvaluation memberEvaluation =
                MemberEvaluationAssembler.create(memberEvaluationDTO, goodsSku, member, order);
        // 过滤商品咨询敏感词
        memberEvaluation.setContent(
                SensitiveWordsHelper.filter(SensitiveFilterScene.EVALUATION, memberEvaluation.getContent()));
        // 添加评价
        try {
            memberEvaluationRepository.insert(memberEvaluation);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            // 最后一道防线：breeze_member_evaluation(order_item_sn) 唯一索引（V14）。
            // 正常并发由下面的 comment_status 条件更新拦住，走到这里说明有更强的竞态（多实例、重试），
            // 统一转成「已评价」而不是把 500 抛给用户。
            throw new ServiceException(ResultCode.EVALUATION_DOUBLE_ERROR);
        }

        // 抢占「未评价 → 已评价」：用户手点和系统自动好评并发时，只有抢到的请求能留下评价，
        // 另一个在这里抛异常、事务回滚掉刚写入的评价
        if (!orderItemService.markCommentFinished(orderItem.getSn())) {
            throw new ServiceException(ResultCode.EVALUATION_DOUBLE_ERROR);
        }
        // 发送商品评价消息
        applicationEventPublisher.publishEvent(new TransactionCommitSendMQEvent(
                "同步商品评价消息",
                rocketmqCustomProperties.getGoodsTopic(),
                GoodsTagsEnum.GOODS_COMMENT_COMPLETE.name(),
                JsonUtil.toJson(memberEvaluation)));
        return memberEvaluationDTO;
    }

    @Override
    public MemberEvaluationVO queryById(String id) {
        return new MemberEvaluationVO(memberEvaluationRepository.findById(id).orElse(null));
    }

    @Override
    public boolean updateStatus(String id, String status) {
        String normalized = status.equals(SwitchEnum.OPEN.name()) ? SwitchEnum.OPEN.name() : SwitchEnum.CLOSE.name();
        return memberEvaluationRepository.updateStatus(id, normalized) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTop(String id, Boolean top) {
        // 取消置顶时，只更新当前评论。
        if (!Boolean.TRUE.equals(top)) {
            return memberEvaluationRepository.updateTop(id, false) > 0;
        }

        MemberEvaluation memberEvaluation =
                memberEvaluationRepository.findById(id).orElse(null);
        if (memberEvaluation == null) {
            return false;
        }

        // 同一商品只能保留一条置顶评论，先清空其他评论的置顶状态。
        memberEvaluationRepository.clearTopForGoods(memberEvaluation.getGoodsId(), id);

        // 最后再将当前评论设为置顶。
        return memberEvaluationRepository.updateTop(id, true) > 0;
    }

    @Override
    public boolean delete(String id) {
        return memberEvaluationRepository.softDelete(id) > 0;
    }

    @Override
    public boolean reply(String id, String reply, String replyImage) {
        return memberEvaluationRepository.reply(id, reply, replyImage) > 0;
    }

    @Override
    public EvaluationNumberVO getEvaluationNumber(String goodsId) {
        EvaluationNumberVO evaluationNumberVO = new EvaluationNumberVO();
        List<Map<String, Object>> list = memberEvaluationRepository.countByGrade(goodsId);

        Integer good = 0;
        Integer moderate = 0;
        Integer worse = 0;
        for (Map<String, Object> map : list) {
            if (map.get("grade").equals(EvaluationGradeEnum.GOOD.name())) {
                good = Integer.valueOf(map.get("num").toString());
            } else if (map.get("grade").equals(EvaluationGradeEnum.MODERATE.name())) {
                moderate = Integer.valueOf(map.get("num").toString());
            } else if (map.get("grade").equals(EvaluationGradeEnum.WORSE.name())) {
                worse = Integer.valueOf(map.get("num").toString());
            }
        }
        evaluationNumberVO.setAll(good + moderate + worse);
        evaluationNumberVO.setGood(good);
        evaluationNumberVO.setModerate(moderate);
        evaluationNumberVO.setWorse(worse);
        evaluationNumberVO.setHaveImage(memberEvaluationRepository.countWithImageByGoods(goodsId));

        return evaluationNumberVO;
    }

    @Override
    public long todayMemberEvaluation() {
        return memberEvaluationRepository.countSince(DateUtil.beginOfDay(new Date()));
    }

    @Override
    public long getWaitReplyNum() {
        String storeScope =
                Strings.equals(UserContext.getCurrentUser().getRole().name(), UserEnums.STORE.name())
                        ? UserContext.getCurrentUser().getStoreId()
                        : null;
        return memberEvaluationRepository.countWaitReply(storeScope);
    }

    /**
     * 统计商品评价数量
     *
     * @param evaluationQueryParams 查询条件
     * @return 商品评价数量
     */
    @Override
    public long getEvaluationCount(EvaluationQueryParams evaluationQueryParams) {
        return memberEvaluationRepository.countMatching(evaluationQueryParams.queryWrapper());
    }

    @Override
    public List<Map<String, Object>> memberEvaluationNum(Date startDate, Date endDate) {
        return memberEvaluationRepository.countByGradeBetween(startDate, endDate);
    }

    @Override
    public StoreRatingVO getStoreRatingVO(String storeId, String status) {
        return memberEvaluationRepository.getStoreRating(storeId, SwitchEnum.OPEN.name());
    }

    /**
     * 检测客户评价
     *
     * @param orderItem 子订单
     * @param order     订单
     */
    public void checkMemberEvaluation(OrderItem orderItem, Order order) {

        // 根据子订单编号判断是否评价过
        if (orderItem.getCommentStatus().equals(CommentStatusEnum.FINISHED.name())) {
            throw new ServiceException(ResultCode.EVALUATION_DOUBLE_ERROR);
        }

        // 判断是否是当前客户的订单
        if (UserContext.getCurrentUser() != null
                && !order.getMemberId().equals(UserContext.getCurrentUser().getId())) {
            throw new ServiceException(ResultCode.ORDER_NOT_USER);
        }
    }
}
