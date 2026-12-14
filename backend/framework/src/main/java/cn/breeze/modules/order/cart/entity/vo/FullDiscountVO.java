package cn.breeze.modules.order.cart.entity.vo;

import cn.breeze.common.utils.CollUtils;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.order.convert.OrderConvertMapper;
import cn.breeze.modules.promotion.entity.dos.FullDiscount;
import cn.breeze.modules.promotion.entity.dos.PromotionGoods;
import cn.breeze.modules.promotion.entity.dto.FullDiscountGiftItem;
import cn.breeze.modules.promotion.entity.dto.FullDiscountRuleDTO;
import cn.breeze.modules.promotion.entity.enums.FullDiscountTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 满额活动（满减 / 满折 / 满赠）展示与交互 VO
 *
 * @author Chopper
 * @since 2020-04-01 10:42 上午
 */
@EqualsAndHashCode(callSuper = false)
@Data
@NoArgsConstructor
@Slf4j
public class FullDiscountVO implements java.io.Serializable {
    @Schema(description = "ID")
    private String id;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "活动名称")
    private String promotionName;

    @Schema(description = "活动开始时间")
    private Date startTime;

    @Schema(description = "活动结束时间")
    private Date endTime;

    @Schema(description = "店铺ID")
    private String storeId;

    @Schema(description = "店铺名称")
    private String storeName;

    @Schema(description = "范围类型")
    private String scopeType;

    @Schema(description = "范围ID")
    private String scopeId;

    @Schema(description = "活动子类型")
    private String activityType;

    @Schema(description = "阶梯规则JSON")
    private String rulesJson;

    @Schema(description = "满减门槛")
    @PositiveOrZero(message = "满减门槛不能小于0")
    private Double fullMoney;

    @Schema(description = "满减标志")
    private Boolean fullMinusFlag;

    @Schema(description = "满减金额")
    private Double fullMinus;

    @Schema(description = "满折标志")
    private Boolean fullRateFlag;

    @Schema(description = "折扣")
    private Double fullRate;

    @Schema(description = "赠积分标志")
    private Boolean pointFlag;

    @Schema(description = "赠送积分")
    private Integer point;

    @Schema(description = "免运费标志")
    private Boolean freeFreightFlag;

    @Schema(description = "赠品标志")
    private Boolean giftFlag;

    @Schema(description = "赠品ID")
    private String giftId;

    @Schema(description = "赠券标志")
    private Boolean couponFlag;

    @Schema(description = "赠券ID")
    private String couponId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "描述")
    private String description;

    private static final long serialVersionUID = -2330552735874105354L;

    @Schema(description = "促销关联的商品列表")
    private List<PromotionGoods> promotionGoodsList;

    @Schema(description = "阶梯规则列表（1~3级）")
    private List<FullDiscountRuleDTO> ruleList;

    @Schema(description = "赠品skuId")
    private String giftSkuId;

    @Schema(description = "赠品名称")
    private String giftSkuName;

    @Schema(description = "赠品路径")
    private String giftSkuThumbnail;

    /**
     * 促销状态（由起止时间推导，与 BasePromotions 保持一致）。
     *
     * @return 状态名
     */
    public String getPromotionStatus() {
        if (endTime == null) {
            return startTime != null
                    ? cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum.START.name()
                    : cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum.CLOSE.name();
        }
        java.util.Date now = new java.util.Date();
        if (now.before(startTime)) {
            return cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum.NEW.name();
        } else if (endTime.before(now)) {
            return cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum.END.name();
        } else if (now.before(endTime)) {
            return cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum.START.name();
        }
        return cn.breeze.modules.promotion.entity.enums.PromotionsStatusEnum.CLOSE.name();
    }

    public FullDiscountVO(FullDiscount fullDiscount) {
        if (fullDiscount != null) {
            OrderConvertMapper.INSTANCE.copyFullDiscount(fullDiscount, this);
            this.initFromEntity();
        }
    }

    /**
     * 从实体属性初始化活动子类型及阶梯规则列表（兼容历史单门槛数据与新 JSON 阶梯数据）
     */
    public void initFromEntity() {
        if (Strings.isBlank(this.getActivityType())) {
            this.setActivityType(resolveCompatibleActivityType());
        }
        if (CollUtils.isEmpty(this.ruleList) && Strings.isNotBlank(this.getRulesJson())) {
            try {
                this.ruleList = JsonUtil.parseArray(this.getRulesJson(), FullDiscountRuleDTO.class);
            } catch (Exception e) {
                // 满减阶梯规则是**算钱依据**：解析失败不能静默当成「没有规则」。
                // 这里仍回退到旧字段（兼容历史单门槛数据），但必须留下可排查的记录；
                // 若旧字段也为空，该活动实际不会生效——日志里能直接看到是哪一条活动。
                log.error("满减阶梯规则解析失败，activityId={}，将回退旧字段（fullMoney/fullMinus/fullRate）", getId(), e);
                this.ruleList = new ArrayList<>();
            }
        }
        if (CollUtils.isEmpty(this.ruleList) && this.getFullMoney() != null) {
            FullDiscountRuleDTO legacyRule = new FullDiscountRuleDTO();
            legacyRule.setFullMoney(this.getFullMoney());
            legacyRule.setFullMinus(this.getFullMinus());
            legacyRule.setFullRate(this.getFullRate());
            if (Boolean.TRUE.equals(this.getGiftFlag()) && Strings.isNotBlank(this.getGiftId())) {
                List<FullDiscountGiftItem> items = new ArrayList<>();
                for (String id : this.getGiftId().split(",")) {
                    if (Strings.isNotBlank(id)) {
                        items.add(FullDiscountGiftItem.builder()
                                .skuId(id.trim())
                                .goodsName(this.giftSkuName)
                                .thumbnail(this.giftSkuThumbnail)
                                .num(1)
                                .build());
                    }
                }
                legacyRule.setGiftItems(items);
            }
            this.ruleList = new ArrayList<>(Collections.singletonList(legacyRule));
        }
        if (CollUtils.isNotEmpty(this.ruleList)) {
            this.ruleList.sort(Comparator.comparing(r -> r.getFullMoney() == null ? 0D : r.getFullMoney()));
        }
    }

    /**
     * 根据旧版标志位推断活动子类型编码
     *
     * @return 活动子类型编码（FULL_MINUS / FULL_RATE / FULL_GIFT）
     */
    public String resolveCompatibleActivityType() {
        if (FullDiscountTypeEnum.isValid(this.getActivityType())) {
            return this.getActivityType();
        }
        if (Boolean.TRUE.equals(this.getFullRateFlag())) {
            return FullDiscountTypeEnum.FULL_RATE.name();
        }
        if (!Boolean.TRUE.equals(this.getFullMinusFlag()) && Boolean.TRUE.equals(this.getGiftFlag())) {
            return FullDiscountTypeEnum.FULL_GIFT.name();
        }
        return FullDiscountTypeEnum.FULL_MINUS.name();
    }

    /**
     * 获取当前活动有效的阶梯规则列表（按门槛金额升序排列）
     *
     * @return 阶梯规则列表
     */
    public List<FullDiscountRuleDTO> resolveRuleList() {
        if (CollUtils.isEmpty(this.ruleList)) {
            this.initFromEntity();
        }
        return this.ruleList == null ? Collections.emptyList() : this.ruleList;
    }

    /**
     * 格式化单级阶梯的优惠描述文本
     *
     * @param rule 单级阶梯规则
     * @return 阶梯优惠描述，如 "满100元减10元"、"满200元打8.5折"、"满100元赠[商品A x2]"
     */
    public String formatTierNotice(FullDiscountRuleDTO rule) {
        if (rule == null || rule.getFullMoney() == null) {
            return "";
        }
        String type = resolveCompatibleActivityType();
        StringBuilder sb = new StringBuilder();
        sb.append("满").append(stripTrailingZeros(rule.getFullMoney())).append("元");
        if (FullDiscountTypeEnum.FULL_RATE.name().equals(type) && rule.getFullRate() != null) {
            sb.append("打").append(stripTrailingZeros(rule.getFullRate())).append("折");
        } else if (FullDiscountTypeEnum.FULL_GIFT.name().equals(type)) {
            if (CollUtils.isNotEmpty(rule.getGiftItems())) {
                String giftText = rule.getGiftItems().stream()
                        .filter(Objects::nonNull)
                        .map(item -> {
                            String name = Strings.isNotBlank(item.getGoodsName())
                                    ? item.getGoodsName()
                                    : (Strings.isNotBlank(this.giftSkuName) ? this.giftSkuName : "赠品");
                            int count = item.validNum();
                            return count > 1 ? name + "×" + count : name;
                        })
                        .collect(Collectors.joining("、"));
                sb.append("赠[").append(giftText).append("]");
            } else if (Strings.isNotBlank(this.giftSkuName)) {
                sb.append("赠[").append(this.giftSkuName).append("]");
            } else {
                sb.append("享满赠好礼");
            }
        } else if (rule.getFullMinus() != null) {
            sb.append("减").append(stripTrailingZeros(rule.getFullMinus())).append("元");
        }
        return sb.toString();
    }

    /**
     * 生成完整活动的优惠描述文案（多阶梯时以分号连接）
     *
     * @return 优惠提示文本
     */
    public String notice() {
        List<FullDiscountRuleDTO> rules = resolveRuleList();
        if (CollUtils.isNotEmpty(rules)) {
            String tierText = rules.stream()
                    .map(this::formatTierNotice)
                    .filter(Strings::isNotBlank)
                    .collect(Collectors.joining("；"));
            StringBuilder extra = new StringBuilder();
            if (Boolean.TRUE.equals(this.getFreeFreightFlag())) {
                extra.append(" 免运费");
            }
            if (Boolean.TRUE.equals(this.getPointFlag()) && this.getPoint() != null && this.getPoint() > 0) {
                extra.append(" 赠").append(this.getPoint()).append("积分");
            }
            if (Boolean.TRUE.equals(this.getCouponFlag())) {
                extra.append(" 赠优惠券");
            }
            return " " + tierText + extra;
        }
        StringBuilder stringBuffer = new StringBuilder();
        if (Boolean.TRUE.equals(this.getFullMinusFlag())) {
            stringBuffer.append(" 减").append(this.getFullMinus()).append("元 ");
        }
        if (Boolean.TRUE.equals(this.getFullRateFlag())) {
            stringBuffer.append(" 打").append(this.getFullRate()).append("折 ");
        }
        if (Boolean.TRUE.equals(this.getFreeFreightFlag())) {
            stringBuffer.append(" 免运费 ");
        }
        if (Boolean.TRUE.equals(this.getPointFlag())) {
            stringBuffer.append(" 赠").append(this.getPoint()).append("积分 ");
        }
        if (Boolean.TRUE.equals(this.getCouponFlag())) {
            stringBuffer.append(" 赠").append("优惠券 ");
        }
        if (Boolean.TRUE.equals(this.getGiftFlag() && Strings.isNotEmpty(giftSkuName))) {
            stringBuffer.append(" 赠品[").append(giftSkuName).append("]");
        }
        return stringBuffer.toString();
    }

    /**
     * 去除浮点数末尾无意义的 .0
     *
     * @param val 浮点数值
     * @return 格式化后的数值字符串
     */
    private static String stripTrailingZeros(Double val) {
        if (val == null) {
            return "0";
        }
        if (val == val.longValue()) {
            return String.valueOf(val.longValue());
        }
        return String.valueOf(val);
    }
}
