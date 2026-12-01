package cn.lili.buyer.test.cart;


import cn.lili.modules.file.plugin.FilePlugin;
import cn.lili.modules.goods.entity.dos.Brand;
import cn.lili.modules.goods.service.BrandService;
import com.xkcoding.http.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.*;
import java.net.URI;
import java.net.URL;
import java.util.List;

/**
 * @author paulG
 * @since 2020/11/14
 **/
@Slf4j
@ExtendWith(SpringExtension.class)
// 集成测试：断言的是某个环境里已存在的数据，默认跳过；需要时 LILI_TEST_IT=true 并指好 LILI_TEST_DB_URL
@EnabledIfEnvironmentVariable(named = "LILI_TEST_IT", matches = "(?i)true")
@SpringBootTest
class FileTest {


    @Autowired
    private FilePlugin fileManagerPlugin;

    @Autowired
    private BrandService brandService;

    /**
     * 迁移品牌Logo至文件存储服务并更新品牌记录。
     */
    @Test
    void test() throws Exception {
        List<Brand> categoryList = brandService.list();
        for (Brand brand : categoryList) {
            try {
                if (StringUtil.isEmpty(brand.getLogo()) || brand.getLogo().indexOf("lilishop") > 1) {
                    continue;
                }
                URL url = URI.create(brand.getLogo()).toURL();
                InputStream inputStream = url.openStream();
                //上传至第三方云服务或服务器
                brand.setLogo(fileManagerPlugin.inputStreamUpload(inputStream, brand.getId() + ".png"));
            } catch (IOException e) {
                log.error("上传你文件出错",e);
            }
        }
        brandService.updateBatchById(categoryList);
    }

}
