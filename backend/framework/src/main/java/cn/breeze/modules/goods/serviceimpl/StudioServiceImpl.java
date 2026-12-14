package cn.breeze.modules.goods.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.RocketmqCustomProperties;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.utils.DateUtil;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Numbers;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.goods.convert.GoodsConvertMapper;
import cn.breeze.modules.goods.entity.dos.Goods;
import cn.breeze.modules.goods.entity.dos.Studio;
import cn.breeze.modules.goods.entity.dos.StudioCommodity;
import cn.breeze.modules.goods.entity.enums.StudioStatusEnum;
import cn.breeze.modules.goods.entity.vos.StudioVO;
import cn.breeze.modules.goods.repository.GoodsRepository;
import cn.breeze.modules.goods.repository.StudioCommodityRepository;
import cn.breeze.modules.goods.repository.StudioRepository;
import cn.breeze.modules.goods.service.CommodityService;
import cn.breeze.modules.goods.service.GoodsService;
import cn.breeze.modules.goods.service.StudioCommodityService;
import cn.breeze.modules.goods.service.StudioService;
import cn.breeze.modules.goods.util.WechatLivePlayerUtil;
import cn.breeze.mybatis.util.PageUtil;
import cn.breeze.trigger.enums.DelayTypeEnums;
import cn.breeze.trigger.interfaces.TimeTrigger;
import cn.breeze.trigger.message.BroadcastMessage;
import cn.breeze.trigger.model.TimeExecuteConstant;
import cn.breeze.trigger.model.TimeTriggerMsg;
import cn.breeze.trigger.util.DelayQueueTools;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 小程序直播间业务层实现
 *
 * @author Bulbasaur
 * @since 2021/5/17 10:04 上午
 */
@Service
@RequiredArgsConstructor
public class StudioServiceImpl implements StudioService {

    private final WechatLivePlayerUtil wechatLivePlayerUtil;
    private final StudioCommodityService studioCommodityService;
    private final CommodityService commodityService;
    private final TimeTrigger timeTrigger;
    private final RocketmqCustomProperties rocketmqCustomProperties;
    private final GoodsService goodsService;

    private final StudioRepository studioRepository;

    private final StudioCommodityRepository studioCommodityRepository;

    @Override
    public Studio getById(String id) {
        return studioRepository.findById(id).orElse(null);
    }

    private final GoodsRepository goodsRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean create(Studio studio) {
        studio.setStoreId(Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId());
        // 创建小程序直播
        Map<String, String> roomMap = wechatLivePlayerUtil.create(studio);
        studio.setRoomId(Numbers.toInt(roomMap.get("roomId")));
        studio.setQrCodeUrl(roomMap.get("qrcodeUrl"));
        studio.setStatus(StudioStatusEnum.NEW.name());
        // 直播间添加成功发送直播间开启、关闭延时任务
        if (studioRepository.insert(studio)) {
            // 直播开启延时任务
            BroadcastMessage broadcastMessage = new BroadcastMessage(studio.getId(), StudioStatusEnum.START.name());
            TimeTriggerMsg timeTriggerMsg = new TimeTriggerMsg(
                    TimeExecuteConstant.BROADCAST_EXECUTOR,
                    Long.parseLong(studio.getStartTime()) * 1000L,
                    broadcastMessage,
                    DelayQueueTools.wrapperUniqueKey(DelayTypeEnums.BROADCAST, studio.getId()),
                    rocketmqCustomProperties.getPromotionTopic());

            // 发送促销活动开始的延时任务
            this.timeTrigger.addDelay(timeTriggerMsg);

            // 直播结束延时任务
            broadcastMessage = new BroadcastMessage(studio.getId(), StudioStatusEnum.END.name());
            timeTriggerMsg = new TimeTriggerMsg(
                    TimeExecuteConstant.BROADCAST_EXECUTOR,
                    Long.parseLong(studio.getEndTime()) * 1000L,
                    broadcastMessage,
                    DelayQueueTools.wrapperUniqueKey(DelayTypeEnums.BROADCAST, studio.getId()),
                    rocketmqCustomProperties.getPromotionTopic());
            // 发送促销活动开始的延时任务
            this.timeTrigger.addDelay(timeTriggerMsg);
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean edit(Studio studio) {
        Studio oldStudio = studioRepository.findById(studio.getId()).orElse(null);
        wechatLivePlayerUtil.editRoom(studio);
        if (studioRepository.updateById(studio)) {
            // 发送更新延时任务
            // 直播间开始
            BroadcastMessage broadcastMessage = new BroadcastMessage(studio.getId(), StudioStatusEnum.START.name());
            this.timeTrigger.edit(
                    TimeExecuteConstant.BROADCAST_EXECUTOR,
                    broadcastMessage,
                    Long.parseLong(oldStudio.getStartTime()) * 1000L,
                    Long.parseLong(studio.getStartTime()) * 1000L,
                    DelayQueueTools.wrapperUniqueKey(DelayTypeEnums.BROADCAST, studio.getId()),
                    DateUtil.getDelayTime(Long.parseLong(studio.getStartTime())),
                    rocketmqCustomProperties.getPromotionTopic());

            // 直播间结束
            broadcastMessage = new BroadcastMessage(studio.getId(), StudioStatusEnum.END.name());
            this.timeTrigger.edit(
                    TimeExecuteConstant.BROADCAST_EXECUTOR,
                    broadcastMessage,
                    Long.parseLong(oldStudio.getEndTime()) * 1000L,
                    Long.parseLong(studio.getEndTime()) * 1000L,
                    DelayQueueTools.wrapperUniqueKey(DelayTypeEnums.BROADCAST, studio.getId()),
                    DateUtil.getDelayTime(Long.parseLong(studio.getEndTime())),
                    rocketmqCustomProperties.getPromotionTopic());
        }
        return true;
    }

    @Override
    public StudioVO getStudioVO(String id) {
        StudioVO studioVO = new StudioVO();
        Studio studio = studioRepository.findById(id).orElse(null);
        // 获取直播间信息
        GoodsConvertMapper.INSTANCE.copyStudio(studio, studioVO);
        // 获取直播间商品信息
        studioVO.setCommodityList(commodityService.getCommodityByRoomId(studioVO.getRoomId()));
        return studioVO;
    }

    @Override
    public String getLiveInfo(Integer roomId) {
        Studio studio = this.getByRoomId(roomId);
        // 获取直播间并判断回放内容是否为空，如果为空则获取直播间回放并保存
        if (studio.getMediaUrl() != null) {
            return studio.getMediaUrl();
        } else {
            String mediaUrl = wechatLivePlayerUtil.getLiveInfo(roomId);
            studio.setMediaUrl(mediaUrl);
            studioRepository.insert(studio);
            return mediaUrl;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean push(Integer roomId, Integer liveGoodsId, String storeId, String goodsId) {

        // 判断直播间是否已添加商品
        if (studioCommodityRepository.existsByRoomAndGoods(roomId, liveGoodsId)) {
            throw new ServiceException(ResultCode.STODIO_GOODS_EXIST_ERROR);
        }

        Goods goods = goodsRepository.findByIdAndStore(goodsId, storeId).orElse(null);
        if (goods == null) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }

        // 调用微信接口添加直播间商品并进行记录
        if (Boolean.TRUE.equals(wechatLivePlayerUtil.pushGoods(roomId, liveGoodsId))) {
            studioCommodityService.save(new StudioCommodity(roomId, liveGoodsId));
            // 添加直播间商品数量
            Studio studio = this.getByRoomId(roomId);
            studio.setRoomGoodsNum(studio.getRoomGoodsNum() != null ? studio.getRoomGoodsNum() + 1 : 1);
            // 设置直播间默认的商品（前台展示）只展示两个
            if (studio.getRoomGoodsNum() < 3) {
                studio.setRoomGoodsList(JsonUtil.toJson(commodityService.getSimpleCommodityByRoomId(roomId)));
            }
            return studioRepository.updateById(studio);
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean goodsDeleteInRoom(Integer roomId, Integer goodsId, String storeId) {
        // 注意：这里的 goodsId 是「微信直播间商品 ID」（Integer），历史实现直接拿它去比 breeze_goods.id
        // （varchar），依赖 MySQL 的隐式转换。这里用 String.valueOf 显式保留同样的比较语义，
        // 不改行为；但这两个 ID 是否本就该相等，值得单独确认（见 docs 记录）。
        Goods goods = goodsRepository
                .findByIdAndStore(String.valueOf(goodsId), storeId)
                .orElse(null);
        if (goods == null) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        // 调用微信接口删除直播间商品并进行记录
        if (Boolean.TRUE.equals(wechatLivePlayerUtil.goodsDeleteInRoom(roomId, goodsId))) {
            studioCommodityRepository.deleteByRoomAndGoods(roomId, goodsId);
            // 减少直播间商品数量
            Studio studio = this.getByRoomId(roomId);
            studio.setRoomGoodsNum(studio.getRoomGoodsNum() - 1);
            // 设置直播间默认的商品（前台展示）只展示两个
            if (studio.getRoomGoodsNum() < 3) {
                studio.setRoomGoodsList(JsonUtil.toJson(commodityService.getSimpleCommodityByRoomId(roomId)));
            }
            return studioRepository.updateById(studio);
        }
        return false;
    }

    @Override
    public IPage<StudioVO> studioList(PageVO pageVO, Integer recommend, String status) {
        String storeScope = UserContext.getCurrentUser() != null
                        && UserEnums.STORE.equals(UserContext.getCurrentUser().getRole())
                ? UserContext.getCurrentUser().getStoreId()
                : null;
        IPage<Studio> studioPage =
                studioRepository.pageStudios(PageUtil.initPage(pageVO), recommend, status, storeScope);
        List<Studio> records = studioPage.getRecords();
        List<StudioVO> studioVOS = new ArrayList<>();
        for (Studio record : records) {
            StudioVO studioVO = new StudioVO();
            // 获取直播间信息
            GoodsConvertMapper.INSTANCE.copyStudio(record, studioVO);
            // 获取直播间商品信息
            studioVO.setCommodityList(commodityService.getCommodityByRoomId(studioVO.getRoomId()));
            studioVOS.add(studioVO);
        }
        return PageUtil.convertPage(studioPage, studioVOS);
    }

    @Override
    public void updateStudioStatus(BroadcastMessage broadcastMessage) {
        studioRepository.updateStatus(broadcastMessage.getStudioId(), broadcastMessage.getStatus());
    }

    @Override
    public boolean updateRecommend(String id, boolean recommend) {
        return studioRepository.updateRecommend(id, recommend) > 0;
    }

    /**
     * 根据直播间ID获取直播间
     *
     * @param roomId 直播间ID
     * @return 直播间
     */
    private Studio getByRoomId(Integer roomId) {
        return studioRepository.findByRoomId(roomId).orElse(null);
    }
}
