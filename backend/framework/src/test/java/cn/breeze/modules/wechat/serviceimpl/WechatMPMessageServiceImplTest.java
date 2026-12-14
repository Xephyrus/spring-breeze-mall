package cn.breeze.modules.wechat.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import cn.breeze.modules.message.entity.enums.NoticeMessageNodeEnum;
import cn.breeze.modules.wechat.util.WechatAccessTokenUtil;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 小程序订阅消息预置模板的数据契约。
 *
 * <p>`init()` 会把这批预置数据写进库，运行期靠 `sceneCode` 匹配、靠 `keywords`/`keywordsText`
 * 逐个关键字填值。三处约定一旦错位，是**静默失效**——消息发出去但内容错位，或根本发不出去：
 *
 * <ol>
 *   <li>`sceneCode` 必须与站内信节点枚举一致（否则按场景码找不到模板）；
 *   <li>`defaultKidTexts` 数量必须等于 `keyWord` 数量（否则微信侧参数个数不符，整条消息被拒）；
 *   <li>`tid` / `defaultCode` / `sceneCode` 三者都不能重复（否则初始化后只有一条能命中）。
 * </ol>
 *
 * @author Bulbasaur
 * @since 2026-12-10
 */
class WechatMPMessageServiceImplTest {

    private WechatMPMessageServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new WechatMPMessageServiceImpl(
                mock(WechatAccessTokenUtil.class),
                mock(cn.breeze.modules.wechat.repository.WechatMPMessageRepository.class));
    }

    /** 预置模板固定 7 条；增删要同步改微信后台与场景码映射。 */
    @Test
    @DisplayName("预置模板为7条")
    void hasSevenTemplates() {
        assertThat(service.initData()).hasSize(7);
    }

    /** 场景码必须能在站内信节点枚举里找到——否则按场景码匹配不到模板。 */
    @Test
    @DisplayName("场景码与站内信节点枚举一致")
    void sceneCodesMatchNoticeNodes() {
        Set<String> nodeNames = new HashSet<>();
        for (NoticeMessageNodeEnum e : NoticeMessageNodeEnum.values()) {
            nodeNames.add(e.name());
        }

        List<String> missing = new ArrayList<>();
        for (var data : service.initData()) {
            if (!nodeNames.contains(data.getSceneCode())) {
                missing.add(data.getSceneCode());
            }
        }

        assertThat(missing).as("场景码在站内信节点枚举中不存在").isEmpty();
    }

    /**
     * 变量名数量必须等于关键字数量。
     *
     * <p>微信订阅消息按位置填值：模板要 4 个参数，只给 3 个值或多给 1 个值都会被拒。
     * 这类错误不会在编译期暴露，只会在真实下发时失败。
     */
    @Test
    @DisplayName("变量名数量与关键字数量一致")
    void keywordTextsMatchKeywordCount() {
        for (var data : service.initData()) {
            assertThat(data.getDefaultKidTexts())
                    .as("模板[%s]的变量名数量应与关键字数量一致", data.getTitle())
                    .hasSameSizeAs(data.getKeyWord());
        }
    }

    /** 关键字列表不能为空，且不能有重复（重复会导致同一位置被填两次）。 */
    @Test
    @DisplayName("关键字非空且不重复")
    void keywordsAreNonEmptyAndUnique() {
        for (var data : service.initData()) {
            assertThat(data.getKeyWord()).as("模板[%s]的关键字", data.getTitle()).isNotEmpty();
            assertThat(new HashSet<>(data.getKeyWord()))
                    .as("模板[%s]的关键字不应重复", data.getTitle())
                    .hasSameSizeAs(data.getKeyWord());
        }
    }

    /** 三个标识各自唯一：tid、defaultCode、sceneCode。 */
    @Test
    @DisplayName("tid、预置模板ID、场景码三者各自唯一")
    void identifiersAreUnique() {
        List<WechatMPMessageData> data = service.initData();

        assertThat(data.stream().map(WechatMPMessageData::getTid).distinct().count())
                .as("tid 不应重复")
                .isEqualTo(data.size());
        assertThat(data.stream()
                        .map(WechatMPMessageData::getDefaultCode)
                        .distinct()
                        .count())
                .as("预置模板 ID 不应重复")
                .isEqualTo(data.size());
        assertThat(data.stream()
                        .map(WechatMPMessageData::getSceneCode)
                        .distinct()
                        .count())
                .as("场景码不应重复")
                .isEqualTo(data.size());
    }

    /** 标题非空；标题是初始化时与微信线上模板匹配的依据。 */
    @Test
    @DisplayName("模板标题非空")
    void titlesAreNotBlank() {
        for (var data : service.initData()) {
            assertThat(data.getTitle()).isNotBlank();
            assertThat(data.getSceneDesc()).isNotBlank();
        }
    }

    /** 变量名形如 `thing1` / `character_string15`，必须带尾部序号（微信格式要求）。 */
    @Test
    @DisplayName("变量名符合微信命名格式")
    void keywordTextFormat() {
        for (var data : service.initData()) {
            for (String text : data.getDefaultKidTexts()) {
                assertThat(text).as("模板[%s]的变量名", data.getTitle()).matches("^[a-z_]+\\d+$");
            }
        }
    }
}
