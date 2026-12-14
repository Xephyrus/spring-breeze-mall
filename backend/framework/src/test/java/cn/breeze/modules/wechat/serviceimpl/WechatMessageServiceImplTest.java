package cn.breeze.modules.wechat.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.breeze.modules.message.entity.enums.NoticeMessageNodeEnum;
import cn.breeze.modules.wechat.repository.WechatMessageRepository;
import cn.breeze.modules.wechat.util.WechatAccessTokenUtil;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 公众号模板消息：初始化失败不得阻断启动，模板场景码必须与站内信节点一致。
 *
 * <p>`init()` 会调微信接口重建模板。线上常见情况是「微信接口挂了 / token 拿不到」，
 * 如果异常往外抛，应用启动会直接失败——所以这里首先钉住「初始化异常被吞掉」这一行为。
 *
 * @author Bulbasaur
 * @since 2026-12-13
 */
class WechatMessageServiceImplTest {

    private WechatAccessTokenUtil wechatAccessTokenUtil;
    private WechatMessageRepository wechatMessageRepository;
    private WechatMessageServiceImpl service;

    @BeforeEach
    void setUp() {
        wechatAccessTokenUtil = mock(WechatAccessTokenUtil.class);
        wechatMessageRepository = mock(WechatMessageRepository.class);
        service = new WechatMessageServiceImpl(wechatAccessTokenUtil, wechatMessageRepository);
    }

    @Test
    @DisplayName("初始化：微信接口异常时不抛出，避免阻断应用启动")
    void initSwallowsRemoteFailure() {
        when(wechatAccessTokenUtil.cgiAccessToken(any())).thenThrow(new IllegalStateException("token 获取失败"));

        assertThatCode(() -> service.init()).doesNotThrowAnyException();
        verify(wechatMessageRepository).deleteAll();
    }

    @Test
    @DisplayName("初始化：先清空旧模板再重建")
    void initClearsBeforeRebuild() {
        when(wechatAccessTokenUtil.cgiAccessToken(any())).thenThrow(new IllegalStateException("token 获取失败"));

        service.init();

        verify(wechatMessageRepository).deleteAll();
    }

    @Test
    @DisplayName("预置模板固定 3 条；增删要同步改微信后台与场景码映射")
    void hasThreeTemplates() {
        assertThat(service.initData()).hasSize(3);
    }

    @Test
    @DisplayName("预置模板的场景码必须都能在站内信节点枚举里找到")
    void sceneCodesMatchNoticeNodes() {
        Set<String> nodeNames = new HashSet<>();
        for (NoticeMessageNodeEnum e : NoticeMessageNodeEnum.values()) {
            nodeNames.add(e.name());
        }

        List<String> missing = service.initData().stream()
                .map(WechatMessageData::getSceneCode)
                .filter(code -> !nodeNames.contains(code))
                .toList();

        assertThat(missing).as("场景码与站内信节点不一致").isEmpty();
    }
}
