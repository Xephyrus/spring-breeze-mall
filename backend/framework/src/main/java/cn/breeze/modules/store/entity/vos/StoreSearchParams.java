package cn.breeze.modules.store.entity.vos;

import cn.breeze.common.utils.DateUtil;
import cn.breeze.common.utils.StringUtils;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.store.entity.enums.StoreStatusEnum;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 店铺搜索参数VO
 *
 * @author pikachu
 * @since 2020-03-07 17:02:05
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class StoreSearchParams extends PageVO {

    private static final long serialVersionUID = 6916054310764833369L;

    @Schema(description = "客户名称")
    private String memberName;

    @Schema(description = "店铺名称")
    private String storeName;
    /**
     * @see StoreStatusEnum
     */
    @Schema(description = "店铺状态")
    private String storeDisable;

    @Schema(description = "开始时间")
    private String startDate;

    @Schema(description = "结束时间")
    private String endDate;

    @Schema(description = "是否自营，为空不限")
    private Boolean selfOperated;

    public <T> QueryWrapper<T> queryWrapper() {
        QueryWrapper<T> queryWrapper = new QueryWrapper<>();
        // 店铺列表走自定义 SQL（from breeze_store as s），逻辑删除的自动过滤不生效，
        // 必须显式排除已删除店铺，否则买家/管理端列表都会透出已删除的店铺。
        queryWrapper.eq("s.delete_flag", false);
        if (StringUtils.isNotEmpty(storeName)) {
            queryWrapper.like("s.store_name", storeName);
        }
        if (StringUtils.isNotEmpty(memberName)) {
            queryWrapper.like("s.member_name", memberName);
        }
        if (StringUtils.isNotEmpty(storeDisable)) {
            queryWrapper.eq("s.store_disable", storeDisable);
        } else {
            queryWrapper.and(Wrapper -> Wrapper.eq("s.store_disable", StoreStatusEnum.OPEN.name())
                    .or()
                    .eq("s.store_disable", StoreStatusEnum.CLOSED.name()));
        }
        // 按时间查询
        if (StringUtils.isNotEmpty(startDate)) {
            queryWrapper.ge("s.create_time", DateUtil.parse(startDate));
        }
        if (StringUtils.isNotEmpty(endDate)) {
            queryWrapper.le("s.create_time", DateUtil.parse(endDate));
        }
        if (selfOperated != null) {
            queryWrapper.eq("s.self_operated", selfOperated);
        }
        return queryWrapper;
    }
}
