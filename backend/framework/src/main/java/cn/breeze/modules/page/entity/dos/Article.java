package cn.breeze.modules.page.entity.dos;

import cn.breeze.modules.page.entity.enums.ArticleEnum;
import cn.breeze.mybatis.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

/**
 * 文章DO
 *
 * @author Bulbasaur
 * @since 2020/12/10 17:42
 */
@Data
@TableName("breeze_article")
@Schema(description = "文章")
@EqualsAndHashCode(callSuper = false)
public class Article extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "文章标题")
    @NotEmpty(message = "文章标题不能为空")
    @Length(max = 30, message = "文章标题不能超过30个字符")
    private String title;

    @Schema(description = "分类id")
    @NotNull(message = "文章分类不能为空")
    private String categoryId;

    @Schema(description = "文章排序")
    private Integer sort;

    @Schema(description = "文章内容")
    @NotEmpty(message = "文章内容不能为空")
    private String content;

    @Schema(description = "状态")
    private Boolean openStatus;
    /**
     * @see ArticleEnum
     */
    @Schema(description = "类型")
    private String type;

    /**
     * 文章正文。
     *
     * <p>不做反转义，原因见 {@code Goods#getIntro()}：入库时已按白名单清洗，出库再解码
     * 会把攻击者预先编码好的 {@code &#60;script&#62;} 还原成活标签（存储型 XSS）。
     */
    public String getContent() {
        return content;
    }
}
