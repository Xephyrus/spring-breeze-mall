package cn.breeze.mybatis.util;

import cn.breeze.common.utils.DateUtil;
import cn.breeze.common.utils.StringUtils;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.common.vo.SearchVO;
import cn.breeze.modules.search.utils.SqlFilter;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;

/**
 * 分页工具
 *
 * @author Chopper
 * @version v4.0
 * @since 2020/11/26 15:23
 */
@Slf4j
public class PageUtil {

    // 有order by 注入风险，限制长度
    static final Integer orderByLengthLimit = 20;

    // 排序只接受单个字段或“表别名.字段”，不接受 SQL 表达式。
    private static final Pattern ORDER_BY_COLUMN_PATTERN =
            Pattern.compile("[a-zA-Z_][a-zA-Z0-9_]*(?:\\.[a-zA-Z_][a-zA-Z0-9_]*)?");

    /**
     * 只夹紧页码与页长，不挂 {@link OrderItem}。
     * 调用方自行拼 ORDER BY（例如搜索白名单）时使用，避免与 {@link #initPage} 的排序叠加。
     * 夹紧规则与 {@link #initPage} 相同：pageNumber &lt; 1 → 1，pageSize &lt; 1 → 10，pageSize &gt; 100 → 100。
     * 不处理 page 为 null（与 {@link #initPage} 一致，由调用方保证）。
     */
    public static <T> Page<T> initPageWithoutOrder(PageVO page) {
        int pageNumber = page.getPageNumber();
        int pageSize = page.getPageSize();
        if (pageNumber < 1) {
            pageNumber = 1;
        }
        if (pageSize < 1) {
            pageSize = 10;
        }
        if (pageSize > 100) {
            pageSize = 100;
        }
        return new Page<>(pageNumber, pageSize);
    }

    /**
     * Mybatis-Plus分页封装
     *
     * @param page 分页VO
     * @param <T>  范型
     * @return 分页响应
     */
    public static <T> Page<T> initPage(PageVO page) {

        Page<T> p = initPageWithoutOrder(page);
        String sort = page.getSort();
        String order = page.getOrder();

        if (Strings.isNotBlank(sort)) {

            if (sort.length() > orderByLengthLimit
                    || !ORDER_BY_COLUMN_PATTERN.matcher(sort).matches()
                    || SqlFilter.hit(sort)) {
                log.error("排序字段长度超过限制、格式非法或包含SQL关键字，请关注：{}", sort);
                return p;
            }

            boolean isAsc = false;
            if (!Strings.isBlank(order)) {
                if ("desc".equals(order.toLowerCase())) {
                    isAsc = false;
                } else if ("asc".equals(order.toLowerCase())) {
                    isAsc = true;
                }
            }

            if (isAsc) {
                p.addOrder(OrderItem.asc(sort));
            } else {
                p.addOrder(OrderItem.desc(sort));
            }
        }
        return p;
    }

    /**
     * 生成条件搜索 全对象对比 equals
     * 如果需要like 需要另行处理
     *
     * @param object 对象（根据对象构建查询条件）
     * @return 查询wrapper
     */
    public static <T> QueryWrapper<T> initWrapper(Object object) {
        return initWrapper(object, null);
    }

    /**
     * 生成条件搜索 全对象对比
     *
     * @param object   对象
     * @param searchVo 查询条件
     * @return 查询wrapper
     */
    public static <T> QueryWrapper<T> initWrapper(Object object, SearchVO searchVo) {
        QueryWrapper<T> queryWrapper = new QueryWrapper<>();
        // 创建时间区间判定
        if (searchVo != null
                && Strings.isNotBlank(searchVo.getStartDate())
                && Strings.isNotBlank(searchVo.getEndDate())) {
            Date start = DateUtil.parse(searchVo.getStartDate());
            Date end = DateUtil.parse(searchVo.getEndDate());
            queryWrapper.between("create_time", start, DateUtil.endOfDay(end));
        }
        if (object != null) {
            String[] fieldNames = getFiledName(object);
            // 遍历所有属性
            for (int j = 0; j < fieldNames.length; j++) {
                // 获取属性的名字
                String key = fieldNames[j];
                // 获取值
                Object description = getFieldValueByName(key, object);
                // 如果值不为空才做查询处理
                if (description != null && !"".equals(description)) {
                    // 字段数据库中，驼峰转下划线
                    queryWrapper.eq(StringUtils.camel2Underline(key), description);
                }
            }
        }
        return queryWrapper;
    }

    /**
     * List 手动分页
     *
     * @param page 分页对象
     * @param list 分页集合
     * @return 范型结果
     */
    public static <T> List<T> listToPage(PageVO page, List<T> list) {

        int pageNumber = page.getPageNumber() - 1;
        int pageSize = page.getPageSize();

        if (pageNumber < 0) {
            pageNumber = 0;
        }
        if (pageSize < 1) {
            pageSize = 10;
        }
        if (pageSize > 100) {
            pageSize = 100;
        }

        int fromIndex = pageNumber * pageSize;
        int toIndex = pageNumber * pageSize + pageSize;

        if (fromIndex > list.size()) {
            return new ArrayList<>();
        } else if (toIndex >= list.size()) {
            return list.subList(fromIndex, list.size());
        } else {
            return list.subList(fromIndex, toIndex);
        }
    }

    /**
     * 转换分页类型
     *
     * @param originPage 原分页
     * @param records    新分页数据
     * @param <T>        新类型
     * @return 新类型分页
     */
    public static <T> IPage<T> convertPage(IPage<?> originPage, List<T> records) {
        IPage<T> resultPage = new Page<>();
        if (originPage != null) {
            resultPage.setCurrent(originPage.getCurrent());
            resultPage.setTotal(originPage.getTotal());
            resultPage.setSize(originPage.getSize());
            resultPage.setRecords(records);
        }
        return resultPage;
    }
    /**
     * 取对象的字段名（含父类字段，排除父类 id）。
     *
     * <p>只用于 {@link #initWrapper(Object)} 的通用查询构建：搜索 VO 字段与实体字段一一对应，
     * 新建字段即自动参与等值查询。反射是这里的**实现手段**而不是通用工具，故不对外暴露。
     *
     * @param object 对象
     * @return 字段名数组
     */
    private static String[] getFiledName(Object object) {
        Field[] fields = object.getClass().getDeclaredFields();
        Class<?> superClass = object.getClass().getSuperclass();
        Field[] superFields = superClass == null ? new Field[0] : superClass.getDeclaredFields();
        String[] fieldNames = new String[fields.length + superFields.length];
        int index = 0;
        for (Field field : fields) {
            fieldNames[index++] = field.getName();
        }
        for (Field field : superFields) {
            if ("id".equals(field.getName())) {
                continue;
            }
            fieldNames[index++] = field.getName();
        }
        return Arrays.copyOf(fieldNames, index);
    }

    /**
     * 按字段名取 getter 值；取不到返回 null（与原 BeanUtil 行为一致）。
     *
     * @param fieldName 字段名
     * @param object    对象
     * @return 字段值
     */
    private static Object getFieldValueByName(String fieldName, Object object) {
        try {
            String getter = "get" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
            return object.getClass().getMethod(getter).invoke(object);
        } catch (Exception e) {
            return null;
        }
    }
}
