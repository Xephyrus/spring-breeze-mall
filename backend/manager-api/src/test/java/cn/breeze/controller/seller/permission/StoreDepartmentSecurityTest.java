package cn.breeze.controller.seller.permission;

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
import cn.breeze.modules.member.entity.dos.StoreDepartment;
import cn.breeze.modules.member.service.StoreDepartmentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 商家端店铺部门接口的越权防护测试。
 *
 * <p>背景：部门详情原来直接 `getById(id)`，任何店铺都能按 id 读到别家的部门结构；
 * 更新接口虽然服务层校验了「原部门属于我」，但请求体里的 storeId 会被一并写回，
 * 等于可以把部门挪到别的店铺名下。这里锁住两条：
 * <ol>
 *   <li>查详情必须校验归属；</li>
 *   <li>更新时 storeId 强制取自当前登录店铺。</li>
 * </ol>
 *
 * @author Bulishi
 */
@ExtendWith(MockitoExtension.class)
class StoreDepartmentSecurityTest {

    private static final String CURRENT_STORE_ID = "store-current";
    private static final String OTHER_STORE_ID = "store-other";
    private static final String DEPARTMENT_ID = "dept-100";

    @InjectMocks
    private StoreDepartmentController controller;

    @Mock
    private StoreDepartmentService storeDepartmentService;

    private AuthUser currentStoreUser() {
        return AuthUser.builder()
                .id("user-1")
                .storeId(CURRENT_STORE_ID)
                .role(UserEnums.STORE)
                .username("merchant")
                .build();
    }

    @Test
    @DisplayName("查看其他店铺的部门详情被拒绝")
    void getOtherStoreDepartmentThrowsAuthorityError() {
        StoreDepartment other = new StoreDepartment();
        other.setId(DEPARTMENT_ID);
        other.setStoreId(OTHER_STORE_ID);
        when(storeDepartmentService.getById(DEPARTMENT_ID)).thenReturn(other);

        try (MockedStatic<UserContext> mocked = mockStatic(UserContext.class)) {
            mocked.when(UserContext::getCurrentUser).thenReturn(currentStoreUser());

            ServiceException exception = assertThrows(ServiceException.class, () -> controller.get(DEPARTMENT_ID));
            assertEquals(ResultCode.USER_AUTHORITY_ERROR, exception.getResultCode());
        }
    }

    @Test
    @DisplayName("查看本店铺部门详情正常返回")
    void getOwnStoreDepartmentSuccess() {
        StoreDepartment own = new StoreDepartment();
        own.setId(DEPARTMENT_ID);
        own.setStoreId(CURRENT_STORE_ID);
        own.setTitle("运营部");
        when(storeDepartmentService.getById(DEPARTMENT_ID)).thenReturn(own);

        try (MockedStatic<UserContext> mocked = mockStatic(UserContext.class)) {
            mocked.when(UserContext::getCurrentUser).thenReturn(currentStoreUser());

            ResultMessage<cn.breeze.modules.member.entity.vo.StoreDepartmentVO> result = controller.get(DEPARTMENT_ID);
            assertEquals("运营部", result.getResult().getTitle());
        }
    }

    @Test
    @DisplayName("更新部门时请求体里的 storeId 被覆盖为当前店铺")
    void updateForcesCurrentStoreId() {
        StoreDepartment payload = new StoreDepartment();
        payload.setStoreId(OTHER_STORE_ID);
        payload.setTitle("改名");

        try (MockedStatic<UserContext> mocked = mockStatic(UserContext.class)) {
            mocked.when(UserContext::getCurrentUser).thenReturn(currentStoreUser());

            controller.update(DEPARTMENT_ID, payload);

            ArgumentCaptor<StoreDepartment> captor = ArgumentCaptor.forClass(StoreDepartment.class);
            verify(storeDepartmentService).update(captor.capture());
            assertEquals(CURRENT_STORE_ID, captor.getValue().getStoreId());
            assertEquals(DEPARTMENT_ID, captor.getValue().getId());
        }
    }
}
