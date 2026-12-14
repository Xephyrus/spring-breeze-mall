package cn.breeze.common.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cn.breeze.modules.goods.entity.dos.Goods;
import cn.breeze.modules.page.entity.dos.Article;
import cn.breeze.modules.page.entity.dos.PageData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 富文本字段的 getter 不允许再做实体解码。
 *
 * <p>这是这次 XSS 修复的核心断言：入库时 XSS 过滤器已经把危险内容清洗掉，
 * 文本级字符被转义成实体；如果 getter 再 {@code HtmlUtil.unescape} 一次，
 * 攻击者预先编码的 {@code &#60;img onerror=...&#62;} 就会在出库时还原成活标签。
 *
 * @author Bulishi
 */
class RichTextGetterSecurityTest {

    private static final String ENCODED_PAYLOAD = "&#60;img src=x onerror=alert(1)&#62;";

    @Test
    @DisplayName("商品详情 getter 原样返回，不解码实体")
    void goodsIntroDoesNotDecode() {
        Goods goods = new Goods();
        goods.setIntro(ENCODED_PAYLOAD);
        goods.setMobileIntro(ENCODED_PAYLOAD);

        assertEquals(ENCODED_PAYLOAD, goods.getIntro());
        assertEquals(ENCODED_PAYLOAD, goods.getMobileIntro());
    }

    @Test
    @DisplayName("文章正文 getter 原样返回，不解码实体")
    void articleContentDoesNotDecode() {
        Article article = new Article();
        article.setContent(ENCODED_PAYLOAD);

        assertEquals(ENCODED_PAYLOAD, article.getContent());
    }

    @Test
    @DisplayName("装修数据 getter 原样返回，不解码实体")
    void pageDataDoesNotDecode() {
        PageData pageData = new PageData();
        String json = "{\"t\":\"" + ENCODED_PAYLOAD + "\"}";
        pageData.setPageData(json);

        assertEquals(json, pageData.getPageData());
    }
}
