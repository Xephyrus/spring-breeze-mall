package cn.lili.modules.live.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.lili.cache.Cache;
import cn.lili.common.enums.ResultCode;
import cn.lili.common.exception.ServiceException;
import cn.lili.modules.live.entity.dos.LiveRoom;
import cn.lili.modules.live.entity.enums.LiveStautsEnum;
import cn.lili.modules.live.mapper.LiveRoomMapper;
import cn.lili.modules.live.service.LiveUserService;
import cn.lili.modules.live.util.MqttUtil;
import cn.lili.modules.live.util.TencentLiveUtil;
import cn.lili.modules.order.order.service.OrderService;
import cn.lili.modules.system.service.SettingService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 直播开播/结束的状态条件更新。
 *
 * <p>开播和结束原来是「读状态 → 判断 → updateById」：并发点两次会重复推送开播/结束消息、
 * 重复切断推流。现在改成按当前状态条件更新，只有抢到的那次才发消息。
 *
 * @author Bulishi
 */
@SuppressWarnings("unchecked")
class LiveRoomStatusCasTest {

    private LiveRoomServiceImpl liveRoomService;
    private LiveRoomMapper liveRoomMapper;
    private TencentLiveUtil tencentLiveUtil;
    private MqttUtil mqttUtil;

    @BeforeAll
    static void initMybatisEntityCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, LiveRoom.class);
    }

    @BeforeEach
    void setUp() {
        Cache<Object> cache = mock(Cache.class);
        tencentLiveUtil = mock(TencentLiveUtil.class);
        mqttUtil = mock(MqttUtil.class);
        liveRoomMapper = mock(LiveRoomMapper.class);
        liveRoomService = new LiveRoomServiceImpl(
                cache,
                tencentLiveUtil,
                mock(LiveUserService.class),
                mock(OrderService.class),
                mqttUtil,
                mock(SettingService.class),
                new cn.lili.modules.live.repository.LiveRoomRepository(liveRoomMapper));
        ReflectionTestUtils.setField(liveRoomService, "baseMapper", liveRoomMapper);
    }

    private LiveRoom room(String status) {
        LiveRoom room = new LiveRoom();
        room.setId("L-1");
        room.setLiveStatus(status);
        room.setImGroupId("GROUP-1");
        return room;
    }

    @Test
    @DisplayName("并发开播：条件更新失败时不推送开播消息")
    void startLosesRaceDoesNotNotify() {
        when(liveRoomMapper.selectById("L-1")).thenReturn(room(LiveStautsEnum.NEW.name()));
        when(liveRoomMapper.update(any(), any(Wrapper.class))).thenReturn(0);

        ServiceException exception = assertThrows(ServiceException.class, () -> liveRoomService.startLiveRoom("L-1"));

        assertEquals(ResultCode.LIVE_ROOM_NOT_LIVING, exception.getResultCode());
        verify(mqttUtil, never()).sendSensorData(anyString(), anyString());
    }

    @Test
    @DisplayName("首次开播：条件更新成功后推送一次开播消息")
    void startWinsAndNotifies() {
        when(liveRoomMapper.selectById("L-1")).thenReturn(room(LiveStautsEnum.NEW.name()));
        when(liveRoomMapper.update(any(), any(Wrapper.class))).thenReturn(1);

        liveRoomService.startLiveRoom("L-1");

        verify(mqttUtil).sendSensorData(anyString(), anyString());
    }

    @Test
    @DisplayName("并发结束：条件更新失败时不重复切流")
    void endLosesRaceDoesNotForbidStream() {
        when(liveRoomMapper.selectById("L-1")).thenReturn(room(LiveStautsEnum.LIVING.name()));
        when(liveRoomMapper.update(any(), any(Wrapper.class))).thenReturn(0);

        ServiceException exception = assertThrows(ServiceException.class, () -> liveRoomService.endLiveRoom("L-1"));

        assertEquals(ResultCode.LIVE_ROOM_NOT_ENDED, exception.getResultCode());
        verify(tencentLiveUtil, never()).forbidLiveStream(anyString());
        verify(mqttUtil, never()).sendSensorData(anyString(), anyString());
    }

    @Test
    @DisplayName("首次结束：切流一次并推送结束消息")
    void endWinsAndNotifies() {
        when(liveRoomMapper.selectById("L-1")).thenReturn(room(LiveStautsEnum.LIVING.name()));
        when(liveRoomMapper.update(any(), any(Wrapper.class))).thenReturn(1);

        liveRoomService.endLiveRoom("L-1");

        verify(tencentLiveUtil).forbidLiveStream("L-1");
        verify(mqttUtil).sendSensorData(anyString(), anyString());
    }
}
