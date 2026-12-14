package cn.breeze.modules.store.entity.vos;

import static org.assertj.core.api.Assertions.assertThat;

import cn.breeze.modules.store.entity.enums.StoreStatusEnum;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import java.util.Collection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 店铺查询条件的过滤断言。
 *
 * <p>店铺列表用的是**自定义 SQL**（`select … from breeze_store as s ${ew.customSqlSegment}`），
 * MyBatis-Plus 的逻辑删除自动过滤对自定义 SQL 不生效——条件里不显式写 `delete_flag = false`，
 * 已删除的店铺就会出现在列表里。
 *
 * <p>另一条：`storeDisable` 为空时的默认分支允许 `OPEN` **或** `CLOSED`，
 * 所以买家端必须显式传 `OPEN` 才只看到营业中的店铺（见 `StoreBuyerControllerTest`）。
 *
 * @author Bulbasaur
 * @since 2026-12-11
 */
class StoreSearchParamsTest {

    /**
     * 取 SQL 片段与参数值。
     *
     * <p>注意：参数表是在第一次取 SQL 片段时才填充的，必须先调用 {@code getSqlSegment()}。
     *
     * @param params 查询条件
     * @return [SQL 片段, 参数值集合]
     */
    private Object[] sqlAndParams(StoreSearchParams params) {
        AbstractWrapper<?, ?, ?> wrapper = (AbstractWrapper<?, ?, ?>) params.queryWrapper();
        String sql = wrapper.getSqlSegment();
        Collection<Object> values = wrapper.getParamNameValuePairs().values();
        return new Object[] {sql, values};
    }

    @DisplayName("查询条件必须显式过滤逻辑删除（自定义 SQL 不享受自动过滤）")
    @Test
    void queryWrapperFiltersLogicallyDeletedRows() {
        String sql = (String) sqlAndParams(new StoreSearchParams())[0];

        assertThat(sql).contains("s.delete_flag");
    }

    @DisplayName("未指定状态时默认只查营业中与已关闭")
    @Test
    void queryWrapperDefaultsToOpenOrClosed() {
        Object[] result = sqlAndParams(new StoreSearchParams());
        String sql = (String) result[0];
        @SuppressWarnings("unchecked")
        Collection<Object> values = (Collection<Object>) result[1];

        assertThat(sql).contains("s.store_disable");
        assertThat(values).contains(StoreStatusEnum.OPEN.name(), StoreStatusEnum.CLOSED.name());
    }

    @DisplayName("指定状态时按指定值精确匹配")
    @Test
    void queryWrapperUsesExplicitStatus() {
        StoreSearchParams params = new StoreSearchParams();
        params.setStoreDisable(StoreStatusEnum.CLOSED.name());

        Object[] result = sqlAndParams(params);
        String sql = (String) result[0];
        @SuppressWarnings("unchecked")
        Collection<Object> values = (Collection<Object>) result[1];

        assertThat(sql).contains("s.store_disable").doesNotContain(" OR ");
        assertThat(values).contains(StoreStatusEnum.CLOSED.name()).doesNotContain(StoreStatusEnum.OPEN.name());
        // 逻辑删除过滤在任何分支下都必须存在
        assertThat(sql).contains("s.delete_flag");
    }
}
