package cn.lili.modules.im.entity.vo;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

class MessageOperationDeserializeTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    /**
     * 规范形态：camelCase。
     *
     * 前端从 2026-12 的命名治理起统一发驼峰键，这里锁住「驼峰一定能被解析」。
     */
    @Test
    void shouldDeserializeCamelCasePayload() throws Exception {
        String payload = """
                {
                  "operationType": "MESSAGE",
                  "to": "1376433565247471616",
                  "from": "1376417684140326912",
                  "messageType": "ORDER",
                  "context": {
                    "sn": "O2079457050861555713",
                    "groupName": "mate80 白色"
                  },
                  "talkId": "2079823586759684096"
                }
                """;

        MessageOperation messageOperation = jsonMapper.readValue(payload, MessageOperation.class);

        assertThat(messageOperation.getOperationType())
                .isEqualTo(cn.lili.modules.im.entity.enums.OperationType.MESSAGE);
        assertThat(messageOperation.getMessageType())
                .isEqualTo(cn.lili.modules.im.entity.enums.MessageTypeEnum.ORDER);
        assertThat(messageOperation.getTalkId()).isEqualTo("2079823586759684096");
    }

    /**
     * 兼容形态：snake_case。
     *
     * 老的 im 前端与未更新的 uniapp 客户端仍在发下划线键，靠 `@JsonAlias` 兜住。
     * 这条用例防止有人「顺手删掉别名」。
     */
    @Test
    void shouldDeserializeLegacySnakeCasePayload() throws Exception {
        String payload = """
                {
                  "operation_type": "MESSAGE",
                  "to": "1376433565247471616",
                  "from": "1376417684140326912",
                  "message_type": "ORDER",
                  "context": {
                    "sn": "O2079457050861555713",
                    "groupName": "mate80 白色",
                    "flowPrice": 6999,
                    "orderStatus": "DELIVERED"
                  },
                  "talk_id": "2079823586759684096"
                }
                """;

        MessageOperation messageOperation = jsonMapper.readValue(payload, MessageOperation.class);

        assertThat(messageOperation.getOperationType())
                .isEqualTo(cn.lili.modules.im.entity.enums.OperationType.MESSAGE);
        assertThat(messageOperation.getMessageType())
                .isEqualTo(cn.lili.modules.im.entity.enums.MessageTypeEnum.ORDER);
        assertThat(messageOperation.getTalkId()).isEqualTo("2079823586759684096");
        assertThat(messageOperation.getContext()).contains("O2079457050861555713");
        assertThat(messageOperation.getContext()).contains("mate80 白色");
    }

    /**
     * 验证纯文本消息上下文能够反序列化。
     */
    @Test
    void shouldDeserializePlainTextContext() throws Exception {
        String payload = """
                {
                  "operationType": "MESSAGE",
                  "messageType": "MESSAGE",
                  "context": "你好"
                }
                """;

        MessageOperation messageOperation = jsonMapper.readValue(payload, MessageOperation.class);

        assertThat(messageOperation.getContext()).isEqualTo("你好");
    }
}
