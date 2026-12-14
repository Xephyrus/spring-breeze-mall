package cn.breeze.modules.page.repository;

import cn.breeze.common.enums.SwitchEnum;
import cn.breeze.modules.page.entity.dos.PageData;
import cn.breeze.modules.page.entity.enums.PageEnum;
import cn.breeze.modules.page.entity.vos.PageDataListVO;
import cn.breeze.modules.page.entity.vos.PageDataVO;
import cn.breeze.modules.page.mapper.PageDataMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 楼层装修数据访问。
 *
 * @author Bulbasaur
 * @since 2026-12-14
 */
@Repository
@RequiredArgsConstructor
public class PageDataRepository {

    private final PageDataMapper pageDataMapper;

    /**
     * 新增页面。
     *
     * @param pageData 页面
     * @return 是否成功
     */
    public boolean insert(PageData pageData) {
        return pageDataMapper.insert(pageData) > 0;
    }

    /**
     * 按主键更新页面。
     *
     * @param pageData 页面
     * @return 是否成功
     */
    public boolean updateById(PageData pageData) {
        return pageDataMapper.updateById(pageData) > 0;
    }

    /**
     * 按主键删除页面。
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(String id) {
        return pageDataMapper.deleteById(id) > 0;
    }

    /**
     * 按主键查询页面。
     *
     * @param id 主键
     * @return 页面（不存在时为空）
     */
    public Optional<PageData> findById(String id) {
        return Optional.ofNullable(pageDataMapper.selectById(id));
    }

    /**
     * 关闭同类型同端（可选限定归属）的所有已发布页面。
     *
     * <p>{@code num} 为空时不按归属过滤——平台页面的 {@code num} 为空，
     * 店铺页面才有值。
     *
     * @param pageType       页面类型
     * @param pageClientType 页面端类型
     * @param num            归属（店铺 ID），可为空
     * @return 受影响行数
     */
    public int closePublishedPages(String pageType, String pageClientType, String num) {
        LambdaUpdateWrapper<PageData> wrapper = Wrappers.<PageData>lambdaUpdate()
                .eq(PageData::getPageType, pageType)
                .eq(PageData::getPageClientType, pageClientType)
                .eq(num != null, PageData::getNum, num)
                .set(PageData::getPageShow, SwitchEnum.CLOSE.name());
        return pageDataMapper.update(null, wrapper);
    }

    /**
     * 根据归属关闭同类型同端的已发布页面：平台页面按 {@code num IS NULL} 判定，
     * 店铺页面按 {@code num = 归属} 判定。
     *
     * @param pageType       页面类型
     * @param pageClientType 页面端类型
     * @param num            归属（店铺 ID）
     * @param platformOwned  是否平台页面
     * @return 受影响行数
     */
    public int closePublishedPagesForOwner(String pageType, String pageClientType, String num, boolean platformOwned) {
        LambdaUpdateWrapper<PageData> wrapper = Wrappers.<PageData>lambdaUpdate()
                .eq(pageType != null && !pageType.isEmpty(), PageData::getPageType, pageType)
                .eq(pageClientType != null && !pageClientType.isEmpty(), PageData::getPageClientType, pageClientType)
                .set(PageData::getPageShow, SwitchEnum.CLOSE.name());
        if (platformOwned) {
            wrapper.isNull(PageData::getNum);
        } else {
            wrapper.eq(PageData::getNum, num);
        }
        return pageDataMapper.update(null, wrapper);
    }

    /**
     * 把指定页面设为已发布。
     *
     * @param id 主键
     * @return 受影响行数
     */
    public int openById(String id) {
        return pageDataMapper.update(
                null,
                Wrappers.<PageData>lambdaUpdate()
                        .eq(PageData::getId, id)
                        .set(PageData::getPageShow, SwitchEnum.OPEN.name()));
    }

    /**
     * 统计同类型同端（可选限定归属）的页面数（删除前判断是否为最后一个页面）。
     *
     * @param pageType       页面类型
     * @param pageClientType 页面端类型，可为空
     * @param num            归属（店铺 ID），可为空
     * @return 数量
     */
    public long countByTypeAndClient(String pageType, String pageClientType, String num) {
        LambdaQueryWrapper<PageData> wrapper = new LambdaQueryWrapper<PageData>()
                .eq(PageData::getPageType, pageType)
                .eq(pageClientType != null, PageData::getPageClientType, pageClientType)
                .eq(num != null, PageData::getNum, num);
        return pageDataMapper.selectCount(wrapper);
    }

    /**
     * 查已发布的页面数据（买家端装修渲染）。
     *
     * @param pageType       页面类型
     * @param num            归属（店铺 ID），可为空
     * @param pageClientType 页面端类型
     * @return 页面数据
     */
    public PageDataVO findPublished(String pageType, String num, String pageClientType) {
        QueryWrapper<PageDataVO> wrapper = new QueryWrapper<>();
        wrapper.eq("page_type", pageType);
        wrapper.eq(num != null, "num", num);
        wrapper.eq("page_show", SwitchEnum.OPEN.name());
        wrapper.eq("page_client_type", pageClientType);
        return pageDataMapper.getPageData(wrapper);
    }

    /**
     * 页面列表分页（管理端/店铺端）。
     *
     * @param page           分页参数
     * @param pageType       页面类型，可为空
     * @param num            归属（店铺 ID），可为空
     * @param pageClientType 页面端类型，可为空
     * @return 分页结果
     */
    public IPage<PageDataListVO> pageList(
            IPage<PageDataListVO> page, String pageType, String num, String pageClientType) {
        QueryWrapper<PageDataListVO> wrapper = new QueryWrapper<>();
        wrapper.eq(pageType != null, "page_type", pageType);
        wrapper.eq(num != null, "num", num);
        wrapper.eq(pageClientType != null, "page_client_type", pageClientType);
        return pageDataMapper.getPageDataList(page, wrapper);
    }

    /**
     * 查某店铺的指定页面（店铺端越权校验用）。
     *
     * @param storeId 店铺 ID
     * @param id      页面主键
     * @return 页面（不存在时为空）
     */
    public Optional<PageData> findStorePage(String storeId, String id) {
        return Optional.ofNullable(pageDataMapper.selectOne(new LambdaQueryWrapper<PageData>()
                .eq(PageData::getPageType, PageEnum.STORE.name())
                .eq(PageData::getNum, storeId)
                .eq(PageData::getId, id)));
    }

    /**
     * 按名称查专题页。
     *
     * @param name 页面名称
     * @return 页面（不存在时为空）
     */
    public Optional<PageData> findSpecialByName(String name) {
        return Optional.ofNullable(pageDataMapper.selectOne(new LambdaQueryWrapper<PageData>()
                .eq(PageData::getPageType, PageEnum.SPECIAL.name())
                .eq(PageData::getName, name)));
    }

    /**
     * 按主键查当前操作者的页面（店铺角色只能看到本店页面）。
     *
     * @param id      页面主键
     * @param isStore 当前用户是否店铺角色
     * @param storeId 店铺 ID（店铺角色时使用）
     * @return 页面（不存在时为空）
     */
    public Optional<PageData> findOwnedPage(String id, boolean isStore, String storeId) {
        LambdaQueryWrapper<PageData> wrapper = new LambdaQueryWrapper<PageData>()
                .eq(isStore, PageData::getPageType, PageEnum.STORE.name())
                .eq(isStore, PageData::getNum, storeId)
                .eq(PageData::getId, id);
        return Optional.ofNullable(pageDataMapper.selectOne(wrapper, false));
    }
}
