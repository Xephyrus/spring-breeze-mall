package cn.breeze.modules.wechat.serviceimpl;

import cn.breeze.common.enums.ClientTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.HttpClientUtils;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.message.entity.enums.NoticeMessageNodeEnum;
import cn.breeze.modules.order.order.entity.enums.OrderStatusEnum;
import cn.breeze.modules.wechat.entity.dos.WechatMessage;
import cn.breeze.modules.wechat.entity.enums.WechatMessageItemEnums;
import cn.breeze.modules.wechat.service.WechatMessageService;
import cn.breeze.modules.wechat.util.WechatAccessTokenUtil;
import cn.breeze.modules.wechat.util.WechatMessageUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

/**
 * 微信模版消息（公众号） 业务实现
 *
 * @author Chopper
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class WechatMessageServiceImpl implements WechatMessageService {

    private final WechatAccessTokenUtil wechatAccessTokenUtil;

    private final cn.breeze.modules.wechat.repository.WechatMessageRepository wechatMessageRepository;

    /**
     * 设置行业
     */
    private final String setIndustry = "https://api.weixin.qq.com/cgi-bin/template/api_set_industry?access_token=";
    /**
     * get 获取所有的模版
     */
    private final String allMsgTpl =
            "https://api.weixin.qq.com/cgi-bin/template/get_all_private_template?access_token=";
    /**
     * post 删除模版 添加模版 获取模版id
     */
    private final String delMsgTpl = "https://api.weixin.qq.com/cgi-bin/template/del_private_template?access_token=";
    /**
     * post 添加模版
     */
    private final String addTpl = "https://api.weixin.qq.com/cgi-bin/template/api_add_template?access_token=";

    @Override
    public boolean save(WechatMessage message) {
        return wechatMessageRepository.insert(message);
    }

    @Override
    public boolean updateById(WechatMessage message) {
        return wechatMessageRepository.updateById(message);
    }

    @Override
    public WechatMessage getById(String id) {
        return wechatMessageRepository.findById(id).orElse(null);
    }

    @Override
    public boolean removeByIds(java.util.List<String> ids) {
        return wechatMessageRepository.deleteByIds(ids) > 0;
    }

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<WechatMessage> page(
            WechatMessage entity, cn.breeze.common.vo.SearchVO searchVO, cn.breeze.common.vo.PageVO pageVO) {
        return wechatMessageRepository.pageMatching(cn.breeze.mybatis.util.PageUtil.initPage(pageVO), entity);
    }

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<WechatMessage> page(
            com.baomidou.mybatisplus.core.metadata.IPage<WechatMessage> page) {
        return wechatMessageRepository.page(page);
    }

    @Override
    public void init() {
        try {
            wechatMessageRepository.deleteAll();

            // 获取token
            String accessToken = wechatAccessTokenUtil.cgiAccessToken(ClientTypeEnum.H5);

            // 设置行业
            Map<String, Object> setIndustryParams = new HashMap<>(16);
            // 互联网/电子商务
            setIndustryParams.put("industry_id1", 1);
            // 通信与运营商
            setIndustryParams.put("industry_id2", 5);
            String context = HttpClientUtils.doPostWithJson(setIndustry + accessToken, setIndustryParams);

            log.info("设置模版请求{},设置行业响应：{}", setIndustryParams, context);
            // 获取已有模版，删除
            context = HttpClientUtils.doGet(allMsgTpl + accessToken);
            JsonNode jsonObject = JsonUtil.parseTree(context);

            log.info("获取全部模版：{}", context);
            WechatMessageUtil.wechatHandler(jsonObject);
            List<String> oldList = new ArrayList<>();
            if (jsonObject.has("template_list")) {
                for (JsonNode item : jsonObject.path("template_list")) {
                    oldList.add(item.path("template_id").asString());
                }
            }
            /*            if (oldList.size() != 0) {
                oldList.forEach(templateId -> {
                    Map<String, Object> params = new HashMap<>(1);
                    params.put("template_id", templateId);
                    String message = WechatMessageUtil.wechatHandler(
                            HttpClientUtils.doPostWithJson(delMsgTpl + accessToken, params));
                    log.info("删除模版请求:{},删除模版响应：{}", params, message);
                });
            }*/

            // 加入数据
            List<WechatMessageData> tmpList = initData();
            tmpList.forEach(tplData -> {
                WechatMessage wechatMessage = new WechatMessage();
                Map<String, Object> params = new HashMap<>(1);
                params.put("template_id_short", tplData.getMsgId());
                String message = HttpClientUtils.doPostWithJson(addTpl + accessToken, params);
                log.info("添加模版请求:{},添加模版响应：{}", params, message);
                JsonNode tplContent = JsonUtil.parseTree(message);
                WechatMessageUtil.wechatHandler(tplContent);

                // 如果包含模版id则进行操作，否则抛出异常
                if (tplContent.has("template_id")) {
                    wechatMessage.setCode(tplContent.path("template_id").asString());
                } else {
                    throw new ServiceException(ResultCode.WECHAT_MP_MESSAGE_TMPL_ERROR);
                }

                wechatMessage.setName(tplData.getName());
                wechatMessage.setFirst(tplData.getFirst());
                wechatMessage.setRemark(tplData.getRemark());
                wechatMessage.setKeywords(tplData.getKeyWord());
                wechatMessage.setEnable(true);
                wechatMessage.setOrderStatus(tplData.getOrderStatus().name());
                wechatMessage.setSceneCode(tplData.getSceneCode());
                wechatMessageRepository.insert(wechatMessage);
            });
        } catch (Exception e) {
            log.error("初始化微信消息异常", e);
        }
    }

    // ORDER_PAY_SUCCESS 已标记废弃，但对应的微信模板消息仍在用，待模板迁移后一并移除
    @SuppressWarnings("deprecation")
    /**
     * 初始化数据
     *
     * @return
     */
    List<WechatMessageData> initData() {
        List<WechatMessageData> msg = new ArrayList<>();
        // 新订单消息提示
        msg.add(new WechatMessageData(
                "订单支付成功通知",
                "订单支付成功通知",
                "如有问题，请联系在线客服",
                "OPENTM207498902",
                WechatMessageItemEnums.MEMBER_NAME.name() + "," + WechatMessageItemEnums.ORDER_SN.name() + ","
                        + WechatMessageItemEnums.PRICE.name() + "," + WechatMessageItemEnums.GOODS_INFO.name(),
                OrderStatusEnum.UNDELIVERED,
                NoticeMessageNodeEnum.ORDER_PAY_SUCCESS.name()));
        // 已发货
        msg.add(new WechatMessageData(
                "订单发货",
                "您的订单已发货",
                "如有问题，请联系在线客服",
                "OPENTM200565259",
                WechatMessageItemEnums.ORDER_SN.name() + "," + WechatMessageItemEnums.LOGISTICS_NAME.name() + ","
                        + WechatMessageItemEnums.LOGISTICS_NO.name(),
                OrderStatusEnum.DELIVERED,
                NoticeMessageNodeEnum.ORDER_DELIVER.name()));

        // 已完成
        msg.add(new WechatMessageData(
                "订单完成",
                "您的订单已完成，是否有什么想对掌柜说的话呢",
                "诚邀您来评价，评价还赠送积分哦",
                "OPENTM416131050",
                WechatMessageItemEnums.MEMBER_NAME.name() + "," + WechatMessageItemEnums.ORDER_SN.name() + ","
                        + WechatMessageItemEnums.PRICE.name() + "," + WechatMessageItemEnums.GOODS_INFO.name(),
                OrderStatusEnum.COMPLETED,
                NoticeMessageNodeEnum.ORDER_COMPLETE.name()));

        return msg;
    }
}

@Data
@AllArgsConstructor
@NoArgsConstructor
class WechatMessageData {

    /**
     * 名称
     */
    String name;
    /**
     * 首部信息
     */
    String first;
    /**
     * 备注信息
     */
    String remark;
    /**
     * 微信消息id
     */
    String msgId;

    /**
     * 消息内容
     */
    String keyWord;

    /**
     * 处于什么状态发送
     */
    OrderStatusEnum orderStatus;

    /**
     * 与站内信场景一致，对应 {@link cn.breeze.modules.message.entity.enums.NoticeMessageNodeEnum#name()}
     */
    String sceneCode;
}
