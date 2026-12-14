package cn.breeze.modules.page.entity.dos;

import cn.breeze.common.enums.ClientTypeEnum;
import cn.breeze.common.enums.SwitchEnum;
import cn.breeze.modules.page.entity.enums.PageEnum;
import cn.breeze.mybatis.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 页面数据
 *
 * @author Bulbasaur
 * @since 2020/12/10 17:42
 */
@Data
@TableName("breeze_page_data")
@Schema(description = "页面数据")
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class PageData extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "页面名称")
    private String name;

    @Schema(description = "页面数据")
    private String pageData;

    /**
     * @see SwitchEnum
     */
    @Schema(description = "页面开关状态", allowableValues = "OPEN,CLOSE")
    private String pageShow;

    /**
     * @see PageEnum
     */
    @Schema(description = "页面类型", allowableValues = "INDEX,STORE,SPECIAL")
    private String pageType;

    /**
     * @see ClientTypeEnum
     */
    @Schema(description = "客户端类型", allowableValues = "PC,H5,WECHAT_MP,APP")
    private String pageClientType;

    @Schema(description = "值")
    private String num;

    public PageData(String name, String pageClientType, String pageData, String num) {
        this.name = name;
        this.pageClientType = pageClientType;
        this.pageData = pageData;
        this.num = num;
        this.pageShow = SwitchEnum.CLOSE.name();
        this.pageType = PageEnum.STORE.name();
    }

    /**
     * 装修数据（整页组件树 JSON）。
     *
     * <p>不做反转义：整份数据在写入时由 {@code PageDataJsonSanitizer} 按 JSON 结构逐字段
     * 解码并清洗，存进来就是可安全渲染的内容。这里再 unescape 会把实体编码还原成标签，
     * 变成存储型 XSS（前端又是 v-html 渲染）。
     */
    public String getPageData() {
        return pageData;
    }
}
