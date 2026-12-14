package cn.breeze.modules.im.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 已读消息VO
 *
 * @author Chopper
 * @version v1.0
 * 2021-12-31 11:13
 */
@Data
@Schema(description = "已读消息VO")
@NoArgsConstructor
@AllArgsConstructor
public class ReadMessage {

    @Schema(description = "已读消息ID列表")
    private List<String> readMessageList;
}
