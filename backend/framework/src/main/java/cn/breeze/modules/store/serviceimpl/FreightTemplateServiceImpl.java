package cn.breeze.modules.store.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.store.convert.StoreConvertMapper;
import cn.breeze.modules.store.entity.dos.FreightTemplate;
import cn.breeze.modules.store.entity.dos.FreightTemplateChild;
import cn.breeze.modules.store.entity.vos.FreightTemplateVO;
import cn.breeze.modules.store.repository.FreightTemplateRepository;
import cn.breeze.modules.store.service.FreightTemplateChildService;
import cn.breeze.modules.store.service.FreightTemplateService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 店铺运费模板业务层实现
 *
 * @author Bulbasaur
 * @since 2020/11/22 16:00
 */
@Service
@RequiredArgsConstructor
public class FreightTemplateServiceImpl implements FreightTemplateService {
    /**
     * 配送子模板
     */
    private final FreightTemplateChildService freightTemplateChildService;
    /**
     * 缓存
     */
    private final Cache<Object> cache;

    private final FreightTemplateRepository freightTemplateRepository;

    @Override
    public List<FreightTemplateVO> getFreightTemplateList(String storeId) {
        // 先从缓存中获取运费模板，如果有则直接返回，如果没有则查询数据后再返回
        List<FreightTemplateVO> list = cache.get(CachePrefix.SHIP_TEMPLATE.getPrefix() + storeId);
        if (list != null) {
            return list;
        }
        list = new ArrayList<>();
        // 查询运费模板
        List<FreightTemplate> freightTemplates = freightTemplateRepository.listByStoreId(storeId);
        if (!freightTemplates.isEmpty()) {
            // 如果模板不为空则查询子模板信息
            for (FreightTemplate freightTemplate : freightTemplates) {
                FreightTemplateVO freightTemplateVO = new FreightTemplateVO();
                StoreConvertMapper.INSTANCE.copyFreightTemplate(freightTemplate, freightTemplateVO);
                List<FreightTemplateChild> freightTemplateChildren =
                        freightTemplateChildService.getFreightTemplateChild(freightTemplate.getId());
                if (!freightTemplateChildren.isEmpty()) {
                    freightTemplateVO.setFreightTemplateChildList(freightTemplateChildren);
                }
                list.add(freightTemplateVO);
            }
        }
        cache.put(CachePrefix.SHIP_TEMPLATE.getPrefix() + storeId, list);
        return list;
    }

    @Override
    public FreightTemplate getById(String id) {
        return freightTemplateRepository.findById(id).orElse(null);
    }

    @Override
    public IPage<FreightTemplate> getFreightTemplate(PageVO pageVo) {
        return freightTemplateRepository.pageByStoreId(
                PageUtil.initPage(pageVo), UserContext.getCurrentUser().getStoreId());
    }

    @Override
    public FreightTemplateVO getFreightTemplate(String id) {
        FreightTemplateVO freightTemplateVO = new FreightTemplateVO();
        // 获取运费模板
        FreightTemplate freightTemplate = freightTemplateRepository.findById(id).orElse(null);
        if (freightTemplate != null) {
            // 复制属性
            StoreConvertMapper.INSTANCE.copyFreightTemplate(freightTemplate, freightTemplateVO);
            // 填写运费模板子内容
            List<FreightTemplateChild> freightTemplateChildList =
                    freightTemplateChildService.getFreightTemplateChild(id);
            freightTemplateVO.setFreightTemplateChildList(freightTemplateChildList);
        }
        return freightTemplateVO;
    }

    @Override
    public FreightTemplateVO addFreightTemplate(FreightTemplateVO freightTemplateVO) {
        // 获取当前登录商家账号
        AuthUser tokenUser = UserContext.getCurrentUser();
        FreightTemplate freightTemplate = new FreightTemplate();
        // 设置店铺ID
        freightTemplateVO.setStoreId(tokenUser.getStoreId());
        // 复制属性
        StoreConvertMapper.INSTANCE.applyFreightTemplate(freightTemplateVO, freightTemplate);
        // 添加运费模板
        freightTemplateRepository.insert(freightTemplate);
        // 给子模板赋父模板的id
        List<FreightTemplateChild> list = new ArrayList<>();
        // 如果子运费模板不为空则进行新增
        if (freightTemplateVO.getFreightTemplateChildList() != null) {
            for (FreightTemplateChild freightTemplateChild : freightTemplateVO.getFreightTemplateChildList()) {
                freightTemplateChild.setFreightTemplateId(freightTemplate.getId());
                list.add(freightTemplateChild);
            }
            // 添加运费模板子内容
            freightTemplateChildService.addFreightTemplateChild(list);
        }

        // 更新缓存
        cache.remove(CachePrefix.SHIP_TEMPLATE.getPrefix() + tokenUser.getStoreId());
        return freightTemplateVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FreightTemplateVO editFreightTemplate(FreightTemplateVO freightTemplateVO) {
        // 获取当前登录商家账号
        AuthUser tokenUser = UserContext.getCurrentUser();
        if (freightTemplateVO.getId().equals(tokenUser.getStoreId())) {
            throw new ServiceException(ResultCode.USER_AUTHORITY_ERROR);
        }
        FreightTemplate freightTemplate = new FreightTemplate();
        // 复制属性
        StoreConvertMapper.INSTANCE.applyFreightTemplate(freightTemplateVO, freightTemplate);
        // 修改运费模板
        freightTemplateRepository.updateById(freightTemplate);
        // 删除模板子内容
        freightTemplateChildService.removeFreightTemplate(freightTemplateVO.getId());
        // 给子模板赋父模板的id
        List<FreightTemplateChild> list = new ArrayList<>();
        for (FreightTemplateChild freightTemplateChild : freightTemplateVO.getFreightTemplateChildList()) {
            freightTemplateChild.setFreightTemplateId(freightTemplate.getId());
            list.add(freightTemplateChild);
        }
        // 添加模板子内容
        freightTemplateChildService.addFreightTemplateChild(list);
        // 更新缓存
        cache.remove(CachePrefix.SHIP_TEMPLATE.getPrefix() + tokenUser.getStoreId());
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeFreightTemplate(String id) {
        // 获取当前登录商家账号
        AuthUser tokenUser = UserContext.getCurrentUser();
        // 如果删除成功则删除运费模板子项
        if (freightTemplateRepository.deleteByStoreIdAndId(tokenUser.getStoreId(), id) > 0) {
            cache.remove(CachePrefix.SHIP_TEMPLATE.getPrefix() + tokenUser.getStoreId());
            return freightTemplateChildService.removeFreightTemplate(id);
        }
        return false;
    }
}
