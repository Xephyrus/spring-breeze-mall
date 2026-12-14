package cn.breeze.modules.page.serviceimpl;

import cn.breeze.common.enums.ClientTypeEnum;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.enums.SwitchEnum;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.properties.SystemSettingProperties;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.security.enums.UserEnums;
import cn.breeze.common.sensitive.SensitiveFilterScene;
import cn.breeze.common.sensitive.SensitiveWordsHelper;
import cn.breeze.common.utils.JsonUtil;
import cn.breeze.common.utils.Strings;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.page.entity.dos.PageData;
import cn.breeze.modules.page.entity.dto.PageDataDTO;
import cn.breeze.modules.page.entity.enums.PageEnum;
import cn.breeze.modules.page.entity.vos.PageDataListVO;
import cn.breeze.modules.page.entity.vos.PageDataVO;
import cn.breeze.modules.page.repository.PageDataRepository;
import cn.breeze.modules.page.service.PageDataService;
import cn.breeze.modules.page.support.PageDataJsonSanitizer;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 楼层装修管理业务层实现
 *
 * @author Bulbasaur
 * @since 2020/12/11 9:15
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PageDataServiceImpl implements PageDataService {

    private final SystemSettingProperties systemSettingProperties;

    private final PageDataRepository pageDataRepository;

    @Override
    public PageData getById(String id) {
        return pageDataRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addStorePageData(String storeId) {
        // 设置店铺的PC页面
        PageData pageData = new PageData();
        pageData.setNum(storeId);
        pageData.setPageClientType(ClientTypeEnum.PC.value());
        pageData.setPageShow(SwitchEnum.OPEN.name());
        pageData.setPageType(PageEnum.STORE.value());
        pageDataRepository.insert(pageData);

        // 设置店铺的Mobile页面
        PageData mobilePageData = new PageData();
        mobilePageData.setNum(storeId);
        mobilePageData.setPageClientType(ClientTypeEnum.H5.value());
        mobilePageData.setPageShow(SwitchEnum.OPEN.name());
        mobilePageData.setPageType(PageEnum.STORE.value());
        pageDataRepository.insert(mobilePageData);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PageData addPageData(PageData pageData) {
        // 过滤楼层装修敏感词
        pageData.setName(SensitiveWordsHelper.filter(SensitiveFilterScene.DECORATION, pageData.getName()));
        assertPageDataJson(pageData.getPageData());
        // 按 JSON 结构逐字段「解码 + 清洗」：装修里的富文本要保持是真正的 HTML，
        // 而实体编码必须在这里被解码后立刻清洗，否则出库时会还原成活标签（存储型 XSS）
        String sanitizedPageData = PageDataJsonSanitizer.sanitize(pageData.getPageData());
        pageData.setPageData(SensitiveWordsHelper.filterJson(SensitiveFilterScene.DECORATION, sanitizedPageData));
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        // 演示站点判定
        if (Boolean.TRUE.equals(systemSettingProperties.getDemoSite())
                && (pageData.getPageShow().equals(SwitchEnum.OPEN.name())
                        && pageData.getPageType().equals(PageEnum.INDEX.name()))) {
            pageData.setPageShow(SwitchEnum.CLOSE.name());
        }

        // 如果页面为发布，则关闭其他页面，开启此页面
        if (pageData.getPageShow().equals(SwitchEnum.OPEN.name())) {
            boolean storeRole = Strings.equals(currentUser.getRole().name(), UserEnums.STORE.name());
            pageDataRepository.closePublishedPages(
                    pageData.getPageType(),
                    pageData.getPageClientType(),
                    storeRole ? UserContext.getCurrentUser().getStoreId() : null);
        } else {
            pageData.setPageShow(SwitchEnum.CLOSE.name());
        }
        pageDataRepository.insert(pageData);
        return pageData;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PageData updatePageData(PageData pageData) {
        // 过滤楼层装修敏感词
        pageData.setName(SensitiveWordsHelper.filter(SensitiveFilterScene.DECORATION, pageData.getName()));
        assertPageDataJson(pageData.getPageData());
        // 按 JSON 结构逐字段「解码 + 清洗」：装修里的富文本要保持是真正的 HTML，
        // 而实体编码必须在这里被解码后立刻清洗，否则出库时会还原成活标签（存储型 XSS）
        String sanitizedPageData = PageDataJsonSanitizer.sanitize(pageData.getPageData());
        pageData.setPageData(SensitiveWordsHelper.filterJson(SensitiveFilterScene.DECORATION, sanitizedPageData));
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        // 如果页面为发布，则关闭其他页面，开启此页面
        if (pageData.getPageShow() != null && pageData.getPageShow().equals(SwitchEnum.OPEN.name())) {
            boolean platformOwned = currentUser.getRole().name().equals(UserEnums.MANAGER.name());
            pageDataRepository.closePublishedPagesForOwner(
                    pageData.getPageType(), pageData.getPageClientType(), pageData.getNum(), platformOwned);
        } else {
            pageData.setPageShow(SwitchEnum.CLOSE.name());
        }
        pageDataRepository.updateById(pageData);
        return pageData;
    }

    /**
     * 校验 pageData 必须是合法 JSON。
     * <p>
     * 为什么要在写入前拦：装修数据一旦写成非法 JSON，页面就再也打不开（前端 JSON.parse 直接失败），
     * 而且脏数据还会被浏览器缓存后反复提交，把库里原本正常的数据覆盖掉。
     * 宁可这次保存失败并明确报错，也不能写入坏数据。
     *
     * @param pageData 页面数据 JSON 字符串
     */
    private void assertPageDataJson(String pageData) {
        if (Strings.isBlank(pageData)) {
            return;
        }
        try {
            JsonUtil.parseUntyped(pageData);
        } catch (Exception e) {
            // 把出错位置附近的片段写进日志，便于直接定位是哪段数据坏了（只进日志，不回显给前端）
            String snippet = snippetAround(pageData, e.getMessage(), 80);
            log.error("pageData 不是合法 JSON，已拒绝写入，长度=" + pageData.length() + "，片段=" + snippet, e);
            // 一定要把"为什么失败"带回去：前端只看到「服务器繁忙」根本无从排查。
            // 这里把解析器的错误位置信息也带上，能直接定位到坏在哪个字符。
            throw new ServiceException(
                    "页面数据格式非法，已拒绝保存（长度 " + pageData.length() + "，位置 " + extractPosition(e.getMessage()) + "），请刷新页面后重试");
        }
    }

    /**
     * 从 JSON 解析异常里提取"出错位置"，用于提示。
     *
     * @param message 异常消息
     * @return 位置描述，取不到时返回 unknown
     */
    /**
     * 取出出错位置附近的片段（用于日志定位）。
     *
     * @param text    原始 JSON
     * @param message 解析异常消息（含位置）
     * @param radius  前后各取多少字符
     * @return 片段
     */
    private String snippetAround(String text, String message, int radius) {
        int pos = 0;
        if (message != null) {
            java.util.regex.Matcher matcher =
                    java.util.regex.Pattern.compile("(\\d+)").matcher(message);
            if (matcher.find()) {
                try {
                    pos = Integer.parseInt(matcher.group(1));
                } catch (NumberFormatException ignored) {
                    pos = 0;
                }
            }
        }
        int from = Math.max(0, pos - radius);
        int to = Math.min(text.length(), pos + radius);
        String snippet = text.substring(from, to);
        // 转义引号与换行，保证日志单行可读
        return snippet.replace("\n", "\\n").replace("\r", "");
    }

    private String extractPosition(String message) {
        if (message == null) {
            return "unknown";
        }
        java.util.regex.Matcher matcher =
                java.util.regex.Pattern.compile("(\\d+)").matcher(message);
        return matcher.find() ? matcher.group(1) : "unknown";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PageData releasePageData(String id) {
        PageData pageData = this.getCurrentPageData(id);
        if (pageData == null) {
            throw new ServiceException(ResultCode.PAGE_NOT_EXIST);
        }

        // 如果已经发布，不能重复发布
        if (pageData.getPageShow().equals(SwitchEnum.OPEN.name())) {
            throw new ServiceException(ResultCode.PAGE_RELEASE_ERROR);
        }

        // 设置禁用所有店铺首页
        pageDataRepository.closePublishedPages(
                pageData.getPageType(),
                pageData.getPageClientType(),
                pageData.getPageType().equals(PageEnum.STORE.value()) ? pageData.getNum() : null);

        // 将当前页面启用
        pageDataRepository.openById(pageData.getId());
        return pageData;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removePageData(String id) {
        PageData pageData = this.getCurrentPageData(id);
        if (pageData == null) {
            throw new ServiceException(ResultCode.PAGE_NOT_EXIST);
        }

        // 专题则直接进行删除
        if (pageData.getPageType().equals(PageEnum.SPECIAL.name())) {
            return pageDataRepository.deleteById(id);
        }
        // 店铺、平台首页需要判断是否开启，开启则无法删除
        if (pageData.getPageShow().equals(SwitchEnum.OPEN.name())) {
            throw new ServiceException(ResultCode.PAGE_OPEN_DELETE_ERROR);
        }
        // 判断是否为唯一的页面
        String storeNum = pageData.getPageType().equals(PageEnum.STORE.name()) ? pageData.getNum() : null;
        if (pageDataRepository.countByTypeAndClient(pageData.getPageType(), pageData.getPageClientType(), storeNum)
                == 1) {
            throw new ServiceException(ResultCode.PAGE_DELETE_ERROR);
        }
        return pageDataRepository.deleteById(id);
    }

    @Override
    public PageDataVO getPageData(PageDataDTO pageDataDTO) {

        // 如果获取的是专题、店铺页面数据需要传入ID
        if (!pageDataDTO.getPageType().equals(PageEnum.INDEX.name()) && pageDataDTO.getNum() == null) {
            throw new ServiceException(ResultCode.PAGE_NOT_EXIST);
        }
        return pageDataRepository.findPublished(
                pageDataDTO.getPageType(), pageDataDTO.getNum(), pageDataDTO.getPageClientType());
    }

    @Override
    public IPage<PageDataListVO> getPageDataList(PageVO pageVO, PageDataDTO pageDataDTO) {
        return pageDataRepository.pageList(
                PageUtil.initPage(pageVO),
                pageDataDTO.getPageType(),
                pageDataDTO.getNum(),
                pageDataDTO.getPageClientType());
    }

    @Override
    public PageData getStorePageData(String storeId, String id) {
        return pageDataRepository.findStorePage(storeId, id).orElse(null);
    }

    @Override
    public void checkStoreAuthority(String storeId, String id) {
        PageData pageData = this.getStorePageData(storeId, id);
        if (pageData == null) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
    }

    @Override
    public PageData getSpecialByName(String name) {
        return pageDataRepository.findSpecialByName(name).orElse(null);
    }

    @Override
    public PageData getSpecial(String id) {
        return pageDataRepository.findById(id).orElse(null);
    }

    private PageData getCurrentPageData(String id) {
        AuthUser currentUser = Objects.requireNonNull(UserContext.getCurrentUser());
        boolean storeRole = Strings.equals(currentUser.getRole().name(), UserEnums.STORE.name());
        return pageDataRepository
                .findOwnedPage(id, storeRole, UserContext.getCurrentUser().getStoreId())
                .orElse(null);
    }
}
