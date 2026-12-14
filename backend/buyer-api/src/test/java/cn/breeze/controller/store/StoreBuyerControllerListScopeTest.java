package cn.breeze.controller.store;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.store.entity.enums.StoreStatusEnum;
import cn.breeze.modules.store.entity.vos.StoreSearchParams;
import cn.breeze.modules.store.entity.vos.StoreVO;
import cn.breeze.modules.store.service.StoreService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 买家端店铺列表的状态收敛测试。
 *
 * <p>店铺查询的默认分支允许 `OPEN` **或** `CLOSED`，如果买家端直接把前端参数透传下去，
 * 买家就能看到已关闭的店铺（列表里点进去是坏页面，属于"店铺已关闭却仍在展示"）。
 *
 * <p>因此买家端必须**无条件**把状态收敛为 `OPEN`，并且不信任前端传入的值
 * （否则手动拼 `storeDisable=CLOSED` 就能查到关闭店铺）。
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
@ExtendWith(MockitoExtension.class)
class StoreBuyerControllerListScopeTest {

    @InjectMocks
    private StoreBuyerController controller;

    @Mock
    private StoreService storeService;

    /**
     * 让服务返回空分页，避免依赖真实数据。
     */
    private void givenEmptyPage() {
        IPage<StoreVO> empty = new Page<>();
        when(storeService.findByConditionPage(any(StoreSearchParams.class), any(PageVO.class)))
                .thenReturn(empty);
    }

    @DisplayName("买家端店铺列表强制只查营业中店铺")
    @Test
    void buyerListForcesOpenStatus() {
        givenEmptyPage();

        controller.getByPage(new StoreSearchParams(), new PageVO());

        ArgumentCaptor<StoreSearchParams> captor = ArgumentCaptor.forClass(StoreSearchParams.class);
        verify(storeService).findByConditionPage(captor.capture(), any(PageVO.class));
        assertThat(captor.getValue().getStoreDisable()).isEqualTo(StoreStatusEnum.OPEN.name());
    }

    @DisplayName("前端显式传关闭状态也会被收敛为营业中（防止手动查关闭店铺）")
    @Test
    void buyerListOverridesCallerProvidedStatus() {
        givenEmptyPage();
        StoreSearchParams params = new StoreSearchParams();
        params.setStoreDisable(StoreStatusEnum.CLOSED.name());

        controller.getByPage(params, new PageVO());

        assertThat(params.getStoreDisable()).isEqualTo(StoreStatusEnum.OPEN.name());
    }

    @DisplayName("未传查询条件时也要收敛，且不抛空指针")
    @Test
    void buyerListHandlesNullParams() {
        IPage<StoreVO> empty = new Page<>();
        when(storeService.findByConditionPage(any(StoreSearchParams.class), eq(null)))
                .thenReturn(empty);

        controller.getByPage(null, null);

        ArgumentCaptor<StoreSearchParams> captor = ArgumentCaptor.forClass(StoreSearchParams.class);
        verify(storeService).findByConditionPage(captor.capture(), eq(null));
        assertThat(captor.getValue()).isNotNull();
        assertThat(captor.getValue().getStoreDisable()).isEqualTo(StoreStatusEnum.OPEN.name());
    }
}
