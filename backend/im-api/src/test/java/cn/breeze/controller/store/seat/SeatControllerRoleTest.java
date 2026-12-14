package cn.breeze.controller.store.seat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.vo.ResultMessage;
import cn.breeze.modules.im.entity.dos.SeatSetting;
import cn.breeze.modules.im.entity.vo.SeatVO;
import cn.breeze.modules.im.service.SeatService;
import cn.breeze.modules.im.service.SeatSettingService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * IM 坐席接口的角色校验测试。
 *
 * <p>背景：im-api 的安全过滤器只解析 token（任何角色都算「已登录」），
 * 安全链原先对 `/store/seat/**`、`/manager/seat/**` 也只要求 authenticated，
 * 于是买家 token 也能访问店铺/平台维度的坐席数据。这里锁住 Controller 层的角色校验。
 *
 * @author Bulishi
 */
@ExtendWith(MockitoExtension.class)
class SeatControllerRoleTest {

    @InjectMocks
    private SeatSettingStoreController settingController;

    @InjectMocks
    private SeatStoreController seatStoreController;

    @InjectMocks
    private SeatStoreManagerController managerController;

    @Mock
    private SeatSettingService seatSettingService;

    @Mock
    private SeatService seatService;

    private AuthUser user(UserEnums role) {
        return AuthUser.builder()
                .id("u-1")
                .tenantId("store-1")
                .role(role)
                .username("u")
                .build();
    }

    @Test
    @DisplayName("买家 token 不能读取店铺坐席设置")
    void memberCannotReadSeatSetting() {
        try (MockedStatic<UserContext> mocked = mockStatic(UserContext.class)) {
            mocked.when(UserContext::getCurrentUser).thenReturn(user(UserEnums.MEMBER));

            ServiceException exception = assertThrows(ServiceException.class, () -> settingController.getSetting());
            assertEquals(ResultCode.USER_AUTHORITY_ERROR, exception.getResultCode());
        }
    }

    @Test
    @DisplayName("买家 token 不能更新店铺坐席设置")
    void memberCannotUpdateSeatSetting() {
        try (MockedStatic<UserContext> mocked = mockStatic(UserContext.class)) {
            mocked.when(UserContext::getCurrentUser).thenReturn(user(UserEnums.MEMBER));

            ServiceException exception =
                    assertThrows(ServiceException.class, () -> settingController.update(new SeatSetting()));
            assertEquals(ResultCode.USER_AUTHORITY_ERROR, exception.getResultCode());
        }
    }

    @Test
    @DisplayName("买家 token 不能查看店铺坐席列表")
    void memberCannotListStoreSeats() {
        try (MockedStatic<UserContext> mocked = mockStatic(UserContext.class)) {
            mocked.when(UserContext::getCurrentUser).thenReturn(user(UserEnums.MEMBER));

            ServiceException exception = assertThrows(ServiceException.class, () -> seatStoreController.getSeats());
            assertEquals(ResultCode.USER_AUTHORITY_ERROR, exception.getResultCode());
        }
    }

    @Test
    @DisplayName("商家 token 不能按任意 storeId 查看坐席（仅平台管理员）")
    void storeCannotUseManagerSeatList() {
        try (MockedStatic<UserContext> mocked = mockStatic(UserContext.class)) {
            mocked.when(UserContext::getCurrentUser).thenReturn(user(UserEnums.STORE));

            ServiceException exception =
                    assertThrows(ServiceException.class, () -> managerController.getSeats("other-store"));
            assertEquals(ResultCode.USER_AUTHORITY_ERROR, exception.getResultCode());
        }
    }

    @Test
    @DisplayName("商家 token 可以读取本店坐席设置")
    void storeCanReadOwnSeatSetting() {
        SeatSetting setting = new SeatSetting();
        when(seatSettingService.getSetting("store-1")).thenReturn(setting);

        try (MockedStatic<UserContext> mocked = mockStatic(UserContext.class)) {
            mocked.when(UserContext::getCurrentUser).thenReturn(user(UserEnums.STORE));

            ResultMessage<cn.breeze.modules.im.entity.vo.SeatSettingVO> result = settingController.getSetting();
            assertEquals(setting.getId(), result.getResult().getId());
        }
    }

    @Test
    @DisplayName("平台管理员可以按 storeId 查看坐席")
    void managerCanListSeatsByStore() {
        List<SeatVO> seats = List.of();
        when(seatService.seatVoList("other-store")).thenReturn(seats);

        try (MockedStatic<UserContext> mocked = mockStatic(UserContext.class)) {
            mocked.when(UserContext::getCurrentUser).thenReturn(user(UserEnums.MANAGER));

            ResultMessage<List<SeatVO>> result = managerController.getSeats("other-store");
            assertEquals(seats, result.getResult());
            verify(seatService).seatVoList("other-store");
        }
    }
}
